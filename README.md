# Rumi Performance Benchmark Suite

This repository contains performance benchmarks for all major components of the Rumi runtime. The programs serve both as performance measurement tools and as sample code demonstrating Rumi best practices.

## Canonical Benchmark

The **AEP Module** (`nvx-rumi-perf-aep`) contains the canonical end-to-end benchmark used to measure Rumi's official performance metrics published in the [Rumi Performance Documentation](https://docs.rumi.systems/performance). This benchmark exercises the complete Receive-Process-Send flow of a clustered microservice.

## Repository Organization
This repository is organized as a multi-module Maven project. Each Maven module contains programs pertaining to a specific Rumi runtime module. For example, the `nvx-rumi-perf-serialization` module contains programs that benchmark message serialization and deserialization, `nvx-rumi-perf-persistence` contains programs that benchmark the various message and data persisters and so on and so forth. The build process creates a single distribution containing all benchmark modules and their dependencies.

## Modules

Each module benchmarks a specific Rumi component:

| Rumi Module          | Maven Module                 | Description |
|:---------------------|:-----------------------------|:------------|
| Time                 | nvx-rumi-perf-time           | Time API overhead benchmarks |
| Encoding (ADM)       | nvx-rumi-perf-serialization  | Message serialization/deserialization |
| Link                 | nvx-rumi-perf-link           | Cluster replication link throughput and latency |
| Messaging (SMA)      | nvx-rumi-perf-messaging      | Pub/sub messaging layer performance |
| Persistence          | nvx-rumi-perf-persistence    | Message and data persistence |
| Store (ODS)          | nvx-rumi-perf-storage        | Object store operations |
| Engine (AEP)         | nvx-rumi-perf-aep            | **End-to-end canonical benchmark** |

Detailed documentation for each module can be found in the [Rumi Performance Documentation](https://docs.rumi.systems/performance/benchmark-suite).

## Pre-built Distributions

Pre-built distributions are available for download for every Rumi release. If you want to run benchmarks without building from source, see the [Benchmark Suite documentation](https://docs.rumi.systems/performance/benchmark-suite) for information on downloading distributions and running benchmarks.

## Build

### Set Up Your Environment

#### Install Maven
This repository is built using Maven. Published distributions use Maven 3.5.4. You can download the binaries for this Maven version from [here](https://archive.apache.org/dist/maven/maven-3/3.5.4/binaries/). Later versions of Maven should also work. If you are new to Maven, you can find installation instructions [here](https://maven.apache.org/index.html).

#### Install Java
This repository is built using JDK 8. You can download JDK 8 from [here](https://www.oracle.com/in/java/technologies/javase/javase8u211-later-archive-downloads.html).

#### Set JAVA_HOME
After installing Java 8, set JAVA_HOME to the root directory of the JDK 8 installation. This will ensure that Maven picks up the installed JDK for the build.

### Build

#### Clone The Repository

```bash
git clone https://github.com/rumidata/nvx-rumi-perf.git
cd nvx-rumi-perf
```

#### Build The Repository Modules

```bash
mvn clean install
```

This builds all modules but does not create deployable distributions.

#### Build Distribution

To build a deployable distribution, specify a platform profile:

```bash
# For Linux (recommended for performance testing)
mvn -P linux-x86-64 clean install

# For macOS (development only)
mvn -P osx-x86-64 clean install

# For Windows (development only)
mvn -P win-x86-64 clean install
```

The distribution is created in `nvx-rumi-perf-dist/target/`.

## Documentation

Complete documentation for the Rumi Performance Benchmark Suite is available at:

**[Rumi Performance Documentation](https://docs.rumi.systems/performance)**

This includes:
- **[Canonical Benchmark Results](https://docs.rumi.systems/performance/canonical-benchmark)** - Official end-to-end performance metrics
- **[Benchmark Suite Modules](https://docs.rumi.systems/performance/benchmark-suite/modules)** - Detailed documentation for all 7 benchmark modules
- **[Test Methodology](https://docs.rumi.systems/performance/canonical-benchmark/test-description)** - Complete test configuration and methodology
