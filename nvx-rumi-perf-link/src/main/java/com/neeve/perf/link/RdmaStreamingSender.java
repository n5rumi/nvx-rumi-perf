/**
 * Copyright 2022 N5 Technologies, Inc
 *
 * This product includes software developed at N5 Technologies, Inc
 * (http://www.n5corp.com/) as well as software licenced to N5 Technologies,
 * Inc under one or more contributor license agreements. See the NOTICE
 * file distributed with this work for additional information regarding
 * copyright ownership.
 *
 * N5 Technologies licenses this file to you under the Apache License,
 * Version 2.0 (the "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at:
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.neeve.perf.link;

import java.text.DecimalFormat;

import com.neeve.emx.EmxFactory;
import com.neeve.emx.IEmxNwLnkClientEndpoint;
import com.neeve.emx.IEmxNwLnkPeerEndpoint;
import com.neeve.io.IOBuffer;
import com.neeve.perf.common.SystemProperties;
import com.neeve.stats.StatsLatencyWriter;
import com.neeve.tools.interactive.commands.AnnotatedCommand;
import com.neeve.util.UtlConstants;
import com.neeve.util.UtlThread;
import com.neeve.util.UtlTime;

@AnnotatedCommand.Command(keywords = "RdmaStreamingSender", description = "A blocking sender to test RDMA streaming sends")
public class RdmaStreamingSender extends AnnotatedCommand {
    @Option(shortForm = 'd', longForm = "descriptor", required = true, description = "The connection descriptor to use e.g. rdma://192.168.1.7:12000")
    private String _descriptor;

    @Option(shortForm = 'm', longForm = "messageSize", defaultValue = "256", required = true, description = "The size of the message to stream")
    private int _messageSize;

    @Option(shortForm = 't', longForm = "testCount", defaultValue = "100000000", description = "The test count")
    private int _testCount;

    @Option(shortForm = 'r', longForm = "testRate", defaultValue = "1000000", description = "The send rate")
    private int _testRate;

    @Option(shortForm = 'c', longForm = "cpuAffinityMask", description = "which CPU(s) to affinitize the sending thread to")
    private String _cpuAffinityMask;

    @Option(shortForm = 'o', longForm = "oneWayLatency", description = "whether to calculate one-way latency values")
    private boolean _oneWay;

    @Option(shortForm = 'i', longForm = "printIntervalStats", description = "whether to output stats at periodic intervals instead of only at the end")
    private boolean _printIntervalStats;

    @Option(shortForm = 'f', longForm = "dontWriteLatenciesToFile", description = "whether to suppress writing latency values to a file")
    private boolean _dontWriteLatenciesToFile;

    @Override
    final public void execute() throws Exception {
        // affinitize to CPU
        if (_cpuAffinityMask != null) {
            System.out.println("[RdmaStreamingSender] Affinitizing thread to CPU " + _cpuAffinityMask);
            UtlThread.setCPUAffinityMask(UtlThread.parseAffinityMask(_cpuAffinityMask));
        }

        // dump config props
        SystemProperties.dump();

        // dump test parameters
        DecimalFormat dfmt = new DecimalFormat("#,###");
        System.out.println("[RdmaStreamingSender] Message size:" + _messageSize);
        System.out.println("[RdmaStreamingSender] Test count:" + dfmt.format(_testCount));
        System.out.println("[RdmaStreamingSender] Test rate:" + dfmt.format(_testRate));
        System.out.println("[RdmaStreamingSender] CPU affinity mask:" + _cpuAffinityMask);
        System.out.println("[RdmaStreamingSender] One way latency:" + _oneWay);
        System.out.println("[RdmaStreamingSender] Print interval stats:" + _printIntervalStats);
        System.out.println("[RdmaStreamingSender] Write latencies to file:" + !_dontWriteLatenciesToFile);

        // establish connection
        System.out.println("[RdmaStreamingSender] Establishing link...");
        final IEmxNwLnkClientEndpoint cep = EmxFactory.getInstance().createNwLnkClientEndpoint(EmxFactory.EmxImpl.UCX, _descriptor, null);
        final IEmxNwLnkPeerEndpoint pep = cep.connect();

        // create the message write buffer
        System.out.println("[RdmaStreamingSender] Creating write buffer...");
        final IOBuffer writeBuffer = IOBuffer.create(_messageSize);

        // calculate nanoTime overhead
        System.out.println("[RdmaStreamingSender] Calculating nanoTime overhead...");
        long nanoTimeOverhead = 0l;
        long start = UtlTime.now();
        for (int i = 0; i < 100000000l; i++) {
            UtlTime.now();
        }
        nanoTimeOverhead = (UtlTime.now() - start) / 100000000l;
        System.out.println("[RdmaStreamingSender] ..." + nanoTimeOverhead + "ns");

        // create latency writer
        final StatsLatencyWriter lw = new StatsLatencyWriter("nw-write", _dontWriteLatenciesToFile ? null : "latencies.write.bin", _printIntervalStats);

        // run test
        System.out.println("[RdmaStreamingSender] Running test (" + _testCount + " messages)...");
        System.out.println("[RdmaStreamingSender] ...BufferSize=" + writeBuffer.getLength());
        int i = 0;
        long ts1, ts2;
        final long nanosPerMsg = _testRate > 0 ? (1000000000l / _testRate) : 0;
        long next = UtlTime.now() + nanosPerMsg;
        lw.start(_testRate, _testCount);
        while (i < _testCount) {
            ts1 = UtlTime.now();
            if (ts1 >= next) {
                pep.write(writeBuffer, 0, writeBuffer.getLength());
                ts2 = UtlTime.now();
                int latency = (int)(ts2 - ts1 - nanoTimeOverhead);
                if (_oneWay) latency /= 2;
                lw.write(latency);
                i++;
                next += nanosPerMsg;
            }
        }
        lw.stop();

        // done
        if (!_dontWriteLatenciesToFile) {
            System.out.println("[RdmaStreamingSender] Test complete (run rumi-reporter on latencies.write.bin to calculate latency stats).");
        }
        else {
            System.out.println("[RdmaStreamingSender] Test complete.");
        }
    }

    public static void main(String args[]) throws Exception {
        try {
            System.setProperty(UtlConstants.THREAD_CPUENABLEAFFINITYMASKS_PROPNAME, "true");
            RdmaStreamingSender sender = new RdmaStreamingSender();
            sender.run(args);
        }
        catch (Exception e) {
            System.out.println("[RdmaStreamingSLD_LIBRARY_PATH=/root/.nvx/native ender] Received exception during benchmark run - " + e);
        }
    }
}
