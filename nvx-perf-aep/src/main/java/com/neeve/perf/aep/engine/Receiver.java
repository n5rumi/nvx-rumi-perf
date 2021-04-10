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
import com.neeve.aep.annotations.EventHandler;
import com.neeve.perf.aep.messages.Event;
import com.neeve.stats.StatsFactory;
import com.neeve.stats.IStats.Latencies;
import com.neeve.util.UtlTime;

public class Receiver {
    final private AepEngineDescriptor _engineDescriptor;
    final private Latencies _latencies;
    private long _numEventsReceived;

    private Receiver(final AepEngineDescriptor engineDescriptor) {
        _engineDescriptor = engineDescriptor;
        _latencies = StatsFactory.createLatencyStat("End-End Latency");
    }

    @EventHandler
    public final void onEvent(final Event event) {
        if (event.getOriginTs() > 0) {
            _latencies.add(UtlTime.now() - event.getOriginTs());
        }
        if (++_numEventsReceived % 10000 == 0) {
            System.out.println("Received " + _numEventsReceived + " events");
            _latencies.compute();
            System.out.println("50th=" + _latencies.median());
        }
    }

    final private void run() throws Exception {
        // create and start engine
        AepEngine engine = AepEngine.create(_engineDescriptor,
                                            null,
                                            new HashSet<Object>(Arrays.asList(new Object[] { this })),
                                            null,
                                            null,
                                            null);
        engine.start();

        // block and wait. the remainder of the app is driven by inbound messages
        Thread.sleep(Long.MAX_VALUE);
    }

    /**
     * Service entry point
     */
    final public static void main(final String args[]) {
        try {
            // configure
            AepEngineDescriptor descriptor = Configurer.configure("receiver", null, false, true);

            // run
            new Receiver(descriptor).run();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
