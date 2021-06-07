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

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadFactory;

import com.lmax.disruptor.EventFactory;
import com.lmax.disruptor.EventHandler;
import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;

import com.neeve.config.Config;
import com.neeve.event.Event;
import com.neeve.event.IEventHandler;
import com.neeve.perf.sma.messages.Message;
import com.neeve.sma.MessageChannel;
import com.neeve.sma.MessageView;
import com.neeve.sma.SmaException;
import com.neeve.tools.interactive.commands.AnnotatedCommand;
import com.neeve.util.UtlDisruptor;
import com.neeve.util.UtlGovernor;
import com.neeve.util.UtlProps;
import com.neeve.util.UtlThread;
import com.neeve.util.UtlTime;

/**
 * Sender to benchmark SMA performance
 */
@AnnotatedCommand.Command(keywords = "Sender", description = "A sender to benchmark SMA Performance")
final public class Sender extends Common implements IEventHandler {
    final private class DetachedSender {
        final private class CarrierEvent {
            MessageChannel channel;
            MessageView message;

            CarrierEvent() {
            }

            final void reset() {
                channel = null;
                message = null;
            }
        };

        final private class CarrierEventFactory implements EventFactory<CarrierEvent> {
            @Override
            final public CarrierEvent newInstance() {
                return new CarrierEvent();
            }
        }

        final private class CarrierEventProcessor implements EventHandler<CarrierEvent> {
            final public void onEvent(final CarrierEvent event,
                                      final long sequence,
                                      final boolean endOfBatch) throws Exception {
                try {
                    event.channel.sendMessage(event.message, 50);
                }
                catch (Throwable e) {
                    e.printStackTrace();
                }
                finally {
                    event.reset();
                }
            }
        };

        final private class SenderThread extends Thread {
            final private long affinity;
            final private Runnable r;

            SenderThread(final String name, final Runnable r, final long affinity) {
                this.affinity = affinity;
                this.r = r;
                setDaemon(true);
                setName(name);
            }

            @Override
            final public void run() {
                UtlThread.setCPUAffinityMask(affinity);
                r.run();
            }
        }

        final private class SenderThreadFactory implements ThreadFactory {
            @Override
            final public Thread newThread(final Runnable r) {
                return senderThread = new SenderThread("sender-" + id, r, UtlThread.parseAffinityMask(Config.getValue("affinity." + id, "0")));
            }
        }

        final private int id;
        final private Disruptor<CarrierEvent> disruptor;
        final private RingBuffer<CarrierEvent> ringBuffer;
        final private MessageChannel channel;
        final private Message message;
        private SenderThread senderThread;

        DetachedSender(final int id, final MessageChannel channel, final byte[][] messageDataArrays) {
            // store id
            this.id = id;

            // create the disruptor
            this.disruptor = UtlDisruptor.createSingleConsumerDisruptor(new CarrierEventFactory(), 
                                                                        64, 
                                                                        new SenderThreadFactory(), 
                                                                        ProducerType.SINGLE, 
                                                                        UtlDisruptor.getWaitStrategy("Blocking", true),
                                                                        new CarrierEventProcessor());
            this.ringBuffer = this.disruptor.getRingBuffer();

            // store the channel
            this.channel = channel;

            // create the message
            this.message = createMessage(messageDataArrays);

            // start the disruptor
            this.disruptor.start();
        }

        final void sendMessage() {
            message.setTs(UtlTime.now());
            final long sequence = ringBuffer.next();
            final CarrierEvent carrierEvent = ringBuffer.get(sequence);
            carrierEvent.channel = channel;
            carrierEvent.message = message;
            ringBuffer.publish(sequence);
        }
    }

    /*
     * Configuration options
     */
    @Option(shortForm = 'r', longForm = "rate", required = true, defaultValue = "-1", description = "The send rate. If less than 1 then unlimited")
    private int rate;
    @Option(shortForm = 't', longForm = "senders", required = false, defaultValue = "1", description = "The number of sender threads to use")
    private int numSenders;
    @Option(shortForm = 'i', longForm = "size", required = false, defaultValue = "256", description = "the message data size.")
    private int size;

    /*
     * Private scope members
     */
    final private List<DetachedSender> detachedSenders = new ArrayList<DetachedSender>();
    final private Random random = new Random(System.currentTimeMillis());
    private boolean done = false;

    public Sender() {}

    final private byte[][] prepareMessageDataArrays(final int size) {
        byte[][] ret = new byte[size][];
        for (int i = 0; i < size ; i++) {
            ret[i] = new byte[i];
        }
        return ret;
    }

    final private Message createMessage(final byte[][] messageDataArrays) {
        final Message message = Message.create();
        final byte[] messageData = messageDataArrays[random.nextInt(messageDataArrays.length)];
        if (messageData.length > 0) {
            final Message.Serializer serializer = message.serializer(messageData.length * 2);
            serializer.data(messageData).done();
        }
        return message;
    }

    final public void onEvent(final Event event) {}

    final public void interrupt(Thread commandThread) {
        done = true;
    }

    @Override
    final protected void doRun() throws Exception {
        // initialize
        final boolean detachedSend = numSenders > 1;
        done = false;

        // dump config
        System.out.println("Streaming Sender");
        System.out.println("  Bus....................." + busDescriptorString);
        System.out.println("  Send Count.............." + (count >= 1 ? count : "Unlimited"));
        System.out.println("  Send Rate..............." + (rate >= 1 ? "" + rate : "Unlimited"));
        System.out.println("  Send Size..............." + size);
        System.out.println("  Num Senders............." + numSenders);
        System.out.println("  Key....................." + channelKey);
        System.out.println("  Qos....................." + qos);
        System.out.println("  nv.optimizefor.........." + (Config.optimizeForThroughput() ? "Throughput" : (Config.optimizeForLatency() ? "Latency" : "None")));
        System.out.println("  nv.optimizeMemoryUsage.." + Config.optimizeMemoryUsage());

        // connect
        connect(false);

        // set affinity
        UtlThread.setCPUAffinityMask(UtlThread.parseAffinityMask(Config.getValue("affinity.0", "0")));

        // create the set of data arrays to be used in constructing messages
        final byte[][] messageDataArrays = prepareMessageDataArrays(size);
        
        // create detached senders
        if (detachedSend) {
            for (int i = 0 ; i < numSenders ; i++) {
                detachedSenders.add(new DetachedSender(i+1, channel, messageDataArrays));
            }
        }

        // send
        System.out.println("Sending...");
        int i = 0;
        final long start = System.currentTimeMillis();
        final long statInterval = 1000;
        long istart = System.currentTimeMillis();
        int di = 0;
        UtlGovernor throttler = new UtlGovernor(rate);
        count = count < 1 ? Integer.MAX_VALUE : count;
        while (i < count && !done) {
            throttler.blockToNext();
            final long current = System.currentTimeMillis();
            if (detachedSend) {
                detachedSenders.get(random.nextInt(detachedSenders.size())).sendMessage();
            }
            else {
                final Message msg = createMessage(messageDataArrays);
                msg.setTs(UtlTime.now());
                channel.sendMessage(msg, 0);
                msg.dispose();
            }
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
            binding.flush();
            binding.close();
        }
        catch (SmaException e) {
            throw new RuntimeException(e);
        }
        final long current = System.currentTimeMillis();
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
