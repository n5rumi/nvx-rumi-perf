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
package com.neeve.perf.aep.engine;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;

import org.apache.commons.lang3.RandomStringUtils;

import com.neeve.aep.AepEngine;
import com.neeve.aep.AepEngineDescriptor;
import com.neeve.aep.AepMessageSender;
import com.neeve.config.Config;
import com.neeve.perf.aep.messages.Message;
import com.neeve.stats.IStats.Counter;
import com.neeve.stats.StatsFactory;
import com.neeve.trace.Tracer;
import com.neeve.util.UtlGovernor;
import com.neeve.util.UtlThrowable;

public class Sender {
    final private int _keyCount;
    final private int _sendCount;
    final private int _sendRate;
    final private Tracer _tracer;
    final private String[] _keys;
    final private Random _random;
    final private AepEngineDescriptor _engineDescriptor;
    final private AepMessageSender _messageSender;

    private Sender(final AepEngineDescriptor engineDescriptor) {
        _keyCount = Config.getValue("perf.aep.keyCount", 1000);
        _sendCount = Config.getValue("perf.aep.sendCount", 10000);
        _sendRate = Config.getValue("perf.aep.sendRate", 1000);
        _tracer = Tracer.create("sender", Tracer.Level.INFO);
        _random = new Random(System.currentTimeMillis());
        _keys = new String[_keyCount];
        for (int i = 0; i < _keys.length ; i++) {
            _keys[i] = RandomStringUtils.random(10, true, true);
        }
        _engineDescriptor = engineDescriptor;
        _messageSender = AepMessageSender.create();
    }

    final private void sendMessages(final AepEngine engine) throws Exception {
        _tracer.log("Sending " + _sendCount + " messages at " + _sendRate + "/sec", Tracer.Level.INFO);
        final UtlGovernor sendGoverner = new UtlGovernor(_sendRate);
        int sent = 0;
        while (sent++ < _sendCount) {
            final Message message = Message.create();
            final Message.Serializer serializer = message.serializer(1024);
            serializer.key(_keys[_random.nextInt(_keyCount)]).done();
            _messageSender.sendMessage("messages", message);
            if (sent % 10000 == 0) {
                _tracer.log("Sent " + sent + " messages", Tracer.Level.INFO);
            }
            sendGoverner.blockToNext();
        }
    }

    final private void run() throws Exception {
        // create and start engine
        AepEngine engine = AepEngine.create(_engineDescriptor,
                                            null,
                                            new HashSet<Object>(Arrays.asList(new Object[] { this })),
                                            null,
                                            new HashSet<AepMessageSender>(Arrays.asList(new AepMessageSender[] { _messageSender })),
                                            null);
        engine.start();

        // wait for messaging to start before sending
        engine.waitForMessagingToStart();

        // send messages
        sendMessages(engine);
    }

    /**
     * Service entry point
     */
    final public static void main(final String args[]) {
        try {
            // configure
            AepEngineDescriptor descriptor = Configurer.configure("sender", null, false, false);

            // run
            new Sender(descriptor).run();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
