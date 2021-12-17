#!/bin/bash

if [ "$LD_LIBRARY_PATH" == "" ] ; then
    export LD_LIBRARY_PATH=/root/.nvx/native
fi

#JVM_OPTS="-XX:+PrintCompilation"
#JVM_OPTS="-verbose:jni"
#JVM_OPTS="$JVM_OPTS --add-opens java.base/jdk.internal.ref=ALL-UNNAMED"
#JVM_OPTS="$JVM_OPTS --add-opens java.base/java.nio=ALL-UNNAMED"
#numactl --physcpubind=1,2,3 \
$JAVA_HOME/bin/java \
$JVM_OPTS \
-cp "libs/*" \
com.neeve.perf.link.emx.RdmaStreamingReceiver \
-d rdma://100.101.102.20:13337
