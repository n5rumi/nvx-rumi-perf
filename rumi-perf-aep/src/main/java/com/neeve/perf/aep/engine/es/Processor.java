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
import com.neeve.config.Config;
import com.neeve.config.VMConfigurer;
import com.neeve.event.IEventHandler;
import com.neeve.perf.aep.engine.LatencyRecorder;
import com.neeve.perf.aep.messages.Event;
import com.neeve.perf.aep.messages.Message;
import com.neeve.sma.event.MessageEvent;
import com.neeve.sma.event.SmaEventTypes;
import com.neeve.util.UtlTailoring;
import com.neeve.util.UtlTime;

final public class Processor implements IEventHandler {
    final private AepMessageSender _messageSender;
    final private AepEngine _engine;

    public Processor(final AepEngineDescriptor engineDescriptor) {
        // create message sender
        _messageSender = AepMessageSender.create();

        // create engine
        engineDescriptor.setHAPolicy(AepEngine.HAPolicy.EventSourcing);
        _engine = AepEngine.create(engineDescriptor, 
                                   null,
                                   //new HashSet<Object>(Arrays.asList(new Object[] { this })), 
                                   new HashSet<Object>(Arrays.asList(new Object[] { })), 
                                   this,
                                   //null, 
                                   new HashSet<AepMessageSender>(Arrays.asList(new AepMessageSender[] { _messageSender })), 
                                   null);
    }

    final private void run() throws Exception {
        // start engine
        _engine.start();

        // block and wait. the remainder of the app is driven by inbound messages
        Thread.sleep(Long.MAX_VALUE);
    }

    //@EventHandler
    final private void onMessage(final Message message) throws Exception {
        // record w2b
        final long ts1 = UtlTime.now();
        LatencyRecorder.recordW2b(ts1 - message.getPostWireTs());

        // prepare outbound event
        final Event event = Event.create();
        final Event.Serializer serializer = event.serializer(1024);
        serializer.key("key").count(1).done();
        final long ts2 = UtlTime.now();
        LatencyRecorder.recordB(ts2 - ts1);

        // send outbound
        final long ts3 = UtlTime.now();
        event.setPostWireTs(message.getPostWireTs());
        _messageSender.sendMessage(1, event);
        LatencyRecorder.recordS(UtlTime.now() - ts3);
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
        System.err.println(" [{-t, --telemtry} Enable telemetry]");
        System.err.println("   If specified, then the processor launches an embedded Rumi server to collect and push application telemtry. (default=false)");
        System.err.println("--------------------------------------------------------------------------------------------------------------------");
        System.err.println(" [{-h, --help} print this help string]");
    }

    final public static void main(final String args[]) {
        final CmdLineParser parser = new CmdLineParser();
        final CmdLineParser.Option telemtryOption = parser.addBooleanOption('t', "telemtry");
        try {
            // parse
            parser.parse(args);
            final boolean enableTelemetry = (Boolean)parser.getOptionValue(telemtryOption, false);
            
            // load config
            VMConfigurer.configure(new File(Paths.get(Config.getRootDirectory().toString(), "conf", "config.xml").toString()), UtlTailoring.ENV_SUBSTITUTION_RESOLVER);
            Config.initializeEnvironment();
            final AepEngineDescriptor engineDescriptor = AepEngineDescriptor.load("processor");

            // run
            new Processor(engineDescriptor).run();
        }
        catch (Throwable e) {
            e.printStackTrace();
        }
    }
}

