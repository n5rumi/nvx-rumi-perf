#!/bin/bash
if [ "$LD_LIBRARY_PATH" == "" ] ; then
    export LD_LIBRARY_PATH=/root/.nvx/native
fi

# native ops? not sure why this is needed
JVM_OPTS="$JVM_OPTS -Djava.library.path=/root/.nvx/native"
JVM_OPTS="$JVM_OPTS -Dnv.time.usenative=true"
JVM_OPTS="$JVM_OPTS -Dnv.native.suppressextraction=true"
JVM_OPTS="$JVM_OPTS -Dnv.native.exitifnonativelibs=true"


JVM_OPTS="$JVM_OPTS -Xms30G"
JVM_OPTS="$JVM_OPTS -Xmx30G"
#JVM_OPTS="$JVM_OPTS -verbose:gc"
#JVM_OPTS="$JVM_OPTS -verbose:jni"
#JVM_OPTS="$JVM_OPTS -verbose:vm"
JVM_OPTS="$JVM_OPTS -XX:+PrintFlagsFinal"
#JVM_OPTS="$JVM_OPTS -XX:+UnlockCommercialFeatures -XX:+FlightRecorder -XX:StartFlightRecording=duration=600s,settings=full,filename=./ucx.jfr"
#JVM_OPTS="$JVM_OPTS -XX:+AlwaysPreTouch"
#JVM_OPTS="$JVM_OPTS -XX:MaxInlineSize=256"
#JVM_OPTS="$JVM_OPTS -XX:-UseOnStackReplacement"
#JVM_OPTS="$JVM_OPTS -XX:FreqInlineSize=1024"
#JVM_OPTS="$JVM_OPTS -XX:LoopMaxUnroll=64 -XX:LoopUnrollMin=4"
#JVM_OPTS="$JVM_OPTS -XX:MaxRecursiveInlineLevel=1000"
#JVM_OPTS="$JVM_OPTS -Xloggc:gc_%t_%p.log -verbose:gc -XX:+PrintGCDetails"


#JAVA9
#JVM_OPTS="$JVM_OPTS --add-opens java.base/jdk.internal.ref=ALL-UNNAMED"
#JVM_OPTS="$JVM_OPTS --add-opens java.base/java.nio=ALL-UNNAMED"

#JAVA17
#JVM_OPTS="$JVM_OPTS --add-exports java.base/jdk.internal.misc=ALL-UNNAMED"
#JVM_OPTS="$JVM_OPTS --add-exports=java.base/sun.nio.ch=ALL-UNNAMED"
#JVM_OPTS="$JVM_OPTS -XX:+AlwaysCompileLoopMethods"
#JVM_OPTS="$JVM_OPTS -XX:+UnlockExperimentalVMOptions -XX:+UseEpsilonGC"

#DEBUGGING
#JVM_OPTS="$JVM_OPTS -XX:+WizardMode"
#JVM_OPTS="$JVM_OPTS -XX:+PrintNativeNMethods"
#JVM_OPTS="$JVM_OPTS -XX:+ProfileTraps"
#JVM_OPTS="$JVM_OPTS -XX:+TieredCompilation -XX:TieredStopAtLevel=4"
#JVM_OPTS="$JVM_OPTS -XX:+BindGCTaskThreadsToCPUs"
#JVM_OPTS="$JVM_OPTS -XX:+TraceOnStackReplacement"
#JVM_OPTS="$JVM_OPTS -XX:+CICompileOSR"
#JVM_OPTS="$JVM_OPTS -XX:+InlineIntrinsics"

#JVM_OPTS="$JVM_OPTS -XX:+PrintCompilation"
#JVM_OPTS="$JVM_OPTS -XX:+PrintDeoptimizationDetails"
#JVM_OPTS="$JVM_OPTS -XX:+DebugDeoptimization"

#JVM_OPTS="$JVM_OPTS -XX:+TraceInlineCacheClearing"
#JVM_OPTS="$JVM_OPTS -XX:+CICompilerCountPerCPU"
#JVM_OPTS="$JVM_OPTS -XX:NmethodSweepActivity=0"
#JVM_OPTS="$JVM_OPTS -XX:+AlwaysCompileLoopMethods"

#JVM_OPTS="$JVM_OPTS -XX:+UnlockDiagnosticVMOptions"
#JVM_OPTS="$JVM_OPTS -XX:+LogCompilation"
#JVM_OPTS="$JVM_OPTS -XX:LogFile=jvm.log"


#JVM_OPTS=#JVM_OPTS="$JVM_OPTS -XX:+PrintInlining"
#JVM_OPTS="$JVM_OPTS -XX:-DisplayVMOutput"
#JVM_OPTS="$JVM_OPTS -XX:+LogVMOutput"
#JVM_OPTS="$JVM_OPTS -XX:LogFile=jvm.log"


#JVM_OPTS="$JVM_OPTS -Xss4M"
#JVM_OPTS="$JVM_OPTS -XX:+MinimizeJNICriticalLock"
#JVM_OPTS="$JVM_OPTS -XX:-UseOptimizedFutexFlags"

rm latencies*

echo JAVA_OPTS: $JVM_OPTS
$JAVA_HOME/bin/java \
$JVM_OPTS \
-cp "libs/*" \
com.neeve.perf.link.emx.RdmaStreamingSender \
-d rdma://100.101.102.10:12000 \
-t 200000000 \
-c [0] \
-r 1000000 \
-m 256


#-s 





