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

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.neeve.ci.XRuntime;
import com.neeve.config.ConfigRepositoryFactory;
import com.neeve.daemon.controller.DmnControllerEvents;
import com.neeve.daemon.controller.IDmnControllerEventHandler;
import com.neeve.event.*;
import com.neeve.server.config.SrvConfigDescriptor;
import com.neeve.server.controller.SrvController;
import com.neeve.sma.*;
import com.neeve.tools.interactive.commands.AnnotatedCommand;

abstract class Common extends AnnotatedCommand implements IEventHandler {
    final private static class ServerRunner extends Thread implements IDmnControllerEventHandler {
        final SrvController controller;
        private boolean startComplete;
        private Throwable startResult;

        ServerRunner(final SrvConfigDescriptor descriptor) {
            controller = SrvController.getInstance(descriptor);
            controller.setEventHandler(this);
        }

        final void waitForServerToStart() throws Exception {
            synchronized (this) {
                while (!startComplete) {
                    this.wait(30000);
                }
                assertTrue(startComplete);
                assertNull(startResult);
            }
        }

        final void shutdown() {
            controller.stop();
        }

        @Override
        public void run() {
            controller.start();
        }

        @Override
        public void onEvent(final int type, final Object data) {
            if (type == DmnControllerEvents.EVENT_START_END) {
                synchronized (this) {
                    startComplete = true;
                    startResult = (Throwable)data;
                    this.notifyAll();
                }
            }
        }
    }

    /*
     * Configuration options
     */

    @Option(shortForm = 'c', longForm = "count", defaultValue = "-1", description = "number of messages to send if less than 1 then unlimited")
    protected int count;

    @Option(shortForm = 'u', longForm = "username", description = "The bus binding username")
    String username;

    @Option(shortForm = 'b', longForm = "busDescriptor", required = true, description = "the messaging bus connection descriptor")
    String busDescriptorString;

    @Option(shortForm = 'k', longForm = "channelKey", description = "the channel key")
    String channelKey;

    @Option(shortForm = 'f', longForm = "channelFilter", description = "the channel filter")
    String channelFilter;

    @Option(shortForm = 'q', longForm = "qos", defaultValue = "BestEffort", description = "the delivery QOS")
    MessageChannel.Qos qos;

    @Option(shortForm = 'o', longForm = "optimizations", description = "Xbuf optimizations to set a '|' separated list of (None,SparseContent,SparseInterest)")
    String optimizations;

    @Option(shortForm = 's', longForm = "stats", defaultValue = "false", description = "whether or not to print server stats")
    boolean stats;

    /*
     * Protected members:
     */

    protected MessageBusBinding binding;
    protected MessageChannel channel;
    private ServerRunner server;

    static {
        System.setProperty("msg.latency.stats", "true");
        System.setProperty("nv.link.network.stampiots", "true");
        System.setProperty("nv.discovery.descriptor", "local://discovery&initWaitTime=0&maxEntityAge=5000");

        try {
            final MessageBusDescriptor busDescriptor = MessageBusDescriptor.create("nvx-perf-sma");
            final MessageChannelDescriptor channelDescriptor = MessageChannelDescriptor.create("default", busDescriptor);
            busDescriptor.addChannel(channelDescriptor);
            busDescriptor.save(ConfigRepositoryFactory.getInstance().getDefaultRepository(), null);
            MessageViewFactoryRegistry.getInstance().registerMessageViewFactory(new com.neeve.perf.messages.quark.MessageFactory());
            MessageViewFactoryRegistry.getInstance().registerMessageViewFactory(new com.neeve.perf.messages.xbuf.MessageFactory());
            MessageViewFactoryRegistry.getInstance().registerMessageViewFactory(new com.neeve.perf.messages.proto.MessageFactory());
            MessageViewFactoryRegistry.getInstance().registerMessageViewFactory(new com.neeve.perf.messages.json.MessageFactory());
        }
        catch (SmaException e) {
            throw new RuntimeException(e);
        }
    }

    public final void execute() throws Exception {
        try {
            if (optimizations != null) {
                XRuntime.getProps().setProperty("nv.xbuf.default.optimizationhints", optimizations);
            }
            if (stats) {
                // prepare descriptor
                SrvConfigDescriptor descriptor = SrvConfigDescriptor.create(username);
                descriptor.setDiscoveryDescriptor(null);
                descriptor.setAutoStopOnLastAppStop(false);
                descriptor.getHeartbeats().setCollectIndividualThreadStats(true);
                descriptor.getHeartbeats().setCollectPoolStats(true);
                descriptor.getHeartbeats().setInterval(10);
                descriptor.getHeartbeats().setEnabled(true);
                descriptor.getHeartbeatTracing().setEnabled(true);
                descriptor.getHeartbeatTracing().setTraceSysStats(true);
                descriptor.getHeartbeatTracing().setTracePoolStats(true);
                descriptor.getHeartbeatTracing().setTraceThreadStats(true);
                descriptor.getHeartbeatTracing().setTraceAppStats(false);
                descriptor.getHeartbeatTracing().setTraceAdminClientStats(false);
                descriptor.getHeartbeatTracing().setTraceUserStats(false);
                descriptor.save();
                server = new ServerRunner(descriptor);
                server.start();
                server.waitForServerToStart();
            }
            doRun();
        }
        finally {
            if (stats) {
                server.shutdown();
                server = null;
            }
        }
    }

    protected abstract void doRun() throws Exception;

    /**
     * Connects to the bus.
     * @param join True if the channel should be joined. 
     * @throws Exception If there is an error connecting to the bus. 
     */
    protected void connect(final boolean join) throws Exception {
        final MessageBusDescriptor busDescriptor = MessageBusDescriptor.load(ConfigRepositoryFactory.getInstance().getDefaultRepository(), "nvx-perf-sma", null);
        final MessageChannelDescriptor channelDescriptor = busDescriptor.getChannel("default");
        busDescriptor.setProviderConfig(busDescriptorString);
        channelDescriptor.setChannelId((short)1);
        channelDescriptor.setChannelQos(qos);
        channelDescriptor.setChannelKey(channelKey);
        channelDescriptor.setChannelFilter(channelFilter);
        binding = MessageBusBindingFactory.getInstance().createBinding(username, busDescriptor, this);
        channel = binding.getMessageChannel("default");
        if (join) {
            channel.join(0);
        }
        binding.start();
    }
}
