# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**nvx-rumi-perf** is the official performance benchmark suite for the [Rumi](https://docs.rumi.systems) runtime platform. Each Maven module benchmarks a specific Rumi component — from low-level time APIs up to end-to-end clustered microservice processing. The AEP module (`nvx-rumi-perf-aep`) is the canonical benchmark whose results are published as Rumi's official performance numbers.

## Build Commands

```bash
# Build all modules (no distribution)
mvn clean install

# Build with platform-specific distribution
mvn -P linux-x86-64 clean install    # Linux (recommended for benchmarking)
mvn -P osx-x86-64 clean install      # macOS (dev only)
mvn -P win-x86-64 clean install      # Windows (dev only)

# Build a single module
mvn -pl nvx-rumi-perf-serialization clean install

# Update Rumi dependency versions
mvn versions:update-properties
```

**Requirements:** Java 8 (set `JAVA_HOME`), Maven 3.5.4+. Artifacts resolve from `https://nexus.n5corp.com/repository/maven-public/`.

### Version bumps: `versions:update-properties` breaks the bindings derivation

The parent pom deliberately *derives* the bindings BOM version rather than tracking it:

```xml
<nvx.rumi.version>4.0.637</nvx.rumi.version>
<!-- The bindings BOM is cut with its build counter set to the Rumi Base
     version, so it always releases in lockstep with core. Derived rather
     than tracked, so the two cannot drift apart. -->
<nvx.rumi.bindings.version>${nvx.rumi.version}</nvx.rumi.bindings.version>
```

`mvn versions:update-properties` rewrites the `${nvx.rumi.version}` reference into a hardcoded literal (this happened during the 4.0.637 bump on 2026-07-30). The literal is correct on the day it is written and wrong at the next milestone, which is exactly the drift the comment exists to prevent.

**After every version bump, re-check the pom and revert `nvx.rumi.bindings.version` back to `${nvx.rumi.version}`.** Only `nvx.rumi.version` should change. The same trap exists in `nvx-rumi-management`, which carries the identical derivation.

Distribution output lands in `nvx-rumi-perf-dist/target/`.

## Running Benchmarks

```bash
# AEP canonical benchmark (event sourcing mode)
java -cp "..." com.neeve.perf.aep.engine.ESProcessor

# AEP state replication mode
java -cp "..." com.neeve.perf.aep.engine.SRProcessor

# Serialization benchmark
java -cp "..." com.neeve.perf.serialization.Driver -p quark.serial

# Time API benchmark
java -cp "..." com.neeve.perf.time.Benchmark

# Link ping-pong (server + client)
java -cp "..." com.neeve.perf.link.BlockingPingPongReceiver -d tcp://0.0.0.0:12000
java -cp "..." com.neeve.perf.link.BlockingPingPongSender -d tcp://host:12000 -m 256 -c 300000

# Messaging (SMA) pub/sub — provider chosen by the -d descriptor scheme (receiver first)
java -cp "libs/*" com.neeve.perf.sma.Receiver -u receiver -d "mqtt://host:1883" -q BestEffort -k test/topic -c 1000000 -r 100000
java -cp "libs/*" com.neeve.perf.sma.Sender   -u sender   -d "mqtt://host:1883" -q BestEffort -k test/topic -c 1000000 -r 100000
```

The messaging benchmark is provider-agnostic: the bus binding is selected by the `-d` descriptor scheme at runtime, and all bundled bindings (solace/jms/kafka/**mqtt**) are on the distribution classpath. **MQTT requires `-q BestEffort`** — the MQTT binding supports best-effort only and rejects the `-q Guaranteed` default. (Sender/Receiver clocks are separate JVMs, so cross-host latency numbers require time-synced hosts; a same-box run validates delivery, not latency.)

The AEP benchmark is configured via environment variables in `nvx-rumi-perf-aep/conf/config.xml` using the pattern `${VAR_NAME::default}` (e.g., `DRIVER_TEST_COUNT`, `DRIVER_TEST_RATE`, `PERSISTENCE_ENABLED`).

### Running the AEP suite as an A/B regression test

`nvx-rumi-perf-aep/results/tests.txt` is the full suite. `nvx-rumi-perf-aep/results/suite/` runs any
subset of it on two builds across the perf lab (perf9 single-box, perf7+perf8 clustered) and
compares them: `ResultsTemplate` (workbook + cell map), `make-plan.py`, `orchestrate.sh` (on perf1),
`run-one.sh` (on the lab boxes), `compare.py`. Steps, layout and traps are in its `README.md`.
⚠️ Never change anything on the perf boxes without Girish's OK.

### AEP commit-path investigation flags

`ESProcessor` and `SRProcessor` both accept three options added for reproducing and measuring the
TALON-154 AEP commit race, in which a latency-tuned engine runs commit leg 2 on the store thread and
a single commit is therefore executed by two threads:

| Flag | Long form | Effect |
|---|---|---|
| `-R` | `--capturePerTransactionStats` | enable per-transaction stats capture |
| `-N` | `--noPerTransactionStatsLogging` | capture without logging the stats |
| `-L` | `--disableLeg2InStoreThread` | run commit leg 2 on the engine thread instead of the store thread |

Each sets a `ConfigProperties` key that `conf/config.xml` substitutes
(`CAPTURE_PER_TRANSACTION_STATS`, `PER_TRANSACTION_STATS_LOGGING_POLICY`, `LEG2_IN_STORE_THREAD`),
so the same switches can be driven from the environment instead. **Logging follows the capture flag
by default** — `-R` on its own sets the logging policy to `UseDedicated`, because capturing stats
and never emitting them leaves nothing to inspect. `-N` exists to override that: capture still runs,
the log does not.

## Architecture

### Module Dependency Flow

```
nvx-rumi-perf-common          (shared utilities)
nvx-rumi-perf-models           (ADM message schemas → code-generated via nvx-rumi-adm-maven-plugin)
    ↓
nvx-rumi-perf-time             (UtlTime API overhead)
nvx-rumi-perf-serialization    (encode/decode: Protobuf vs Quark, serial vs random access)
nvx-rumi-perf-link             (raw transport: TCP/RDMA, blocking/nonblocking)
nvx-rumi-perf-messaging        (pub/sub SMA layer)
nvx-rumi-perf-persistence      (transaction log write/read)
nvx-rumi-perf-storage          (ODS object store)
    ↓
nvx-rumi-perf-aep              (end-to-end AEP Engine benchmark, depends on models + serialization)
    ↓
nvx-rumi-perf-dist             (assembly: tarballs with all JARs, scripts, configs)
```

### Code Generation

The `nvx-rumi-perf-models` module defines message schemas in XML (`src/main/resources/rumi/model.xml` for Protobuf, `src/main/resources/rumi/quark/model.xml` for Quark). The `nvx-rumi-adm-maven-plugin` generates Java classes into `target/generated-sources/rumi/adm/`. The AEP module also generates its own messages and state models from `src/main/models/`.

### Key Design Patterns

- **AnnotatedCommand**: Most benchmarks extend this Rumi base class, using `@Option` annotations for CLI arg parsing and an `execute()` entry point.
- **Provider pattern**: Serialization benchmarks use a `Provider` interface with implementations for each encoding strategy (quark.serial, quark.random, protobuf.serial, protobuf.random).
- **Sender/Receiver pairs**: Link and messaging benchmarks run as two processes — one injects messages, one measures receipt latency.
- **LocalProvider for AEP**: The canonical AEP benchmark uses a custom `LocalProvider`/`LocalMessageBusBinding` to inject messages directly into the engine, eliminating network overhead so it measures pure processing latency.
- **Warmup phase**: Every benchmark discards early samples (default 2 seconds) to let JIT compilation and caches stabilize before recording steady-state measurements.

### AEP Benchmark Internals

The AEP module has two processor modes:
- **ESProcessor** (Event Sourcing): Events are persisted to a transaction log; state is rebuilt on recovery.
- **SRProcessor** (State Replication): Application state (Repository) is replicated to backup nodes.

Both use `@EventHandler` annotations to process Car messages. The `LocalMessageBusBinding` drives message injection at a governed rate, pre-serializes messages to memory, and captures wire-to-wire (w2w) latency. Results are written to Excel via Apache POI.

Configuration is via the DDL file `nvx-rumi-perf-aep/conf/config.xml`, which supports extensive tuning: multiplexer type (`DedicatedThreaded`/`FreeThreadedSerialized`), detached send queues, persistence (flush mode, buffer sizes, preallocated logs), clustering (discovery, RDMA links), and CPU affinity masks.

### Latency Measurement

Benchmarks calculate `nanoTime()` overhead (100M iterations) and subtract it from measurements. Latency histograms are written as binary files (`latencies.*.bin`) for post-processing with the `rumi-reporter` tool. The AEP benchmark tracks wire-to-wire latency; messaging benchmarks track create-to-wire (c2w), wire (w), send (s), and wire-to-receive (w2r).

## Important Caveats

- **⚠️ The SMA harness shares queue names with the X perf harness.** Both `com.neeve.perf.sma.Sender`
  / `Receiver` derive their queue as `X-SMA-<bus>-<user>`, and the bus is `nvx-perf-messaging` in
  both trees. Run them against the same broker with the same `-u` and the Rumi receiver binds the
  X queue, consumes X-format messages as `UNHANDLED_MESSAGE`, and **never reaches its `-c` count** —
  it just runs forever. Give each harness its own `-u` (e.g. `-u rumiperf`).
- **⚠️ `closeNative` is unimplemented** (RUMI-404). `StatsLatencyWriter.close()` calls a native that
  the library does not export, so the *sender* fails at the end of a run with
  `UnsatisfiedLinkError: ...closeNative(JIZ)V`, and `destroyNative` on the next line never runs.
  It does not affect the receiver, so close-cycle testing is unaffected — but a sender that "fails"
  at the end may be this, not your change.
- **`-f` is bound twice** in `Common.java` — both `channelFilter` and `dontWriteLatenciesToFile`
  claim the short form. Use the long forms.
- **⚠️ Duplicate short options are already present in the AEP processors.** `ESProcessor` and
  `SRProcessor` each register `A`, `Q`, `S` and `t` twice, plus `u` in this tree. The duplicates
  predate the TALON-154 flags and were left untouched. Nothing warns you: whichever registration
  loses is simply unreachable from the command line. Before adding a flag, confirm the letter is
  free:
  ```bash
  grep -oE "add[A-Za-z]+Option\('([A-Za-z])'" ESProcessor.java | sort | uniq -d
  ```
- **CCSMP vs JCSMP** is selected by the binding property `usejni` in the descriptor (default
  `false` = JCSMP). The descriptor takes `&` straight after the port, with no `?`:
  `solace://host:55555&usejni=true`. Confirm the provider actually loaded with
  `-Dnv.native.debug=true`; a missing native library means a silent fall back to JCSMP.

- **No unit tests**: This is a benchmark suite, not a test suite. "Tests" are the benchmarks themselves, outputting performance metrics rather than pass/fail assertions.
- **Java 8 only**: The Maven compiler plugin targets source/target 1.8.
- **Platform-sensitive**: Real performance numbers require Linux with CPU affinity (`UtlThread.setCPUAffinityMask()`), native libraries (`nvx-rumi-native` classifier), and proper JVM tuning. macOS/Windows builds are for development only.
- **Two encoding formats**: Quark is Rumi's custom zero-copy binary format optimized for ultra-low latency; Protobuf is included for compatibility benchmarking.
