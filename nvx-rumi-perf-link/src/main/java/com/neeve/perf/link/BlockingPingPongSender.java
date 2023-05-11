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

import com.neeve.emx.EmxNwLnkConnector;
import com.neeve.emx.EmxNwLnk;
import com.neeve.io.IOBuffer;
import com.neeve.perf.common.SystemProperties;
import com.neeve.stats.StatsLatencyWriter;
import com.neeve.tools.interactive.commands.AnnotatedCommand;
import com.neeve.util.UtlConstants;
import com.neeve.util.UtlThread;
import com.neeve.util.UtlTime;

@AnnotatedCommand.Command(keywords = "BlockingPingPongSender", description = "A blocking sender to test ping pong performance using EMX links")
public class BlockingPingPongSender extends AnnotatedCommand {
    @Option(shortForm = 'd', longForm = "descriptor", required = true, description = "The connection descriptor to use e.g. tcp://192.168.1.7:12000&localifaddr=192.168.1.8&localport=12000&tcpnodelay=true")
    private String _descriptor;

    @Option(shortForm = 'm', longForm = "messageSize", defaultValue = "256", required = true, description = "The size of the message to ping pong")
    private int _messageSize;

    @Option(shortForm = 'c', longForm = "testCount", defaultValue = "10000000", description = "The number of messages to send")
    private int _testCount;

    @Option(shortForm = 'r', longForm = "testRate", defaultValue = "10000", description = "The rate at which to send messages")
    private int _testRate;

    @Option(shortForm = 'a', longForm = "cpuAffinityMask", description = "which CPU(s) to affinitize the sending thread to")
    private String _cpuAffinityMask;

    @Option(shortForm = 'o', longForm = "oneWayLatency", description = "whether to calculate one-way latency values")
    private boolean _oneWay;

    @Option(shortForm = 'i', longForm = "printIntervalStats", description = "whether to output stats at periodic intervals instead of only at the end")
    private boolean _printIntervalStats;

    @Option(shortForm = 'f', longForm = "dontWriteLatenciesToFile", description = "whether to suppress writing latency values to a file")
    private boolean _dontWriteLatenciesToFile;

    private void doPingPong(final EmxNwLnk link, final IOBuffer message) throws Exception {
        link.write(message, 0, _messageSize);
        int bytesRead = 0;
        do {
            bytesRead += link.read();
        }
        while (bytesRead < _messageSize);
        return;
    }

    @Override
    public void execute() throws Exception {
        // affinitize to CPU
        if (_cpuAffinityMask != null) {
            System.out.println("[BlockingPingPongSender] Affinitizing thread to CPU " + _cpuAffinityMask);
            UtlThread.setCPUAffinityMask(UtlThread.parseAffinityMask(_cpuAffinityMask));
        }

        // dump system props
        SystemProperties.dump();

        // dump test parameters
        DecimalFormat dfmt = new DecimalFormat("#,###");
        System.out.println("[BlockingStreamingSender] Message size:" + _messageSize);
        System.out.println("[BlockingStreamingSender] Test count:" + dfmt.format(_testCount));
        System.out.println("[BlockingStreamingSender] Test rate:" + dfmt.format(_testRate));
        System.out.println("[BlockingStreamingSender] CPU affinity mask:" + _cpuAffinityMask);
        System.out.println("[BlockingStreamingSender] One way latency:" + _oneWay);
        System.out.println("[BlockingStreamingSender] Print interval stats:" + _printIntervalStats);
        System.out.println("[BlockingStreamingSender] Write latencies to file:" + !_dontWriteLatenciesToFile);

        // establish connection
        System.out.println("[BlockingPingPongSender] Establishing link...");
        final EmxNwLnkConnector connector = EmxNwLnkConnector.create(_descriptor);
        final EmxNwLnk link = connector.connect();

        // configure the established link
        System.out.println("[BlockingPingPongSender] Configuring link (message size=" + _messageSize + ")...");
        final IOBuffer readBuffer = IOBuffer.create(_messageSize);
        link.setReadBuffer(readBuffer, 0);
        link.configureBlockingRead(true);
        link.configureBlockingWrite(true);

        // create the message
        final IOBuffer message = IOBuffer.create(_messageSize);

        // calculate nanoTime overhead
        System.out.println("[BlockingPingPongSender] Calculating UtlTime.now() overhead...");
        long nanoTimeOverhead = 0l;
        long start = UtlTime.now();
        for (int i = 0; i < 100000000l; i++) {
            UtlTime.now();
        }
        nanoTimeOverhead = (UtlTime.now() - start) / 100000000l;
        System.out.println("[BlockingPingPongSender] ..." + nanoTimeOverhead + "ns");

        // create latency writer
        final StatsLatencyWriter lw = new StatsLatencyWriter("nw-lat", _dontWriteLatenciesToFile ? null : "latencies.send.bin", _printIntervalStats);

        // run test
        System.out.println("[BlockingPingPongSender] Running test (" + _testCount + " messages)...");
        int i = 0;
        long ts1, ts2;
        final long nanosPerMsg = _testRate > 0 ? (1000000000l / _testRate) : 0;
        long next = UtlTime.now() + nanosPerMsg;
        lw.start(_testRate, _testCount);
        while (i < _testCount) {
            ts1 = UtlTime.now();
            if (ts1 >= next) {
                doPingPong(link, message);
                ts2 = UtlTime.now();
                int latency = (int)(ts2 - ts1 - nanoTimeOverhead);
                if (_oneWay) latency /= 2;
                lw.write(latency);
                i++;
                next += nanosPerMsg;
            }
        }
        lw.stop();

        // close link
        link.close();

        // done
        if (!_dontWriteLatenciesToFile) {
            System.out.println("[BlockingPingPongSender] Test complete (run rumi-reporter on latencies.send.bin to calculate latency stats).");
        }
        else {
            System.out.println("[BlockingPingPongSender] Test complete.");
        }
    }

    public static void main(String args[]) throws Exception {
        try {
            System.setProperty(UtlConstants.THREAD_CPUENABLEAFFINITYMASKS_PROPNAME, "true");
            BlockingPingPongSender sender = new BlockingPingPongSender();
            sender.run(args);
        }
        catch (Exception e) {
            System.out.println("[BlockingPingPongSender] Received exception during benchmark run - " + e);
        }
    }
}
