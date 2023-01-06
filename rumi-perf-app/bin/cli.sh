#!/bin/bash

#
# for usage
#
function usage()
{
    echo ERR "usage: $0 [-v] [-d] [-r] [-h] [-p <profile>] app"
    echo ERR "  V: verbose running mode"
    echo ERR "  D: pass java debugging args"
    echo ERR "  H: print this help list"
    echo ERR "  I: print info about this process"
    echo ERR "  P: the configuration profile to use"
}

#
# parse the command args
#
PROFILE="neeve-lab"
HELP=""
VERBOSE=""
RECORD=""
DEBUG=""
while true; do
    case "$1" in
        -H ) HELP="true"; shift ;;
        -V ) VERBOSE="true"; shift ;;
        -D ) DEBUG="true"; shift ;;
        -R ) RECORD="true"; shift ;;
        -P ) shift ; PROFILE="$1"; shift ;;
        -- ) shift; break ;;
        * ) break ;;
    esac
done

#
# print help?
#
if [ "$HELP" == "true" ] ; then
    usage
    exit 0
fi

#
# prepare classpath
#
cp=""
for fls in `find . -name "*.jar"`
do
    cp=$fls:$cp
done

#
# prepare command 
#
args="-Xmx16g -Xms16g com.nv.rumi.wordanalyzer.processor.client.Cli $@"
if [ "$DEBUG" == "true" ] ; then
    echo "debug mode enabled..."
    args="$args -verbose:class -XX:NativeMemoryTracking=detail"
    args="$args"
fi
if [ "$RECORD" == "true" ] ; then
    args="-XX:+UnlockCommercialFeatures -XX:+FlightRecorder -XX:StartFlightRecording=duration=3600s,settings=full,filename=naep.jfr $args"
fi
cmd="$JAVA_HOME/bin/java -cp $cp -Dnv.ddl.profiles=$PROFILE -Dnv.ddl.skiplateescapes=true $args"
if [ "$VERBOSE" == "true" ] ; then
    echo $cmd
fi

#
# set LD_LIBRARY_PATH for native
#
if [ "$LD_LIBRARY_PATH" == "" ] ; then
    export LD_LIBRARY_PATH=~/.nvx/native
fi

#
# launch
#
if [ "$VERBOSE" == "true" ] ; then
    echo $cmd
fi
exec $cmd
