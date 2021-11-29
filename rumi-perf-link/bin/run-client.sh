#!/bin/bash

if [ "$LD_LIBRRARY_PATH" == "" ] ; then
    export LD_LIBRARY_PATH=/root/.nvx/native
    echo "set LD_LIBRARY_PATH to: $LD_LIBRARY_PATH"
fi

#JVM_OPTS="-verbose:gc"
#JVM_OPTS="$JVM_OPTS -XX:+UnlockDiagnosticVMOptions"
#JVM_OPTS="$JVM_OPTS -XX:+TraceClassLoading"
#JVM_OPTS="$JVM_OPTS -XX:+PrintCompilation"
#JVM_OPTS="$JVM_OPTS -XX:+LogCompilation"
#JVM_OPTS="$JVM_OPTS -XX:+PrintNativeNMethods"
#JVM_OPTS="$JVM_OPTS -XX:+LogEvents"
JVM_OPTS="$JVM_OPTS -XX:MaxInlineSize=2810"
JVM_OPTS="$JVM_OPTS -XX:FreqInlineSize=128"
#JVM_OPTS="$JVM_OPTS -XX:-BackgroundCompilation"
JVM_OPTS="$JVM_OPTS -Dnv.time.usenative=true"
#JVM_OPTS="$JVM_OPTS -XX:+UseOnStackReplacement"
#JVM_OPTS="$JVM_OPTS -XX:CICompilerCount=2"
#JVM_OPTS="$JVM_OPTS -XX:+UnlockCommercialFeatures -XX:StartFlightRecording=filename=latencies.jfr"

# Zing Support help requests
JVM_OPTS="$JVM_OPTS -Xloggc:gc_%t_%p.log -verbose:gc -XX:+PrintGCDetails"


# JDK DEBUG
#JVM_OPTS="$JVM_OPTS -XX:+WizardMode"
#JVM_OPTS="$JVM_OPTS -XX:+DebugDeoptimization"
#JVM_OPTS="$JVM_OPTS -XX:+PrintDeoptimizationDetails"
#JVM_OPTS="$JVM_OPTS -XX:+TraceDeoptimization"
#JVM_OPTS="$JVM_OPTS -XX:+TraceFrequencyInlining"
#JVM_OPTS="$JVM_OPTS -XX:+PrintNativeNMethods"
#JVM_OPTS="$JVM_OPTS -XX:+PrintDependencies"

# JDK9 Refelction
#JVM_OPTS="$JVM_OPTS --add-opens java.base/jdk.internal.ref=ALL-UNNAMED"
#JVM_OPTS="$JVM_OPTS --add-opens java.base/java.nio=ALL-UNNAMED"

#JVM_OPTS="$JVM_OPTS -XX:+UnlockExperimentalVMOptions"
#JVM_OPTS="$JVM_OPTS -XX:AOTLibrary=./libs/1/rdma.so"



#numactl -c 1,2,3 \
echo "using java from: $JAVA_HOME/bin/java"
echo $JAVA_HOME/bin/java $JVM_OPTS -cp "libs/*" com.neeve.perf.link.emx.RdmaStreamingSender -d rdma://100.101.102.20:13337 
#$JAVA_HOME/bin/java $JVM_OPTS -cp "libs/*" com.neeve.perf.link.emx.RdmaStreaminSenderMain rdma://100.101.102.20:13337 

