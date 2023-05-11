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
import com.neeve.emx.EmxNwLnkReader;
import com.neeve.emx.EmxNwLnkBlockingReader;
import com.neeve.io.IOBuffer;
import com.neeve.perf.common.SystemProperties;
import com.neeve.stats.StatsLatencyWriter;
import com.neeve.tools.interactive.commands.AnnotatedCommand;
import com.neeve.util.UtlConstants;
import com.neeve.util.UtlGovernor;
import com.neeve.util.UtlThread;

@AnnotatedCommand.Command(keywords = "NonBlockingPingPongSender", description = "A non blocking (streaming) sender to test ping pong performance using EMX links")
public class NonBlockingPingPongSender extends AnnotatedCommand {
    final private class ReadCallback implements EmxNwLnkReader.Callback {
        private StatsLatencyWriter lw;
        int numReceived;
        int deltaNumReceived;

        ReadCallback() {
        }

        final ReadCallback reset() {
            numReceived = deltaNumReceived = 0;
            return this;
        }

        final void setLatencyWriter(final StatsLatencyWriter lw) {
            this.lw = lw;
        }

        @Override
        final public int handleReadData(final EmxNwLnk link, final IOBuffer iobuf, final int length) {
            final long ts = System.nanoTime();
            final int count = length / _messageSize; 
            try {
                if (count > 0) {
                    int messageBoundary = 0;
                    for (int i = 0; i < count; i++) {
                        if (lw != null) {
                            lw.write((int)((ts - iobuf.getLong(messageBoundary)) / (_oneWay ? 2 : 1)));
                        }
                        messageBoundary += _messageSize;
                    }
                }
                numReceived += count;
                deltaNumReceived += count;
            }
            catch (Throwable e) {
                e.printStackTrace();
            }
            return _messageSize * count; 
        }

        @Override
        final public void handleLinkClosure(final EmxNwLnk lnk) {
            System.out.println("Link closed by peer");
        }

        @Override
        final public void handleLinkFailure(final EmxNwLnk lnk, final Throwable cause) {
            cause.printStackTrace();
        }
    }

    final private class ReaderThread extends Thread {
        ReaderThread() throws Exception {
            super(reader);
        }

        @Override
        final public void run() {
            // affinitize to CPU
            if (_readerCpuAffinityMask != null) {
                System.out.println("[NonBlockingPingPongSender] Affinitizing reader thread to CPU " + _readerCpuAffinityMask);
                UtlThread.setCPUAffinityMask(UtlThread.parseAffinityMask(_readerCpuAffinityMask));
            }

            // run
            super.run();
        }
    }

    @Option(shortForm = 'd', longForm = "descriptor", required = true, description = "The connection descriptor to use e.g. tcp://192.168.1.7:12000&localifaddr=192.168.1.8&localport=12000&tcpnodelay=true")
    private String _descriptor;

    @Option(shortForm = 'm', longForm = "messageSize", defaultValue = "256", required = true, description = "The size of the message to ping pong")
    private int _messageSize;

    @Option(shortForm = 'c', longForm = "testCount", defaultValue = "10000000", description = "The number of messages to send")
    private int _testCount;

    @Option(shortForm = 'r', longForm = "testRate", defaultValue = "1000", description = "The rate at which to send messages")
    private int _testRate;

    @Option(shortForm = 'w', longForm = "warmupTime", defaultValue = "2", description = "The warm up time, in seconds")
    private int _warmupTime;

    @Option(shortForm = 'a', longForm = "writerCpuAffinityMask", description = "which CPU(s) to affinitize the writer thread to")
    private String _writerCpuAffinityMask;

    @Option(shortForm = 'b', longForm = "readerCpuAffinityMask", description = "which CPU(s) to affinitize the reader thread to")
    private String _readerCpuAffinityMask;

    @Option(shortForm = 's', longForm = "stats", defaultValue = "false", description = "Whether to output incremental throughput stats")
    private boolean _stats;

    @Option(shortForm = 'o', longForm = "oneWayLatency", description = "whether to calculate one-way latency values")
    private boolean _oneWay;

    @Option(shortForm = 'i', longForm = "printIntervalStats", description = "whether to output stats at periodic intervals instead of only at the end")
    private boolean _printIntervalStats;

    @Option(shortForm = 'f', longForm = "dontWriteLatenciesToFile", description = "whether to suppress writing latency values to a file")
    private boolean _dontWriteLatenciesToFile;

    private EmxNwLnkBlockingReader reader;

    private void stats(final int numSent,
                       final int deltaNumSent,
                       final int numReceived,
                       final int deltaNumReceived,
                       final long now,
                       final long start,
                       final long deltaStart) {
        final long deltaSendRate = deltaStart > 0 ? ((deltaNumSent * 1000l) / (now - deltaStart)) : 0;
        final long overallSendRate = (numSent * 1000l) / (now - start);
        final long deltaReceiveRate = deltaStart > 0 ? ((deltaNumReceived * 1000l) / (now - deltaStart)) : 0;
        final long overallReceiveRate = (numReceived * 1000l) / (now - start);
        final int pending = numSent - numReceived;
        System.out.println("[NonBlockingPingPongSender] SEND [" + numSent + ","  + deltaSendRate + "," + overallSendRate + "]" + " RECV [" + numReceived + ","  + deltaReceiveRate + "," + overallReceiveRate + "]" + " PENDING [" + pending + "]");
    }

    private void waitForRoundTripsToComplete(final int numSent, final ReadCallback cb) {
        while (numSent > cb.numReceived) {
            System.out.println("[NonBlockingPingPongSender] Waiting for round trips to complete (sent=" + numSent + ", numRcvd=" + cb.numReceived + ")...");
            try {
                Thread.sleep(100);
            }
            catch (InterruptedException e) {
            }
        }
    }

    @Override
    public void execute() throws Exception {
        // affinitize to CPU
        if (_writerCpuAffinityMask != null) {
            System.out.println("[NonBlockingPingPongSender] Affinitizing writer thread to CPU " + _writerCpuAffinityMask);
            UtlThread.setCPUAffinityMask(UtlThread.parseAffinityMask(_writerCpuAffinityMask));
        }

        // dump system props
        SystemProperties.dump();

        // dump test parameters
        DecimalFormat dfmt = new DecimalFormat("#,###");
        System.out.println("[NonBlockingPingPongSender] Descriptor:" + _descriptor);
        System.out.println("[NonBlockingPingPongSender] Message size:" + _messageSize);
        System.out.println("[NonBlockingPingPongSender] Test count:" + dfmt.format(_testCount));
        System.out.println("[NonBlockingPingPongSender] Warmup time:" + _warmupTime + "s");
        System.out.println("[NonBlockingPingPongSender] Test rate:" + dfmt.format(_testRate));
        System.out.println("[NonBlockingPingPongSender] Writer CPU affinity mask:" + _writerCpuAffinityMask);
        System.out.println("[NonBlockingPingPongSender] Reader CPU affinity mask:" + _readerCpuAffinityMask);
        System.out.println("[NonBlockingPingPongSender] One Way Latency:" + _oneWay);
        System.out.println("[NonBlockingPingPongSender] Print interval stats:" + _printIntervalStats);
        System.out.println("[NonBlockingPingPongSender] Write latencies to file:" + !_dontWriteLatenciesToFile);

        // establish connection
        System.out.println("[NonBlockingPingPongSender] Establishing link...");
        final EmxNwLnkConnector connector = EmxNwLnkConnector.create(_descriptor);
        final EmxNwLnk link = connector.connect();

        // configure the established link
        System.out.println("[NonBlockingPingPongSender] Configuring link (message size=" + _messageSize + ")...");
        link.configureBlockingWrite(true);

        // start the concurrent reader
        System.out.println("[NonBlockingPingPongSender] Starting the concurrent reader...");
        final ReadCallback cb = new ReadCallback();
        this.reader = EmxNwLnkBlockingReader.create(link, cb);
        new ReaderThread().start();

        // create the message
        final IOBuffer message = IOBuffer.create(_messageSize);

        // create the latency recorder to hold round trip latencies
        final StatsLatencyWriter lw = new StatsLatencyWriter("nw-lat", _dontWriteLatenciesToFile ? null : "latencies.send.bin", _printIntervalStats);

        // warm up
        System.out.println("[NonBlockingPingPongSender] Warming up (" + _warmupTime + " seconds)...");
        UtlGovernor governor = new UtlGovernor(_testRate);
        final long warmupStart = System.currentTimeMillis();
        int numSent = 0;
        while ((System.currentTimeMillis() - warmupStart) < (_warmupTime * 1000l)) {
            message.putLong(0, System.nanoTime());
            link.write(message, 0, _messageSize); 
            numSent++; 
            governor.blockToNext();
        }
        waitForRoundTripsToComplete(numSent, cb);

        // run test
        System.out.println("[NonBlockingPingPongSender] Running test (rate=" + dfmt.format(_testRate) + ", count=" + dfmt.format(_testCount) + ")...");
        numSent = 0;
        cb.reset().setLatencyWriter(lw);
        governor = new UtlGovernor(_testRate);
        int deltaNumSent = 0;
        final long start = System.currentTimeMillis();
        long deltaStart = start;
        lw.start(_testRate, _testCount);
        for (int i = 0 ; i < _testCount ; i++) {
            message.putLong(0, System.nanoTime());
            link.write(message, 0, _messageSize); 
            numSent++;
            if (_stats) {
                deltaNumSent++;
                final long now = System.currentTimeMillis();
                if (now - deltaStart >= 1000l) {
                    stats(numSent, deltaNumSent, cb.numReceived, cb.deltaNumReceived, now, start, deltaStart);
                    deltaStart = now;
                    deltaNumSent = 0;
                    cb.deltaNumReceived = 0;
                }
            }
            governor.blockToNext();
        }
        final long stop = System.currentTimeMillis();
        waitForRoundTripsToComplete(numSent, cb);
        lw.stop();
        System.out.println("[NonBlockingPingPongSender] Test complete.");
        if (_stats) stats(numSent, deltaNumSent, cb.numReceived, cb.deltaNumReceived, stop, start, 0);

        // close link
        reader.stop();
        link.close();

        // done
        if (!_dontWriteLatenciesToFile) {
            System.out.println("[NonBlockingPingPongSender] Test complete (run rumi-reporter on latencies.send.bin to calculate latency stats).");
        }
        else {
            System.out.println("[NonBlockingPingPongSender] Test complete.");
        }
    }

    public static void main(String args[]) throws Exception {
        try {
            System.setProperty(UtlConstants.THREAD_CPUENABLEAFFINITYMASKS_PROPNAME, "true");
            NonBlockingPingPongSender sender = new NonBlockingPingPongSender();
            sender.run(args);
        }
        catch (Exception e) {
            System.out.println("[NonBlockingPingPongSender] Received exception during benchmark run - " + e);
        }
    }
}
