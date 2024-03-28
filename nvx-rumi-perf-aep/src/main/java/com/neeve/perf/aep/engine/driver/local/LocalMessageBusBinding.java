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
package com.neeve.perf.aep.engine.driver.local;

import java.text.DecimalFormat;

import com.neeve.event.IEventHandler;
import com.neeve.io.IONativePacket;
import com.neeve.io.IOBuffer;
import com.neeve.perf.aep.engine.LatencyRecorder;
import com.neeve.perf.aep.engine.messages.FinalMessage;
import com.neeve.perf.aep.engine.messages.Latencies;
import com.neeve.perf.aep.engine.messages.LatencyType;
import com.neeve.perf.aep.engine.messages.MessageFactory;
import com.neeve.perf.aep.engine.messages.Throughput;
import com.neeve.perf.serialization.Driver;
import com.neeve.perf.serialization.Provider;
import com.neeve.rog.IRogMessage;
import com.neeve.sma.MessageBusDescriptor;
import com.neeve.sma.MessageChannel;
import com.neeve.sma.MessageChannelDescriptor;
import com.neeve.sma.MessageLatencyManager;
import com.neeve.sma.MessageView;
import com.neeve.sma.SmaException;
import com.neeve.sma.impl.MessageBusBindingBase;
import com.neeve.stats.StatsLatencyWriter;
import com.neeve.util.UtlThread;
import com.neeve.util.UtlTime;

final public class LocalMessageBusBinding extends MessageBusBindingBase implements Runnable {
    final private class MessageAcknowledger extends Acknowledger<MessageAcknowledger> {
        MessageAcknowledger() {}

        @Override
        final protected void doAck() {
        }

        @Override
        final protected void doReset() {
        }
    }

    final private int _sender = hashCode();
    final private DecimalFormat _dfmt;
    final private MessageAcknowledger _acknowledger;
    final private StatsLatencyWriter.Stats _stats;
    private Provider<?> _provider;
    private long _serializedMessage;
    private int _serializedMessageLength;
    private String _encoding;
    private int _count;
    private int _warmupTime;
    private int _rate;
    private boolean _emptyMessage;
    private String _injectorCPUAffinityMask;
    private boolean _promptToStart;
    private long _start;
    private boolean _warmupCompleted;
    private int _warmupCount;
    private int _postWarmupCount;
    private long _postWarmupStart;
    private int _postWarmupRate;
    private int _numReceived;
    private volatile boolean _warmupDone;
    private volatile boolean _done;

    LocalMessageBusBinding(final String userName,
                           final MessageBusDescriptor descriptor,
                           final IEventHandler eventHandler) throws Exception {
        super(null, userName, descriptor, eventHandler);
        _dfmt = new DecimalFormat("#,###");
        _acknowledger = new MessageAcknowledger();
        _stats = new StatsLatencyWriter.Stats();
    }

    final private IONativePacket prepareSerializedDataMessage(final IONativePacket packet) {
        packet.init(_serializedMessage, 0, _serializedMessageLength);
        return packet;
    }

    final private void receiveData(final IONativePacket packet, final MessageChannel channel, final boolean isChannelGuaranteed) {
        final long now = UtlTime.now();
        LocalMessageBusBinding.this.onMessage(channel,
                                              LocalMessageBusBinding.this.wrap(packet,
                                                                               _provider.vfid(),
                                                                               _provider.otype(),
                                                                               _provider.encoding(),
                                                                               _sender,
                                                                               0,
                                                                               0l,
                                                                               0l,
                                                                               null,
                                                                               null,
                                                                               null,
                                                                               0l,
                                                                               0l,
                                                                               now,
                                                                               now),
                                              isChannelGuaranteed ? _acknowledger : null);
    }

    final private IONativePacket prepareSerializedFinalMessage(final IONativePacket packet) {
        final FinalMessage message = FinalMessage.create();
        final Throughput throughput = Throughput.create();
        throughput.setPostWarmup(_postWarmupRate);
        message.setThroughput(throughput);
        final Latencies latencies = Latencies.create();
        final LatencyType w2w = LatencyType.create();
        w2w.setMean(_stats.avgo);
        w2w.setPct50(_stats.pct50);
        w2w.setPct99(_stats.pct99);
        latencies.setW2w(w2w);
        message.setLatencies(latencies);
        _serializedMessageLength = message.serializeTo(_serializedMessage, 0);
        packet.init(_serializedMessage, 0, _serializedMessageLength);
        return packet;
    }

    final private void receiveFinal(final IONativePacket packet, final MessageChannel channel, final boolean isChannelGuaranteed) {
        final long now = UtlTime.now();
        LocalMessageBusBinding.this.onMessage(channel,
                                              LocalMessageBusBinding.this.wrap(packet,
                                                                               MessageFactory.VFID,
                                                                               MessageFactory.ID_FinalMessage,
                                                                               MessageView.ENCODING_TYPE_PROTOBUF,
                                                                               _sender,
                                                                               0,
                                                                               0l,
                                                                               0l,
                                                                               null,
                                                                               null,
                                                                               null,
                                                                               0l,
                                                                               0l,
                                                                               now,
                                                                               now),
                                              isChannelGuaranteed ? _acknowledger : null);
    }

    final void send(final LocalMessageChannel source, final MessageView view) throws SmaException {
        try {
            final long preWireTs = UtlTime.now();

            // this is where the message would be sent out on the outbound transport

            // update stats
            view.setPostWireSendTs(preWireTs);
            view.setPreWireTs(preWireTs);

            // update w2w latency
            LatencyRecorder.recordW2w(view.getPreWireTs() - view.getPostWireTs());

            // update num received
            ++_numReceived;

            // warmup done?
            if (_numReceived == _warmupCount) {
                _warmupDone = true;
            }

            // full run done?
            if (_numReceived == _count) {
                final long stop = UtlTime.now();
                LatencyRecorder.stop(_count - _postWarmupCount, _stats);
                _postWarmupRate = (int)((_postWarmupCount * 1000000000L) / (stop - _postWarmupStart));
                System.out.println("Processed " + _dfmt.format(_postWarmupCount) + " messages @ " + _dfmt.format(_postWarmupRate) + " msgs/sec post warmup.");
                System.out.println("Run complete (run rumi-reporter on latencies.*.bin to calculate latency stats)");
                _done = true;
            }

            // dispatch stability
            if (source.getQos() == MessageChannel.Qos.Guaranteed) {
                source.onStable(view);
            }
        }
        catch (Throwable e) {
            throw new SmaException(e);
        }
    }

    @Override
    final protected void doOpen() throws SmaException {
        _provider = Driver.getProvider(descriptor.getProviderConfig().getProperty("encoding", "protobuf.serial"));
        _count = Integer.parseInt(descriptor.getProviderConfig().getProperty("count", "10000000"));
        _warmupTime = Integer.parseInt(descriptor.getProviderConfig().getProperty("warmup_time", "2"));
        _rate = Integer.parseInt(descriptor.getProviderConfig().getProperty("rate", "100000"));
        _warmupCount = _rate * _warmupTime;
        _emptyMessage = Boolean.parseBoolean(descriptor.getProviderConfig().getProperty("empty_message", "false"));
        _injectorCPUAffinityMask = descriptor.getProviderConfig().getProperty("injector_cpu_affinity_mask", null);
        if (_injectorCPUAffinityMask != null && _injectorCPUAffinityMask.equalsIgnoreCase("null")) {
            _injectorCPUAffinityMask = null;
        }
        _promptToStart = Boolean.parseBoolean(descriptor.getProviderConfig().getProperty("prompt_to_start", "false"));
        _serializedMessage = IOBuffer.allocateMemoryBlock(1024, false);
        _serializedMessageLength = (((IRogMessage)_provider.create(!_emptyMessage)).serializeTo(_serializedMessage, 0));
        LatencyRecorder.noWrite(Boolean.parseBoolean(descriptor.getProviderConfig().getProperty("lw_nowrite", "false")));
        LatencyRecorder.printIntervalStats(Boolean.parseBoolean(descriptor.getProviderConfig().getProperty("lw_print_interval_stats", "false")));
    }

    @Override
    final protected MessageChannel doGetMessageChannel(final MessageChannelDescriptor descriptor) throws SmaException {
        return new LocalMessageChannel(descriptor, this);
    }

    @Override
    final protected void doStart() throws SmaException {
        new Thread(this).start();
    }

    @Override
    final protected void doFlush() throws SmaException {
    }

    @Override
    final protected boolean doCanFail() {
        return true;
    }

    @Override
    final protected boolean doAcksRequireFlush() {
        return false;
    }

    @Override
    final protected void doClose() throws SmaException {
    }

    @Override
    final public void run() {
        try {
            // dump params
            System.out.println("Driver Parameters {");
            System.out.println("...Encoding=" + _provider.name());
            System.out.println("...Count=" + _count);
            System.out.println("...Warmup Time=" + _warmupTime);
            System.out.println("...Rate=" + _rate);
            System.out.println("...EmptyMessage=" + _emptyMessage);
            System.out.println("...Affinity=" + _injectorCPUAffinityMask);

            // affinitize
            if (_injectorCPUAffinityMask != null) {
                UtlThread.setCPUAffinityMask(_injectorCPUAffinityMask);
            }

            // wait if prompt to start
            if (_promptToStart) {
                System.out.println("Please start the backup and press any key to continue...");
                System.in.read();
            }

            // get the client channel - channel to dispatch inbound messages on
            final LocalMessageChannel clientChannel = (LocalMessageChannel)getMessageChannel("client");
            final boolean isClientChannelGuaranteed = clientChannel.getQos() == MessageChannel.Qos.Guaranteed;

            // get the control channel
            final LocalMessageChannel controlChannel = (LocalMessageChannel)getMessageChannel("control");
            final boolean isControlChannelGuaranteed = controlChannel.getQos() == MessageChannel.Qos.Guaranteed;

            // run
            int i = 0;
            final IONativePacket packet = new IONativePacket();
            _start = UtlTime.now();
            final long nanosPerMsg = _rate > 0 ? (1000000000l / _rate) : 0;
            long next = _start + nanosPerMsg;
            LatencyRecorder.start(_rate, _count);
            while (i < _count) {
                final long current = UtlTime.now();
                if (current >= next) {
                    // dispatch
                    receiveData(prepareSerializedDataMessage(packet), clientChannel, isClientChannelGuaranteed);

                    // update counters
                    next += nanosPerMsg;
                    i++;
                    if (_warmupCompleted) {
                        _postWarmupCount++;
                    }
                    else if (i == _warmupCount) {
                        // warmup complete. wait for queues to empty...
                        while (!_warmupDone);
                        _postWarmupStart = UtlTime.now();
                        _warmupCompleted = true;
                    }
                }
            }

            // wait for completion
            while (!_done);

            // dispatch final message
            receiveFinal(prepareSerializedFinalMessage(packet), controlChannel, isControlChannelGuaranteed);
        }
        catch (Throwable e) {
            e.printStackTrace();
        }
    }
}
