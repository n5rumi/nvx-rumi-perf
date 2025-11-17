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

Detailed documentation for each module can be found in the [Perf Wiki](https://github.com/rumidata/nvx-rumi-perf/wiki).

## Releases

This section describes released distributions available for download. If you only want to run benchmarks using pre-built distributions, this section has everything you need. If you want to build from source, skip to the [Build](#build) section.

### Versioning
A Perf release is published for every release of Rumi Core. The published release has the same version as the corresponding Rumi Core release. Each perf release produces a distribution which can be downloaded, unarchived, and used to run benchmarks without requiring a build.

### Distribution Naming
The distribution is named as follows:

`nvx-rumi-perf-dist-{version}-{arch}.tar.gz` (Linux and macOS)
`nvx-rumi-perf-dist-{version}-{arch}.zip` (Windows)

Valid values for `arch` are as follows:
- linux-x86-64
- osx-x86-64
- win-x86-64

For example, the `linux-x86-64` distribution produced by the `4.0.0` perf release is named `nvx-rumi-perf-dist-4.0.0-linux-x86-64.tar.gz`

**Note**: Only Linux distributions include Rumi native libraries required for zero-garbage operation. Windows and OSX distributions can be run for development purposes, but Linux distributions are required for full performance optimization.

### Distribution Repository

Distributions can be downloaded from the Neeve artifact repository.

**Download**:

```bash
wget https://nexus.n5corp.com/repository/maven-public/com/neeve/nvx-rumi-perf-dist/{version}/nvx-rumi-perf-dist-{version}-{arch}.tar.gz
```

**Example** - Download the `linux-x86-64` distribution from the `4.0.0` perf release:

```bash
wget https://nexus.n5corp.com/repository/maven-public/com/neeve/nvx-rumi-perf-dist/4.0.0/nvx-rumi-perf-dist-4.0.0-linux-x86-64.tar.gz
```

## Build
This section describes how to build the distribution from source. Please skip this section in case you are only interested in running tests using downloaded distributions.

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

## Running Benchmarks

### Extract Distribution

**Linux/macOS:**
```bash
tar xvf nvx-rumi-perf-dist-{version}-{arch}.tar.gz
cd nvx-rumi-perf-{version}
```

**Windows:**
```cmd
unzip nvx-rumi-perf-dist-{version}-win-x86-64.zip
cd nvx-rumi-perf-{version}
```

This creates the following structure:
```
nvx-rumi-perf-{version}/
├── conf/      # Configuration files
└── libs/      # All JARs from all modules and their dependencies
```

### Run a Benchmark

**With Java 8:**

*Linux/macOS:*
```bash
$JAVA_HOME/bin/java -cp "libs/*" {BenchmarkClass} {parameters}
```

*Windows:*
```cmd
%JAVA_HOME%\bin\java -cp "libs\*" {BenchmarkClass} {parameters}
```

**With Java 11 or later:**

When running with Java 11 and beyond, additional Java modules need to be opened. Add the following JVM parameters:

*Linux/macOS:*
```bash
$JAVA_HOME/bin/java \
  --add-opens=java.base/jdk.internal.ref=ALL-UNNAMED \
  --add-opens=java.base/sun.nio.ch=ALL-UNNAMED \
  --add-opens=java.base/java.lang=ALL-UNNAMED \
  --add-opens=java.base/java.nio=ALL-UNNAMED \
  --add-opens=java.base/java.io=ALL-UNNAMED \
  --add-opens=java.management/sun.management=ALL-UNNAMED \
  --illegal-access=warn \
  -cp "libs/*" {BenchmarkClass} {parameters}
```

*Windows:*
```cmd
%JAVA_HOME%\bin\java ^
  --add-opens=java.base/jdk.internal.ref=ALL-UNNAMED ^
  --add-opens=java.base/sun.nio.ch=ALL-UNNAMED ^
  --add-opens=java.base/java.lang=ALL-UNNAMED ^
  --add-opens=java.base/java.nio=ALL-UNNAMED ^
  --add-opens=java.base/java.io=ALL-UNNAMED ^
  --add-opens=java.management/sun.management=ALL-UNNAMED ^
  --illegal-access=warn ^
  -cp "libs\*" {BenchmarkClass} {parameters}
```

**Example** - Run serialization benchmark:

*With Java 8 (Linux/macOS):*
```bash
$JAVA_HOME/bin/java -cp "libs/*" com.neeve.perf.serialization.Driver --provider protobuf.random
```

*With Java 11+ (Linux/macOS):*
```bash
$JAVA_HOME/bin/java \
  --add-opens=java.base/jdk.internal.ref=ALL-UNNAMED \
  --add-opens=java.base/sun.nio.ch=ALL-UNNAMED \
  --add-opens=java.base/java.lang=ALL-UNNAMED \
  --add-opens=java.base/java.nio=ALL-UNNAMED \
  --add-opens=java.base/java.io=ALL-UNNAMED \
  --add-opens=java.management/sun.management=ALL-UNNAMED \
  --illegal-access=warn \
  -cp "libs/*" com.neeve.perf.serialization.Driver --provider protobuf.random
```

*With Java 8 (Windows):*
```cmd
%JAVA_HOME%\bin\java -cp "libs\*" com.neeve.perf.serialization.Driver --provider protobuf.random
```

*With Java 11+ (Windows):*
```cmd
%JAVA_HOME%\bin\java ^
  --add-opens=java.base/jdk.internal.ref=ALL-UNNAMED ^
  --add-opens=java.base/sun.nio.ch=ALL-UNNAMED ^
  --add-opens=java.base/java.lang=ALL-UNNAMED ^
  --add-opens=java.base/java.nio=ALL-UNNAMED ^
  --add-opens=java.base/java.io=ALL-UNNAMED ^
  --add-opens=java.management/sun.management=ALL-UNNAMED ^
  --illegal-access=warn ^
  -cp "libs\*" com.neeve.perf.serialization.Driver --provider protobuf.random
```

See the [Perf Wiki](https://github.com/rumidata/nvx-rumi-perf/wiki) for specific benchmark classes and parameters for each module.

## Next Steps
Detailed information about each of the perf modules, the test programs contained in each module and various parameters to those tests can be found in the [Perf Wiki](https://github.com/rumidata/nvx-rumi-perf/wiki).
