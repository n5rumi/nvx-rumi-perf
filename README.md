# Rumi Performance Benchmark Suite

This repository contains performance benchmarks for the Rumi microservice runtime. For detailed documentation on each module, see the [Rumi Perf Wiki](https://github.com/neeveresearch/nvx-rumi-perf/wiki).

## Overview

The Rumi Perf repository provides comprehensive benchmarks to measure the performance of individual Rumi modules as well as end-to-end system performance. Each benchmark is designed to:

- Measure realistic workload performance
- Provide reproducible results
- Serve as sample code demonstrating best practices
- Enable performance tracking across releases

## Modules

The repository contains the following benchmark modules:

| Module | Component | Description |
|--------|-----------|-------------|
| [nvx-rumi-perf-time](https://github.com/neeveresearch/nvx-rumi-perf/wiki/Time-Module) | Time API | Benchmarks time acquisition overhead |
| [nvx-rumi-perf-serialization](https://github.com/neeveresearch/nvx-rumi-perf/wiki/Serialization-Module) | ADM (Encoding) | Benchmarks message serialization/deserialization |
| [nvx-rumi-perf-link](https://github.com/neeveresearch/nvx-rumi-perf/wiki/Link-Module) | Link Layer | Benchmarks cluster replication link latency |
| [nvx-rumi-perf-messaging](https://github.com/neeveresearch/nvx-rumi-perf/wiki/Messaging-Module) | SMA (Messaging) | Benchmarks messaging layer performance |
| [nvx-rumi-perf-persistence](https://github.com/neeveresearch/nvx-rumi-perf/wiki/Persistence-Module) | Persistence | Benchmarks message and data persistence |
| [nvx-rumi-perf-storage](https://github.com/neeveresearch/nvx-rumi-perf/wiki/Storage-Module) | ODS (Store) | Benchmarks object store operations |
| [nvx-rumi-perf-aep](https://github.com/neeveresearch/nvx-rumi-perf/wiki/AEP-Module) | AEP Engine | **Canonical end-to-end benchmark** |

### nvx-rumi-perf-models
Contains the models that define the messages and state entities used by the various benchmark programs.

### nvx-rumi-perf-common
Contains common utilities used by the various benchmark programs.

## Building the Repository

### Prerequisites

- Java 8 or later
- Maven 3.5.4 or later
- Linux with NUMA support (recommended for performance testing)

### Build Instructions

1. Ensure Maven is installed
2. Clone this repository
3. Set JAVA_HOME environment variable to point to your Java 8+ installation
4. Build all modules:

```bash
mvn clean install
```

5. Build distributions for Linux (recommended for performance testing):

```bash
mvn -P linux-x86-64 clean install
```

**Note**: Only Linux distributions include Rumi native libraries required for zero-garbage operation.

## Running Benchmarks

Each module produces a standalone distribution containing all dependencies. To run a benchmark:

```bash
# Extract the distribution
tar xvf nvx-rumi-perf-{module}-{version}-dist-linux-x86-64.tar.gz

# Run a benchmark
$JAVA_HOME/bin/java -cp "libs/*" {BenchmarkClass} {parameters}
```

See the [wiki documentation](https://github.com/neeveresearch/nvx-rumi-perf/wiki) for specific benchmark programs and parameters for each module.

## Canonical Benchmark

The **[AEP Module](https://github.com/neeveresearch/nvx-rumi-perf/wiki/AEP-Module)** contains the canonical benchmark used to measure Rumi's end-to-end performance. This benchmark exercises the complete Receive-Process-Send flow of a clustered microservice and is used to publish official Rumi performance numbers.

## Documentation

For detailed documentation on each module, benchmark programs, and typical results, visit the [Rumi Perf Wiki](https://github.com/neeveresearch/nvx-rumi-perf/wiki).

## Distributions

Distributions are available for:
- `linux-x86-64` (recommended for performance testing)
- `osx-x86-64` (development only)
- `win-x86-64` (development only)

Distributions can be downloaded from the Neeve artifact repository:

```bash
wget http://nexus.rumidata.io:8081/repository/maven-public/com/neeve/nvx-rumi-perf-{module}/{version}/nvx-rumi-perf-{module}-{version}-dist-{arch}.tar.gz
```

## Versioning

A Perf release is published for each Rumi release. The Perf release version matches the corresponding Rumi version.

## License

See [LICENSE](LICENSE) and [NOTICE](NOTICE) files for licensing information.
