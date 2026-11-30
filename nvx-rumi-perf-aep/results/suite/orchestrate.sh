#!/bin/bash
#
# Runs one lane of a suite plan from the bastion (perf1), one run at a time.
#
# usage: orchestrate.sh <plan.tsv> <lane> <remote base>
#
#   plan.tsv     lines: lane runid arm jvm opt tuning topology encoding xlsx cell tput (tab separated)
#   lane         single: runs go to $SINGLE_HOST
#                cluster: primary on $PRIMARY_HOST, backup on $BACKUP_HOST
#   remote base  the suite root on the lab boxes, e.g. /work/rumi-core/perfab/ab667
#
# Writes progress to <lane>.log next to the plan. Touch STOP next to the plan to stop after the
# current run. Run it under nohup; it needs nothing but bash and ssh.
#
set -u
PLAN=$1; LANE=$2; RBASE=$3
HERE=$(cd $(dirname $PLAN) && pwd)
LOG=$HERE/$LANE.log
SINGLE_HOST=${SINGLE_HOST:-192.168.3.26}    # perf9
PRIMARY_HOST=${PRIMARY_HOST:-192.168.3.22}  # perf7
BACKUP_HOST=${BACKUP_HOST:-192.168.3.24}    # perf8
# the backup logs this once it has joined the primary (seen on 4.0.667)
BACKUP_READY_REGEX=${BACKUP_READY_REGEX:-'Engine started \[.*Backup'}
BACKUP_SETTLE_SECS=${BACKUP_SETTLE_SECS:-3}
# smoke tests only: shorten every run
ENVP=""
[ -n "${SUITE_COUNT:-}" ] && ENVP="SUITE_COUNT=$SUITE_COUNT"
# -n: the plan is read on stdin, and ssh would otherwise swallow it
SSH="ssh -n -p 2908 -o BatchMode=yes -o ConnectTimeout=15 -o ServerAliveInterval=30"

log() { echo "$(date '+%F %T') $*" >> $LOG; }

# waits up to $3 wall-clock seconds for regex $2 in the run log of run $1 on host $4; gives up
# early if process $5 (the local ssh running that side) has already exited
wait_for() {
    local runid=$1 regex=$2 secs=$3 host=$4 pid=${5:-} found=1
    local deadline=$(( $(date +%s) + secs ))
    while [ $(date +%s) -lt $deadline ]; do
        if $SSH root@$host "grep -q -E '$regex' $RBASE/runs/$runid/run.log 2>/dev/null"; then
            found=0
            deadline=0
        elif [ -n "$pid" ] && ! kill -0 $pid 2>/dev/null; then
            deadline=0
        else
            sleep 1
        fi
    done
    return $found
}

run_single() {
    local runid=$1; shift
    local out
    out=$($SSH root@$SINGLE_HOST "$ENVP bash $RBASE/suite/run-one.sh $RBASE $1 $2 $3 $4 $5 $6 single $runid $7 $8 $9" 2>&1 | grep '^RESULT')
    log "${out:-RESULT $runid fail 0 no-result-line}"
}

run_cluster() {
    local runid=$1; shift
    local pout bout ppid bpid
    pout=$HERE/.p.$runid
    bout=$HERE/.b.$runid
    $SSH root@$PRIMARY_HOST "$ENVP bash $RBASE/suite/run-one.sh $RBASE $1 $2 $3 $4 $5 $6 primary $runid $7 $8 $9" > $pout 2>&1 &
    ppid=$!
    if wait_for $runid 'Please start the backup' 180 $PRIMARY_HOST $ppid; then
        $SSH root@$BACKUP_HOST "$ENVP bash $RBASE/suite/run-one.sh $RBASE $1 $2 $3 $4 $5 $6 backup $runid" > $bout 2>&1 &
        bpid=$!
        wait_for $runid "$BACKUP_READY_REGEX" 180 $BACKUP_HOST $bpid || log "WARN $runid backup-ready-not-seen"
        sleep $BACKUP_SETTLE_SECS
        $SSH root@$PRIMARY_HOST "touch $RBASE/runs/$runid/go"
        wait $ppid
        # the primary ends the cluster; give the backup time to follow, then stop it
        local i=0
        while kill -0 $bpid 2>/dev/null && [ $i -lt 300 ]; do sleep 1; i=$((i + 1)); done
        if kill -0 $bpid 2>/dev/null; then
            $SSH root@$BACKUP_HOST "pkill -f 'runs/$runid/rdat'"
            log "WARN $runid backup-killed-after-300s"
            wait $bpid
        fi
        log "$(grep -m1 '^RESULT' $pout || echo "RESULT $runid fail 0 no-primary-result")"
        log "$(grep -m1 '^RESULT' $bout | sed 's/^RESULT/BACKUP/' || echo "BACKUP $runid fail 0 no-backup-result")"
    else
        $SSH root@$PRIMARY_HOST "pkill -f 'runs/$runid/rdat'"
        wait $ppid
        log "RESULT $runid fail 0 primary-never-prompted"
    fi
    rm -f $pout $bout
}

log "START lane=$LANE plan=$PLAN runs=$(awk -F'\t' -v l=$LANE '$1==l' $PLAN | wc -l)"
while IFS=$'\t' read -r lane runid arm jvm opt tuning topo enc xlsx cell tput; do
    [ "$lane" = "$LANE" ] || continue
    if [ -e $HERE/STOP ]; then
        log "STOPPED before $runid"
        break
    fi
    log "BEGIN $runid"
    if [ "$LANE" = cluster ]; then
        run_cluster $runid $arm $jvm $opt $tuning $topo $enc $xlsx $cell $tput
    else
        run_single $runid $arm $jvm $opt $tuning $topo $enc $xlsx $cell $tput
    fi
done < $PLAN
log "END lane=$LANE"
