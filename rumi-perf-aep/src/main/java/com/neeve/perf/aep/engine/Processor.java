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

import com.neeve.aep.AepEngine;
import com.neeve.aep.AepEngineDescriptor;
import com.neeve.aep.AepMessageSender;
import com.neeve.aep.IAepApplicationStateFactory;
import com.neeve.aep.annotations.EventHandler;
import com.neeve.perf.aep.messages.Event;
import com.neeve.perf.aep.messages.Message;
import com.neeve.perf.aep.engine.state.Count;
import com.neeve.perf.aep.engine.state.Counts;
import com.neeve.perf.aep.engine.state.Repository;
import com.neeve.sma.MessageView;

public class Processor {
    final private AepEngineDescriptor _engineDescriptor;
    final private AepMessageSender _messageSender;

    private Processor(final AepEngineDescriptor engineDescriptor) {
        _engineDescriptor = engineDescriptor;
        _messageSender = AepMessageSender.create();
    }

    final private IAepApplicationStateFactory getStateFactory() {
        return new IAepApplicationStateFactory() {
            @Override
            final public Repository createState(MessageView view) {
                return Repository.create();
            }
        };
    }

    final private void run() throws Exception {
        // create and start engine
        AepEngine engine = AepEngine.create(_engineDescriptor,
                                            getStateFactory(),
                                            new HashSet<Object>(Arrays.asList(new Object[] { this })),
                                            null,
                                            new HashSet<AepMessageSender>(Arrays.asList(new AepMessageSender[] { _messageSender })),
                                            null);
        engine.start();

        // block and wait. the remainder of the app is driven by inbound messages
        Thread.sleep(Long.MAX_VALUE);
    }

    @EventHandler
    final public void onMessage(final Message message, final Repository repository) {
        // fetch data from incoming message
        final String key = message.getKey();

        // ensure record is present in count collection for this key
        Count count = repository.getCounts().get(key);
        if (count == null) {
            repository.getCounts().put(key, count = Count.create());
        }

        // update state
        final long updatedCount = count.getCount() + 1;
        count.setCount(updatedCount);

        // create outbound event
        final Event event = Event.create();
        final Event.Serializer serializer = event.serializer(1024);
        serializer.key(key).count(updatedCount).done();

        // send event
        _messageSender.sendMessage("events", event);
    }

    /**
     * Service entry point
     */
    final public static void main(final String args[]) {
        try {
            // configure
            AepEngineDescriptor descriptor = Configurer.configure("processor", "com.neeve.perf.aep.engine.state.Factory", true, false);

            // run
            new Processor(descriptor).run();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
