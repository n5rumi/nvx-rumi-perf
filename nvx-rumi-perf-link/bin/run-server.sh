#!/bin/bash
if [ "$LD_LIBRARY_PATH" == "" ] ; then
    export LD_LIBRARY_PATH=/root/.nvx/native
fi

#JVM_OPTS="-XX:+PrintCompilation"
#JVM_OPTS="-verbose:jni"
#JVM_OPTS="$JVM_OPTS --add-opens java.base/jdk.internal.ref=ALL-UNNAMED"
#JVM_OPTS="$JVM_OPTS --add-opens java.base/java.nio=ALL-UNNAMED"

# native ops? not sure why this is needed
JVM_OPTS="$JVM_OPTS -Djava.library.path=/root/.nvx/native"
JVM_OPTS="$JVM_OPTS -Dnv.time.usenative=true"
JVM_OPTS="$JVM_OPTS -Dnv.native.suppressextraction=true"
JVM_OPTS="$JVM_OPTS -Dnv.native.exitifnonativelibs=true"


#JAVA9
#JVM_OPTS="$JVM_OPTS --add-opens java.base/jdk.internal.ref=ALL-UNNAMED"
#JVM_OPTS="$JVM_OPTS --add-opens java.base/java.nio=ALL-UNNAMED"

#JAVA17
#JVM_OPTS="$JVM_OPTS --add-exports java.base/jdk.internal.misc=ALL-UNNAMED"
#JVM_OPTS="$JVM_OPTS --add-exports=java.base/sun.nio.ch=ALL-UNNAMED"

$JAVA_HOME/bin/java \
$JVM_OPTS \
-cp "libs/*" \
com.neeve.perf.link.emx.RdmaStreamingReceiver \
-d rdma://100.101.102.30:13337
