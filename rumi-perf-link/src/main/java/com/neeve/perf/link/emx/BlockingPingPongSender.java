/**
 * Copyright 2016 Neeve Research, LLC
 *
 * This product includes software developed at Neeve Research, LLC
 * (http://www.neeveresearch.com/) as well as software licenced to
 * Neeve Research, LLC under one or more contributor license agreements.
 * See the NOTICE file distributed with this work for additional information
 * regarding copyright ownership.
 *
 * Neeve Research licenses this file to you under the Apache License,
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
package com.neeve.perf.link.emx;

import com.neeve.emx.EmxNwLnkConnector;
import com.neeve.emx.EmxNwLnk;
import com.neeve.io.IOBuffer;
import com.neeve.perf.common.SystemProperties;
import com.neeve.tools.interactive.commands.AnnotatedCommand;

@AnnotatedCommand.Command(keywords = "BlockingPingPongSender", description = "A blocking sender to test ping pong performance using EMX links")
public class BlockingPingPongSender extends AnnotatedCommand {
    @Option(shortForm = 'd', longForm = "descriptor", required = true, description = "The connection descriptor to use e.g. tcp://192.168.1.7:12000&localifaddr=192.168.1.8&localport=12000&tcpnodelay=true")
    private String descriptor;

    @Option(shortForm = 'm', longForm = "messageSize", defaultValue = "256", required = true, description = "The size of the message to ping pong")
    private int messageSize;

    @Option(shortForm = 'c', longForm = "count", defaultValue = "10000000", description = "The number of messages to send")
    private int count;

    @Option(shortForm = 'w', longForm = "warmUptime", defaultValue = "2", description = "The warm up time, in seconds")
    private int warmupTime;

    private int doPingPong(final EmxNwLnk link, final IOBuffer message) throws Exception {
        final long ts = System.nanoTime();
        link.write(message, 0, messageSize);
        int bytesRead = 0;
        do {
            bytesRead += link.read();
        }
        while (bytesRead < messageSize);
        return (int)((System.nanoTime() - ts) / 2);
    }

    public void execute() throws Exception {
        // dump system props
        SystemProperties.dump();

        // establish connection
        System.out.println("[BlockingPingPongSender] Establishing link...");
        final EmxNwLnkConnector connector = EmxNwLnkConnector.create(descriptor);
        final EmxNwLnk link = connector.connect();

        // configure the established link
        System.out.println("[BlockingPingPongSender] Configuring link (message size=" + messageSize + ")...");
        final IOBuffer readBuffer = IOBuffer.create(messageSize);
        link.setReadBuffer(readBuffer, 0);
        link.configureBlockingRead(true);
        link.configureBlockingWrite(true);

        // create the message
        final IOBuffer message = IOBuffer.create(messageSize);

        // warm up
        System.out.println("[BlockingPingPongSender] Warming up (" + warmupTime + " seconds)...");
        final long warmupStart = System.currentTimeMillis();
        while ((System.currentTimeMillis() - warmupStart) < (warmupTime * 1000l)) {
            doPingPong(link, message);
        }

        // run test
        System.out.println("[BlockingPingPongSender] Running test (count=" + count + ")...");
        final LatencyRecorder latencyRecorder = new LatencyRecorder(count);
        int numSent = 0;
        while (numSent < count) {
            latencyRecorder.record(doPingPong(link, message));
            numSent++; 
        }
        System.out.println("[BlockingPingPongSender] Test complete.");

        // close link
        link.close();

        // write stats
        System.out.println("[BlockingPingPongSender] Writing stats...");
        latencyRecorder.write("bpp");
        System.out.println("[BlockingPingPongSender] Done (Use rumi-reporter to analyse results)");
    }

    public static void main(String args[]) throws Exception {
        try {
            BlockingPingPongSender sender = new BlockingPingPongSender();
            sender.run(args);
        }
        catch (Exception e) {
            System.out.println("[BlockingPingPongSender] Received exception during benchmark run - " + e);
        }
    }
}
