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
package com.neeve.perf.sma;

import com.neeve.adm.AdmEncodingType;
import com.neeve.ci.XRuntime;
import com.neeve.event.Event;
import com.neeve.event.IEventHandler;
import com.neeve.perf.messages.MessageCreator;
import com.neeve.sma.MessageView;
import com.neeve.sma.SmaException;
import com.neeve.tools.interactive.commands.AnnotatedCommand;
import com.neeve.util.UtlGovernor;
import com.neeve.util.UtlThread;
import com.neeve.util.UtlTime;

/**
 * Sender to benchmark SMA performance
 */
@AnnotatedCommand.Command(keywords = "Sender", description = "A sender to benchmark SMA Performance")
final public class Sender extends Common implements IEventHandler {
    /*
     * Configuration options
     */
    @Option(shortForm = 'r', longForm = "rate", required = true, defaultValue = "-1", description = "The send rate. If less than 1 then unlimited")
    private int rate;
    @Option(shortForm = 'm', longForm = "message", required = false, defaultValue = "32", description = "the message, identified by field count, to use.")
    private int message;
    @Option(shortForm = 'e', longForm = "encoding", required = false, defaultValue = "Xbuf", description = "the message, identified by field count, to use.")
    private AdmEncodingType encoding;
    @Option(shortForm = 'p', longForm = "pctpop", required = false, defaultValue = "70", description = "the pecentage of the message to populate.")
    private int pctpop;
    @Option(shortForm = 'a', longForm = "affmask", required = false, description = "The affinity mask to set")
    private String senderAffinity;

    /*
     * Private scope members
     */
    private boolean done = false;

    public Sender() {}

    /*
     * Event handler
     */
    final public void onEvent(final Event event) {}

    public void interrupt(Thread commandThread) {
        done = true;
    }

    @Override
    final protected void doRun() throws Exception {
        done = false;
        System.out.println("Streaming Sender");
        System.out.println("  Bus.............." + busDescriptorString);
        System.out.println("  Send Count......." + (count >= 1 ? count : "Unlimited"));
        System.out.println("  Send Rate........" + (rate >= 1 ? "" + rate : "Unlimited"));
        System.out.println("  Encoding........." + encoding);
        System.out.println("  Key.............." + channelKey);
        System.out.println("  Qos.............." + qos);
        System.out.println("  nv.optimizefor..." + (XRuntime.optimizeForThroughput() ? "Throughput" : (XRuntime.optimizeForLatency() ? "Latency" : "None")));
        connect(false);

        if (senderAffinity == null) {
            UtlThread.setDefaultCPUAffinityMask();
        }
        else {
            UtlThread.setCPUAffinityMask(senderAffinity);
        }

        System.out.println("Sending...");
        int i = 0;
        final long start = System.nanoTime();
        final long statInterval = 1000;
        long istart = System.currentTimeMillis();
        int di = 0;
        UtlGovernor throttler = new UtlGovernor(rate);
        count = count < 1 ? Integer.MAX_VALUE : count;
        MessageView msg = null;
        while (i < count && !done) {
            throttler.blockToNext();
            final long current = System.currentTimeMillis();
            msg = msg == null ? (message > 128 ? MessageCreator.createBlobMessage(message) : MessageCreator.createMessage(message, pctpop, encoding, false)) : msg;
            msg.setOriginTs(UtlTime.now());
            channel.sendMessage(msg, null, 0);
            // msg.dispose();
            di++;
            i++;
            if (current - istart > 1000) { // every 1 second
                int deltaRate = (int)((di * statInterval) / (current - istart));
                int overallRate = (int)((i * statInterval) / (current - start));
                System.out.println("Sent=" + i + " DRate=" + deltaRate + " Rate=" + overallRate);
                istart = current;
                di = 0;
            }
        }
        try {
            binding.flush(null);
            binding.close();
        }
        catch (SmaException e) {
            throw new RuntimeException(e);
        }
        final long current = System.nanoTime();
        final int overallRate = (int)((i * statInterval) / (current - start));
        System.out.println("Done (Sent=" + i + ", Rate=" + overallRate + ")");
        try {
            binding.close();
        }
        catch (SmaException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) throws Exception {
        new Sender().run(args);
    }
}
