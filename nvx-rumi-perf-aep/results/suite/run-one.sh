#!/bin/bash
#
# Runs one AEP perf suite configuration on this box, as in results/tests.txt.
#
# usage: run-one.sh <base> <arm> <jvm> <opt> <tuning> <topology> <encoding> <role> <runid> [<xlsx> <row-col> <tput>]
#
#   base      suite root on this box, holding dist-<arm>/, native-<arm>/, template.xlsx, runs/, results/
#   arm       which dist to run, e.g. base or fix
#   jvm       oracle8 | zing8 | oracle17 | oracle21 | zulu8 | zulu17 | zing17
#   opt       latency | throughput
#   tuning    default | mem (nv.optimizeMemoryUsage=true) | cpu (nv.conservecpu=true)
#   topology  none | persist | cluster
#   encoding  serial | random
#   role      single | primary | backup (cluster runs: perf7 is primary, perf8 backup)
#   runid     unique run name; output goes to <base>/runs/<runid>/
#   xlsx      workbook name under <base>/results/ (copied from template.xlsx if missing)
#   row-col   0-based cell for Processor's -DOUTPUT_CELL
#   tput      true to write achieved throughput (one cell) instead of mean/50th/99th latency
#
# A primary waits at "Please start the backup" until <base>/runs/<runid>/go exists.
# Prints one line: RESULT <runid> <ok|fail> <secs> <detail>
#
set -u
BASE=$1; ARM=$2; JVM=$3; OPT=$4; TUNING=$5; TOPO=$6; ENC=$7; ROLE=$8; RUNID=$9
XLSX=${10:-}; CELL=${11:-}; TPUT=${12:-false}

DIST=$BASE/dist-$ARM
NATIVE=$BASE/native-$ARM
RUN=$BASE/runs/$RUNID
J17OPTS="--add-opens=java.base/jdk.internal.ref=ALL-UNNAMED --add-opens=java.base/java.nio=ALL-UNNAMED --add-opens=java.base/sun.nio.ch=ALL-UNNAMED --add-opens=java.base/java.io=ALL-UNNAMED --add-opens=java.base/java.lang=ALL-UNNAMED --add-exports=java.base/jdk.internal.misc=ALL-UNNAMED --add-opens=java.management/sun.management=ALL-UNNAMED"

case $JVM in
    oracle8)  JH=/work/java/jdk1.8.0_381; JOPTS="" ;;
    oracle17) JH=/work/java/jdk-17.0.9; JOPTS="$J17OPTS" ;;
    oracle21) JH=/work/java/jdk-21.0.8; JOPTS="$J17OPTS" ;;
    zulu8)    JH=/work/java/zulu8.74.0.17-ca-jdk8.0.392-linux_x64; JOPTS="" ;;
    zulu17)   JH=/work/java/zulu17.46.19-ca-jdk17.0.9-linux_x64; JOPTS="$J17OPTS" ;;
    zing8)    JH=/work/java/zing23.09.0.0-7-jdk8.0.382-linux_x64; JOPTS="-XX:+UseSTW -XX:+GPGCDoFixupPasses" ;;
    zing17)   JH=/work/java/zing23.09.0.0-7-jdk17.0.8.1-linux_x64; JOPTS="-XX:+UseSTW -XX:+GPGCDoFixupPasses $J17OPTS" ;;
    *) echo "RESULT $RUNID fail 0 unknown-jvm-$JVM"; exit 1 ;;
esac

# Java 11+ no longer ships JAXB, which VMConfigurer needs; <base>/jaxb holds jaxb-api 2.3.1 +
# jaxb-runtime 2.3.2 and their dependencies (the versions App Builder's generated apps use)
CP="$DIST/libs/*"
[ -n "$JOPTS" ] && [ "${JOPTS#*add-opens}" != "$JOPTS" ] && CP="$CP:$BASE/jaxb/*"

case $TUNING in
    default) MEM=false; CPU=false ;;
    mem)     MEM=true;  CPU=false ;;
    cpu)     MEM=false; CPU=true ;;
    *) echo "RESULT $RUNID fail 0 unknown-tuning-$TUNING"; exit 1 ;;
esac

# counts and rates from tests.txt
if [ "$OPT" = latency ]; then
    COUNT=1500000
    RATE=50000
    [ "$TOPO" = cluster ] && RATE=25000
else
    RATE=1000000
    COUNT=15000000
    [ "$ENC" = random ] && COUNT=5000000
fi
[ -n "${SUITE_COUNT:-}" ] && COUNT=$SUITE_COUNT   # smoke tests only

ARGS="--count $COUNT --rate $RATE --printIntervalStats --injectorCPUAffinityMask [2] --muxCPUAffinityMask [3] --busDetachedSendCPUAffinityMask [4]"
if [ "$TOPO" != none ]; then
    ARGS="$ARGS --enablePersistence --persisterLogLocation $RUN/rdat --persisterInitialLogLength 10 --persisterZeroOutInitial --persisterFlushUsingMappedMemory --persisterFlushOnCommit --persisterWriterCPUAffinityMask [5]"
fi
if [ "$TOPO" = cluster ]; then
    case $(hostname -s) in
        perf7) IFADDR=192.168.4.22 ;;
        perf8) IFADDR=192.168.4.24 ;;
        *) echo "RESULT $RUNID fail 0 cluster-runs-only-on-perf7-perf8"; exit 1 ;;
    esac
    ARGS="$ARGS --enableClustering --clusteringLocalIfAddr $IFADDR"
    if [ "$OPT" = throughput ]; then
        ARGS="$ARGS --clusteringDetachedSend --clusteringDetachedSenderCPUAffinityMask [6] --clusteringDetachedDispatch --clusteringDetachedDispatcherCPUAffinityMask [7]"
    fi
    case $JVM in zing*) ARGS="$ARGS --warmupTime 10" ;; esac
fi
ARGS="$ARGS --encoding protobuf.$ENC"

SYSPROPS="-Dnv.native.libdir=$NATIVE -Dnv.optimizefor=$OPT -Dnv.optimizeMemoryUsage=$MEM -Dnv.conservecpu=$CPU -Dnv.stats.latencywriter.usenative=false -Xms16g -Xmx16g"
if [ -n "$XLSX" ] && [ "$ROLE" != backup ]; then
    mkdir -p $BASE/results
    [ -e $BASE/results/$XLSX ] || cp $BASE/template.xlsx $BASE/results/$XLSX
    # options, not -D: ESProcessor always sets OUTPUT_THROUGHPUT from --outputThroughput (default
    # false), which overwrites a -DOUTPUT_THROUGHPUT=true
    ARGS="$ARGS --outputFile $BASE/results/$XLSX --outputCell $CELL"
    [ "$TPUT" = true ] && ARGS="$ARGS --outputThroughput"
fi

rm -rf $RUN
mkdir -p $RUN
ln -s $DIST/conf $RUN/conf
cd $RUN
CMD="LD_LIBRARY_PATH=$NATIVE numactl -m 0 $JH/bin/java $JOPTS $SYSPROPS -cp \"$CP\" com.neeve.perf.aep.engine.ESProcessor $ARGS"
echo "$CMD" > cmd.txt
echo "arm=$ARM jvm=$JVM opt=$OPT tuning=$TUNING topology=$TOPO encoding=$ENC role=$ROLE xlsx=$XLSX cell=$CELL tput=$TPUT host=$(hostname -s)" > params.txt

START=$(date +%s)
if [ "$ROLE" = primary ]; then
    # The processor reads one key at "Please start the backup". Feed it through a fifo once the
    # orchestrator creates <run>/go, and stop waiting as soon as the JVM is gone: a JVM that dies
    # before the prompt must not leave this script waiting for a go that never comes.
    mkfifo $RUN/stdin
    LD_LIBRARY_PATH=$NATIVE timeout 1800 numactl -m 0 $JH/bin/java $JOPTS $SYSPROPS -cp "$CP" com.neeve.perf.aep.engine.ESProcessor $ARGS > run.log 2>&1 < $RUN/stdin &
    JPID=$!
    exec 3> $RUN/stdin
    while kill -0 $JPID 2>/dev/null && [ ! -e $RUN/go ]; do sleep 0.2; done
    kill -0 $JPID 2>/dev/null && echo >&3
    wait $JPID
    RC=$?
    exec 3>&-
    rm -f $RUN/stdin
else
    LD_LIBRARY_PATH=$NATIVE timeout 1800 numactl -m 0 $JH/bin/java $JOPTS $SYSPROPS -cp "$CP" com.neeve.perf.aep.engine.ESProcessor $ARGS > run.log 2>&1 < /dev/null
    RC=$?
fi
SECS=$(( $(date +%s) - START ))
rm -rf $RUN/rdat

# the exit code is 0 even when a run fails, so judge by the output
PROCESSED=$(grep -m1 -o 'Processed [0-9,]* messages @ [0-9,]* msgs/sec' run.log | tr ' ' '_')
if [ "$ROLE" = backup ]; then
    STATUS=ok
    grep -q -E 'Exception in thread "main"|OutOfMemoryError' run.log && STATUS=fail
    DETAIL="backup-rc=$RC"
elif [ -n "$PROCESSED" ]; then
    STATUS=ok
    DETAIL=$PROCESSED
else
    STATUS=fail
    DETAIL="rc=$RC:$(grep -m1 -E 'Exception|Error' run.log | tr ' ' '_' | cut -c1-120)"
fi
echo "RESULT $RUNID $STATUS $SECS $DETAIL"
