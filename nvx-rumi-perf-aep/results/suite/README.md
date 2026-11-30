# Running the AEP perf suite as an A/B regression test

The suite in `../tests.txt` is a matrix of `ESProcessor` runs:
- {latency, throughput} optimization;
- three tunings: default, `optimizeMemoryUsage=true` and `conservecpu=true`;
- {serial, random} encoding;
- three setups: no persistence, persistence, and persistence + clustering (perf7 primary, perf8 backup, over InfiniBand).

These scripts run any subset of that matrix on two builds, the **arms**, and compare them. The usual
pair is the current milestone (`base`) and the same dist with a change applied (`fix`).

| File | Runs on | Does |
|---|---|---|
| `ResultsTemplate` (`com.neeve.perf.aep.engine`) | anywhere | writes an empty workbook in the `4.0.526.xlsx` layout, with every target cell present and a block per JVM, plus `cells.tsv`, the cell of each configuration |
| `make-plan.py` | your machine | turns `cells.tsv` into `plan.tsv`, the ordered run list |
| `orchestrate.sh` | the bastion (perf1) | runs one lane of the plan, one run at a time, over SSH |
| `run-one.sh` | perf7, perf8, perf9 | runs one configuration and prints `RESULT <runid> ok|fail <secs> <detail>` |
| `compare.py` | your machine | reads the workbooks back and compares the arms |

⚠️ **Never change anything on the perf boxes without Girish's OK.** That includes directories,
copies and processes. The layout below is the one approved on 2026-11-29.

## Layout on the boxes

```
perf7/8/9: /work/rumi-core/perfab/<run>/     e.g. ab667
    dist-base/  dist-fix/      unpacked perf dists (dist-fix = dist-base + the changed jar only)
    native-base/ native-fix/   -Dnv.native.libdir for each arm (never the shared /root/.nvx/native,
                               which the extractor wipes)
    jaxb/                      jaxb-api 2.3.1 + jaxb-runtime 2.3.2, on the classpath for Java 11+ only
    template.xlsx              from ResultsTemplate
    suite/run-one.sh
    runs/<runid>/              one directory per run: cmd.txt, params.txt, run.log, latencies.*.bin
    results/<host>-<arm>-r<rep>.xlsx
perf1:     ~/work/rumi-core-perfab/          orchestrate.sh, <plan dir>/plan.tsv, <lane>.log
```

## Steps

1. Build the dist: `mvn -Pneeve,linux-x86-64 package -DskipTests`. Use `package`, never `install`.
   For the fix arm, replace only the changed jar. Check that `diff -rq dist-base dist-fix` lists only that jar.
2. Generate the template and cell map:
   ```
   java -cp "<dist>/libs/*" com.neeve.perf.aep.engine.ResultsTemplate template.xlsx cells.tsv perf-lab "<title>" \
       oracle8:Oracle:8 zing8:Zing:8 oracle17:Oracle:17 oracle21:Oracle:21
   ```
3. Make a plan. Choose the subset the change can affect:
   ```
   make-plan.py cells.tsv plan.tsv --jvms oracle8,zing8,oracle17,oracle21 --reps 5 --encodings serial
   ```
   Within each repetition, the arms of a configuration run back to back, and their order alternates
   by repetition. Use `--tag smoke` with `SUITE_COUNT=3000000` for a short trial first.
4. Start both lanes on perf1 under `nohup`:
   ```
   nohup bash orchestrate.sh <dir>/plan.tsv single /work/rumi-core/perfab/<run> &
   nohup bash orchestrate.sh <dir>/plan.tsv cluster /work/rumi-core/perfab/<run> &
   ```
   Follow `<dir>/single.log` and `<dir>/cluster.log`. `touch <dir>/STOP` stops each lane after its current run.
5. Copy `results/*.xlsx` back from perf9 and perf7, then run `compare.py plan.tsv <dir> --md report.md`.

## Traps

- **`ESProcessor` exits 0 even when a run failed.** `run-one.sh` judges success by the
  `Processed N messages` line instead.
- **Without `-Dnv.stats.latencywriter.usenative=false`** the final send fails with
  `UnsatisfiedLinkError: StatsLatencyWriter.closeNative`, and the workbook is never written.
- **`xbuf2.serial`** (in the `4.0.526.xlsx` header) is rejected. Use `protobuf.serial`.
- **Java 11+ needs JAXB** (`NoClassDefFoundError: javax/xml/bind/JAXBException` from
  `VMConfigurer`) and the `--add-opens` set in `run-one.sh`.
- **Clustered runs wait for a keypress** at "Please start the backup". `run-one.sh` feeds it once
  `runs/<runid>/go` exists. The orchestrator creates that file after the backup logs
  `Engine started [... Backup ...]`.
- **The `sched_setaffinity ... errno=22` stack traces are harmless**: the default CPU mask is
  `"0"` (`gtm/rumi/TODO.md`). The pinned injector, mux and sender threads are unaffected.
- **p99 moves about ±20% between identical runs** (mean about ±2.5%). Use at least 5 repetitions,
  and believe a p99 change only when the ranges separate.
- **Separated ranges also happen by chance.** Two identical builds separate with probability
  2 / C(2n, n): 10% at n=3, 0.8% at n=5. `compare.py` prints how many flags chance alone would
  produce. A real regression shows as flags leaning one way, not as one or two flags.
