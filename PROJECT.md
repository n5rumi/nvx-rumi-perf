# PROJECT.md — The Rumi Performance Benchmark Suite

## What Is This?

Imagine you've built an incredibly fast sports car — one that can hit 200 mph on paper. But how do you *prove* it? You take it to a track, strap on telemetry, and run it through every kind of test: straight-line speed, cornering, braking, acceleration from a standstill. That's exactly what this repository is for the [Rumi](https://docs.rumi.systems) runtime platform.

**nvx-rumi-perf** is the official performance benchmark suite that tests every layer of Rumi's architecture, from the lowest-level time API all the way up to a full clustered microservice processing millions of messages per second. The results from the canonical AEP benchmark are what Rumi publishes as its official performance numbers. This is the speedometer, the dyno, and the drag strip — all in one.

---

## The Technical Architecture

### The Layer Cake

Rumi is a layered platform, and this benchmark suite mirrors that layering perfectly. Think of it like testing a car from the engine block up to the full vehicle:

| Layer | Module | What It Tests | Analogy |
|:------|:-------|:-------------|:--------|
| **Time** | `nvx-rumi-perf-time` | Overhead of getting a timestamp | How fast can you read the speedometer? |
| **Encoding** | `nvx-rumi-perf-serialization` | Serializing/deserializing messages | How fast can you pack a suitcase? |
| **Link** | `nvx-rumi-perf-link` | Raw network transport (TCP, RDMA) | How fast is the postal service between two buildings? |
| **Messaging** | `nvx-rumi-perf-messaging` | Pub/sub message delivery | How fast does a broadcast reach all listeners? |
| **Persistence** | `nvx-rumi-perf-persistence` | Writing to transaction logs | How fast can you write in your journal? |
| **Storage** | `nvx-rumi-perf-storage` | Object store operations | How fast can you file and retrieve documents? |
| **Engine (AEP)** | `nvx-rumi-perf-aep` | **End-to-end processing** | The full 0-to-60 test with everything running |

Each module benchmarks one concern in isolation, which makes it easy to find bottlenecks. But the AEP module ties everything together — that's where the real magic happens.

### How the Codebase Is Structured

```
nvx-rumi-perf/
├── pom.xml                         ← Parent POM, ties all modules together
├── nvx-rumi-perf-common/           ← Shared utilities (system property dumping)
├── nvx-rumi-perf-models/           ← Message schemas (the "Car" benchmark message)
│   └── src/main/resources/rumi/    ← XML schemas → code-generated Java classes
├── nvx-rumi-perf-time/             ← UtlTime.now() vs System.nanoTime() benchmarks
├── nvx-rumi-perf-serialization/    ← Encode/decode benchmarks (Quark vs Protobuf)
├── nvx-rumi-perf-link/             ← Raw transport ping-pong and streaming tests
├── nvx-rumi-perf-messaging/        ← SMA pub/sub benchmarks
├── nvx-rumi-perf-persistence/      ← Transaction log write/read benchmarks
├── nvx-rumi-perf-storage/          ← ODS object store benchmarks
├── nvx-rumi-perf-aep/              ← ★ The canonical end-to-end benchmark ★
│   ├── conf/config.xml             ← DDL configuration (the control panel)
│   └── src/main/java/.../
│       ├── engine/                 ← ESProcessor, SRProcessor (the two benchmark modes)
│       ├── driver/local/           ← Custom message injection provider
│       ├── messaging/              ← Sender/Receiver for messaging-only tests
│       └── mux/                    ← Event multiplexer benchmarks
└── nvx-rumi-perf-dist/             ← Packages everything into distributable tarballs
```

### The Star of the Show: The AEP Benchmark

The AEP (Application Event Processor) benchmark is the crown jewel. Here's how it works:

```
┌─────────────────────────────────────────────────────────┐
│                    AEP Engine                            │
│                                                          │
│  LocalMessageBusBinding                                  │
│  (injects messages at governed rate)                     │
│        │                                                 │
│        ▼                                                 │
│  Event Multiplexer                                       │
│  (DedicatedThreaded or FreeThreadedSerialized)           │
│        │                                                 │
│        ▼                                                 │
│  ESProcessor / SRProcessor                               │
│  (@EventHandler decodes message, creates response)       │
│        │                                                 │
│        ├──► Optional: Persist to transaction log         │
│        ├──► Optional: Replicate to cluster backup        │
│        ├──► Optional: Store in ODS                       │
│        │                                                 │
│        ▼                                                 │
│  Outbound message sent → Driver captures w2w latency     │
└─────────────────────────────────────────────────────────┘
```

The clever trick is the **LocalProvider**. Instead of pushing messages over a real network (which would add unpredictable latency), the benchmark injects messages directly into the engine's memory. This means you're measuring the pure processing latency of the engine itself — no network noise, no OS scheduler jitter from the transport layer. It's like testing an engine on a dyno instead of on a road.

The benchmark has two modes:
- **Event Sourcing (ES):** Every event is logged. On crash recovery, you replay the log to rebuild state. Faster for write-heavy workloads.
- **State Replication (SR):** The full application state (a `Repository` object) is replicated to backup nodes. Different consistency guarantees.

Both processors also carry a handful of switches that exist for chasing a specific engine bug rather than for publishing numbers. TALON-154 is a commit race: in a latency-tuned engine, commit leg 2 runs on the store thread, so a single commit ends up executed by two threads. `-L` (`--disableLeg2InStoreThread`) moves leg 2 back onto the engine thread so you can run the same workload with and without the race, and `-R` (`--capturePerTransactionStats`) turns on per-transaction stats so you can see what each commit actually did. `-R` switches the logging on as well, by design — stats you capture and never emit tell you nothing — and `-N` (`--noPerTransactionStatsLogging`) is the escape hatch for the one case where you want the capture cost in the run but not the log. A harness that can be aimed at a suspected bug is worth considerably more than one that can only produce a headline number.

### Code Generation: The Models Module

Rumi uses XML schemas to define message formats, then generates Java classes at build time. The `nvx-rumi-perf-models` module defines a `Car` message — a deliberately complex nested structure with engines, fuel figures, performance data, and acceleration curves. This isn't a toy message; it's designed to stress-test serialization with realistic data structures.

Two encoding formats are generated from the same schema:
- **Quark:** Rumi's custom binary format. Zero-copy, lazy deserialization — you only pay for the fields you actually read. Think of it as "don't unpack the suitcase until someone asks for the socks."
- **Protobuf:** Google's Protocol Buffers. Industry standard, included for comparison benchmarking.

The serialization benchmarks then test both formats with both serial access (read fields in order) and random access (jump around), because access patterns dramatically affect performance for formats like Quark.

### Configuration: The DDL File

The AEP benchmark's `config.xml` is a Rumi DDL (Deployment Description Language) file. It's the control panel for the benchmark, and it's *wildly* configurable via environment variables:

```xml
<!-- Everything is tunable via ${VAR::default} syntax -->
<bus descriptor="local://...&count=${DRIVER_TEST_COUNT::10000000}&rate=${DRIVER_TEST_RATE::100000}">
```

You can toggle persistence, clustering, CPU affinity, queue depths, flush modes, buffer sizes — there are easily 50+ knobs. This is intentional: the benchmark needs to test every possible deployment configuration.

---

## Technologies Used and Why

| Technology | Why It Was Chosen |
|:-----------|:-----------------|
| **Java 8** | Target runtime for Rumi. JDK 8 is the baseline for customers. |
| **Maven** | Standard Java build tool. Multi-module support is essential. |
| **Rumi ADM Plugin** | Generates message classes from XML schemas. Ensures encoding implementations are correct and consistent. |
| **Apache POI** | Writes benchmark results to Excel files. Not glamorous, but enterprise customers love spreadsheets. |
| **Custom LocalProvider** | No existing messaging provider gives you the deterministic control needed for accurate benchmarking. |
| **Binary latency files** | Storing millions of latency samples as text would be too slow and too large. Binary format with post-processing keeps measurement overhead near zero. |

---

## Lessons and Engineering Insights

### 1. Measure the Measurement

One of the subtlest things in this codebase: every benchmark first measures the overhead of *getting a timestamp* (100 million iterations of `nanoTime()`), then subtracts that from all latency measurements. This sounds pedantic until you realize that on some systems, `nanoTime()` takes 25-50 nanoseconds — which is significant when you're trying to measure sub-microsecond latencies. Good engineers measure their rulers before measuring the thing.

### 2. Warmup Is Not Optional

Every benchmark has a warmup phase (default: 2 seconds) where results are discarded. The JVM's JIT compiler takes time to optimize hot paths. File system caches need to warm up. The OS scheduler needs to settle. If you report numbers from the first few seconds, you're measuring startup behavior, not steady-state performance. This is a common mistake in benchmarking.

### 3. The LocalProvider Pattern

The decision to build a custom message bus provider for the canonical benchmark is brilliant engineering. It eliminates an entire category of measurement noise (network variability) while still exercising the exact same AEP Engine code paths that production deployments use. The driver thread pre-serializes the message to a reusable memory buffer and injects it at a governed rate — rate governing uses nanosecond-precision timing, not sleeps.

### 4. CPU Affinity Matters (A Lot)

Throughout the codebase, you'll see CPU affinity masks like `[0]`, `[1,2]`. On Linux, pinning threads to specific CPU cores prevents the OS scheduler from migrating them between cores, which would thrash caches and introduce unpredictable latency spikes. The benchmarks support affinity masks on: the injector thread, the multiplexer drainer, the persistence drainer, the clustering drainer, and more. In production ultra-low-latency systems, every thread gets its own core.

### 5. Two Encoding Formats Tell a Story

Having both Protobuf and Quark in the same benchmark lets you see exactly what Rumi's custom encoding buys you. Quark's zero-copy design means deserializing a message is essentially free — you get a pointer into the raw bytes, and fields are decoded lazily on access. Protobuf eagerly decodes everything upfront. For workloads where you only need a few fields from a large message, this difference is enormous.

### 6. No Unit Tests — And That's OK

This project has zero JUnit tests, which might set off alarm bells. But this is a benchmark suite, not application code. The "tests" *are* the benchmarks. If serialization is broken, the benchmark crashes or produces garbage numbers. If the engine has a regression, latency numbers go up. The output *is* the test result. Traditional unit tests would add complexity without adding value here.

### 7. The Detached Pattern

Several components support "detached" operation — persistence writes, send operations, cluster replication. This means the operation is handed off to a separate thread via a lock-free queue, so the main processing thread doesn't block. The queue depth and drainer CPU affinity are configurable per component. This is a textbook example of the "mechanical sympathy" approach: understanding how the hardware works (CPU caches, core-to-core communication) and structuring software to exploit it.

### 8. The Car Message Schema

The benchmark message isn't a simple `{id, timestamp, payload}`. It's a `Car` with nested `Engine`, `FuelFigure[]`, `PerformanceFigure[]`, and `Acceleration[]` entities. This complexity is deliberate — real-world messages are complex, and encoding performance varies dramatically with message structure. A benchmark with a trivially simple message would be misleading.

### 9. The Tool That Helpfully Undoes Your Design

Perf releases in lockstep with Rumi Base: when the platform cut milestone 4.0.637 on 2026-07-30, Perf released 4.0.637 too, its build counter deliberately set to match. The bindings BOM follows the same rule, and the parent pom encodes that rule in the only way that cannot rot:

```xml
<nvx.rumi.bindings.version>${nvx.rumi.version}</nvx.rumi.bindings.version>
```

One property, derived from the other. There is no way for the two to drift, because there is only one number. The comment above it in the pom says exactly that.

Then someone runs `mvn versions:update-properties` to do the milestone bump, and the tool does its job perfectly: it looks up the newest released version of every tracked property and writes it in. Including the derived one. The `${nvx.rumi.version}` reference becomes a hardcoded `4.0.637`.

Here is what makes this a genuinely nasty class of bug: **the diff is correct.** On the day of the bump, `4.0.637` is precisely the right value. Every build passes. Every test passes. A reviewer skimming the changelist sees a version bump that says 4.0.637 in two places and nods. The damage is entirely in the future — at the *next* milestone, `nvx.rumi.version` moves forward and the bindings version silently stays behind, which is the exact drift the derivation existed to make impossible. The safety net was quietly cut, and nothing will tell you until the two versions disagree in a way that breaks a build or, worse, doesn't.

Two lessons worth carrying:

**Automated refactors don't read your comments.** `versions:update-properties` has no concept of "this property is intentionally derived." It sees a property whose value resolves to a version and updates it. Any tool that rewrites source mechanically will happily flatten an abstraction you built on purpose. The fix is procedural, not clever: after every version bump in this repo, open the pom and confirm `nvx.rumi.bindings.version` still reads `${nvx.rumi.version}`. Only `nvx.rumi.version` should ever change in that block. The same derivation, and therefore the same trap, lives in `nvx-rumi-management`.

**"Invisible now, broken later" deserves its own review category.** Most bug hunting is tuned to find things that are wrong today — failing tests, red builds, bad output. A regression that is *correct today* slips through all of it. When you review a mechanical version bump, don't just check the new numbers. Check whether anything that used to be a reference is now a literal.

### 10. The Flag That Isn't There

Adding the TALON-154 switches turned up something older and quieter. `ESProcessor` and `SRProcessor` already register several short options *twice*: `A`, `Q`, `S` and `t` are each claimed by two different flags, and in this tree `u` is too. The parser does not complain, the build does not complain, and the usage text cheerfully lists both. One registration wins, the other becomes a flag that exists in the source, appears in the help, and does absolutely nothing when you type it.

That is the benchmarking equivalent of a dead wire behind the dashboard. You pass `-t` expecting one behaviour, silently get the other, and then spend an afternoon constructing an elaborate explanation for a latency number that has a perfectly boring cause. The existing collisions were left alone on purpose — renaming a flag that lives in other people's run scripts is its own kind of breakage — but they are a standing trap for the next person adding an option.

The habit that costs ten seconds and prevents the afternoon:

```bash
grep -oE "add[A-Za-z]+Option\('([A-Za-z])'" ESProcessor.java | sort | uniq -d
```

The general lesson: **any namespace that silently accepts duplicates needs a check that lives outside the compiler.** Java would have stopped you declaring the same variable twice. It has no opinion whatsoever about you declaring the same command-line letter twice, because to the compiler those are just two method calls with a char argument. Wherever the language stops caring, you need a grep, a linter, or a test.

---

## How Good Engineers Think About Benchmarking

This codebase embodies several principles that distinguish rigorous benchmarking from hand-waving:

1. **Isolate the variable.** Each module tests one thing. The AEP module tests everything together. If a regression appears in AEP numbers, you run the component benchmarks to find which layer regressed.

2. **Control what you can, measure what you can't.** The LocalProvider controls injection rate precisely. CPU affinity controls thread placement. Warmup controls JIT behavior. What's left is the actual thing you want to measure.

3. **Don't trust averages.** The codebase records full latency distributions and reports percentiles (p50, p99, p99.9). An average of 10 microseconds could mean "everything takes 10us" or "half take 1us and half take 19us" — very different stories.

4. **Make it reproducible.** Every configuration parameter has a default value. The DDL file documents the exact configuration. Someone else can run the same benchmark and get comparable results.
