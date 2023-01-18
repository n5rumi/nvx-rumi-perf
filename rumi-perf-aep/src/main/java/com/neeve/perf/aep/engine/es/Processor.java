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
package com.neeve.perf.aep.engine.es;

import java.io.File;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;

import jargs.gnu.CmdLineParser;

import com.neeve.aep.AepEngine;
import com.neeve.aep.AepEngineDescriptor;
import com.neeve.aep.AepMessageSender;
import com.neeve.aep.annotations.EventHandler;
import com.neeve.aep.event.AepChannelUpEvent;
import com.neeve.config.Config;
import com.neeve.config.VMConfigurer;
import com.neeve.event.IEventHandler;
import com.neeve.perf.aep.engine.LatencyRecorder;
import com.neeve.perf.aep.messages.Event;
import com.neeve.perf.aep.messages.Message;
import com.neeve.sma.MessageChannel;
import com.neeve.sma.event.MessageEvent;
import com.neeve.sma.event.SmaEventTypes;
import com.neeve.server.embedded.EmbeddedXVM;
import com.neeve.server.config.SrvConfigDescriptor;
import com.neeve.server.app.annotations.AppEventHandlerAccessor;
import com.neeve.server.app.annotations.AppHAPolicy;
import com.neeve.server.app.annotations.AppInjectionPoint;
import com.neeve.util.UtlTailoring;
import com.neeve.util.UtlTime;

@AppHAPolicy(value = AepEngine.HAPolicy.EventSourcing)
final public class Processor implements IEventHandler {
    private MessageChannel _channel;
    private AepEngine _engine;
    private AepMessageSender _messageSender;
    final private boolean _recordLatencies; 

    private Processor(final boolean recordLatencies) {
        _recordLatencies = recordLatencies;
    }

    public Processor() {
        this(false);
    }

    @EventHandler
    final public void onChannelUp(final AepChannelUpEvent event) throws Exception {
        System.out.println("**** CHANNEL UP " + event + " ********");
        _channel = event.getMessageChannel();
    }

    @EventHandler
    final public void onMessage(final Message message) throws Exception {
        // prepare outbound event
        final Event event = Event.create();
        final Event.Serializer serializer = event.serializer(1024);
        serializer.key("key").count(1).done();

        // send outbound
        event.setPostWireTs(message.getPostWireTs());
        //_engine.sendMessage(_channel, event);

        _channel.sendMessage(message, MessageChannel.ALREADY_SYNCD | MessageChannel.SENDER_ALREADY_RESOLVED | MessageChannel.SNO_ALREADY_RESOLVED | MessageChannel.KEY_ALREADY_RESOLVED | MessageChannel.KEY_ALREADY_VALIDATED);
        event.dispose();

        //_messageSender.sendMessage(1, event);
    }

    //@AppEventHandlerAccessor
    //final public IEventHandler getEventHandler() {
    //    return this;
    //}

	@AppInjectionPoint
	final public void setEngine(AepEngine engine) {
		_engine = engine;
	}

	@AppInjectionPoint
	final public void setMessageSender(AepMessageSender messageSender) {
		_messageSender = messageSender;
	}

    @Override
    final public void onEvent(final com.neeve.event.Event event) {
        try {
            switch (event.getType()) {
                case SmaEventTypes.MESSAGE:
                    onMessage((Message)(((MessageEvent)event).getMessageView()));
                    break;

                default:
                    break;
            }
        }
        catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    final private static void printUsage() {
        System.err.println("Usage Processor");
        System.err.println("--------------------------------------------------------------------------------------------------------------------");
        System.err.println(" [{-s, --server} Launch in a Rumi server]");
        System.err.println("   If specified, then the processor launches an embedded Rumi server to launch and manage the service. (default=false)");
        System.err.println("--------------------------------------------------------------------------------------------------------------------");
        System.err.println(" [{-h, --help} print this help string]");
    }

    final public static void main(final String args[]) {
        final CmdLineParser parser = new CmdLineParser();
        final CmdLineParser.Option serverOption = parser.addBooleanOption('s', "server");
        try {
            // parse
            parser.parse(args);
            final boolean launchInServer = (Boolean)parser.getOptionValue(serverOption, false);
            
            // load config
            VMConfigurer.configure(new File(Paths.get(Config.getRootDirectory().toString(), "conf", "config.xml").toString()), UtlTailoring.ENV_SUBSTITUTION_RESOLVER);
            Config.allowDuplicateEnvironmentInitialization(launchInServer);
            Config.initializeEnvironment();

            // how we start the app depends on whether telemtry is enabled or not
            if (launchInServer) {
                // start the server
                SrvConfigDescriptor serverDescriptor = SrvConfigDescriptor.load("processor-1a");
                EmbeddedXVM server = EmbeddedXVM.create(serverDescriptor);
                server.start();

                /*
                serverDescriptor = SrvConfigDescriptor.load("vwap-engine-1a");
                server = EmbeddedXVM.create(serverDescriptor);
                server.start();

                serverDescriptor = SrvConfigDescriptor.load("position-keeper-1a");
                server = EmbeddedXVM.create(serverDescriptor);
                server.start();

                serverDescriptor = SrvConfigDescriptor.load("pre-trade-limit-calculator-1a");
                server = EmbeddedXVM.create(serverDescriptor);
                server.start();

                serverDescriptor = SrvConfigDescriptor.load("exposure-monitor-1a");
                server = EmbeddedXVM.create(serverDescriptor);
                server.start();

                serverDescriptor = SrvConfigDescriptor.load("mog-gateway-1a");
                server = EmbeddedXVM.create(serverDescriptor);
                server.start();
                */
            }
            else {
                // create processor
                final Processor processor = new Processor(true);

                // load the processor's engine descriptor
                final AepEngineDescriptor engineDescriptor = AepEngineDescriptor.load("processor");
                engineDescriptor.setHAPolicy(AepEngine.HAPolicy.EventSourcing);

                // inject sender
                processor.setMessageSender(AepMessageSender.create());

                // create the engine
                final AepEngine engine = AepEngine.create(engineDescriptor, 
                                                          null,
                                                          new HashSet<Object>(Arrays.asList(new Object[] {processor})), 
                                                          //processor,
                                                          null,
                                                          //new HashSet<AepMessageSender>(Arrays.asList(new AepMessageSender[] { processor._messageSender })), 
                                                          null,
                                                          null);

                // inject engine
                processor.setEngine(engine);

                // start engine
                engine.start();
            }

            // block and wait. the remainder of the app is driven by inbound messages
            // driven by the processor's engine
            Thread.sleep(Long.MAX_VALUE);
        }
        catch (Throwable e) {
            e.printStackTrace();
        }
    }
}

