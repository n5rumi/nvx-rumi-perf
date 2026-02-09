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
```

The AEP benchmark is configured via environment variables in `nvx-rumi-perf-aep/conf/config.xml` using the pattern `${VAR_NAME::default}` (e.g., `DRIVER_TEST_COUNT`, `DRIVER_TEST_RATE`, `PERSISTENCE_ENABLED`).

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

- **No unit tests**: This is a benchmark suite, not a test suite. "Tests" are the benchmarks themselves, outputting performance metrics rather than pass/fail assertions.
- **Java 8 only**: The Maven compiler plugin targets source/target 1.8.
- **Platform-sensitive**: Real performance numbers require Linux with CPU affinity (`UtlThread.setCPUAffinityMask()`), native libraries (`nvx-rumi-native` classifier), and proper JVM tuning. macOS/Windows builds are for development only.
- **Two encoding formats**: Quark is Rumi's custom zero-copy binary format optimized for ultra-low latency; Protobuf is included for compatibility benchmarking.
