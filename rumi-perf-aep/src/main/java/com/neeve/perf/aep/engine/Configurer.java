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

import com.neeve.aep.AepEngineDescriptor;
import com.neeve.aep.AepBusConnection;
import com.neeve.config.Config;
import com.neeve.ods.StoreDescriptor;
import com.neeve.ods.StorePersisterDescriptor;
import com.neeve.ods.StoreReplicatorDescriptor;
import com.neeve.sma.MessageBusDescriptor;
import com.neeve.sma.MessageChannel;
import com.neeve.sma.MessageChannelDescriptor;
import com.neeve.sma.MessageViewFactoryRegistry;
import com.neeve.sma.SmaException;

final class Configurer {
    final private static String MESSAGES_CHANNEL_NAME = "messages";
    final private static String EVENTS_CHANNEL_NAME = "events";

    final private static MessageBusDescriptor configureMessageBus(final String busName) throws Exception {
        // create and save the messaging descriptor to the config repo
        // ...create bus
        MessageBusDescriptor busDescriptor = MessageBusDescriptor.create("perf-aep");
        // ...add 'messages' channel to bus
        MessageChannelDescriptor channelDescriptor = MessageChannelDescriptor.create(MESSAGES_CHANNEL_NAME, busDescriptor);
        channelDescriptor.setChannelId((short)1);
        channelDescriptor.setChannelQos(MessageChannel.Qos.valueOf(Config.getValue("perf.aep.channel." + MESSAGES_CHANNEL_NAME + ".qos", MessageChannel.Qos.Guaranteed.toString())));
        channelDescriptor.setChannelKey(Config.getValue("perf.aep.channel." + MESSAGES_CHANNEL_NAME + ".key", null));
        busDescriptor.addChannel(channelDescriptor);
        // ...add 'events' channel to bus
        channelDescriptor = MessageChannelDescriptor.create(EVENTS_CHANNEL_NAME, busDescriptor);
        channelDescriptor.setChannelId((short)2);
        channelDescriptor.setChannelQos(MessageChannel.Qos.valueOf(Config.getValue("perf.aep.channel." + EVENTS_CHANNEL_NAME + ".qos", MessageChannel.Qos.Guaranteed.toString())));
        channelDescriptor.setChannelKey(Config.getValue("perf.aep.channel." + EVENTS_CHANNEL_NAME + ".key", null));
        busDescriptor.addChannel(channelDescriptor);
        // ...save descriptor to repository
        busDescriptor.save((String)null);

        // done
        return busDescriptor;
    }

    final private static StoreDescriptor configureStore(final String serviceName, final String stateFactory) throws Exception {
        // create and save a store descriptor for the engine to the config repo
        // ...persister descriptor
        StorePersisterDescriptor persisterDescriptor = StorePersisterDescriptor.create(serviceName);
        persisterDescriptor.save();
        // ...replicator descriptor
        StoreReplicatorDescriptor replicatorDescriptor = StoreReplicatorDescriptor.create(serviceName);
        replicatorDescriptor.save();
        StoreDescriptor storeDescriptor = StoreDescriptor.create(serviceName);
        storeDescriptor.setPersister(persisterDescriptor.getName());
        storeDescriptor.setReplicator(replicatorDescriptor.getName());
        // ...save descriptor to repository
        storeDescriptor.save();

        // done
        return storeDescriptor;
    }

    final static AepEngineDescriptor configure(final String serviceName, 
                                               final String stateFactory,
                                               final boolean processMessages,
                                               final boolean processEvents) throws Exception {
        // initialize config environment
        Config.initializeEnvironment();

        // configure messaging bus used for commmunication between services
        final MessageBusDescriptor busDescriptor = configureMessageBus(serviceName);

        // configure service's store
        final StoreDescriptor storeDescriptor = configureStore(serviceName, stateFactory);

        // create engine descriptor
        AepEngineDescriptor engineDescriptor = AepEngineDescriptor.create(serviceName);
        // ...configure store
        engineDescriptor.setStore(storeDescriptor.getName());
        if (stateFactory != null) engineDescriptor.addStateFactory(stateFactory);
        engineDescriptor.addStateFactory("com.neeve.perf.aep.messages.Factory");
        // ...configure messaging
        // ...... messages channel
        AepEngineDescriptor.ChannelConfig channelConfig = new AepEngineDescriptor.ChannelConfig();
        channelConfig.setJoin(processMessages);
        channelConfig.setFilter(Config.getValue("perf.aep.channel." + MESSAGES_CHANNEL_NAME + "." + serviceName + ".filter", null));
        engineDescriptor.addChannel(busDescriptor.getName(), MESSAGES_CHANNEL_NAME, channelConfig);
        // ...... events channel
        channelConfig = new AepEngineDescriptor.ChannelConfig();
        channelConfig.setJoin(processEvents);
        channelConfig.setFilter(Config.getValue("perf.aep.channel." + EVENTS_CHANNEL_NAME + "." + serviceName + ".filter", null));
        engineDescriptor.addChannel(busDescriptor.getName(), EVENTS_CHANNEL_NAME, channelConfig);
        // .......connection descriptor
        engineDescriptor.setBusConnectionProperty(busDescriptor.getName(), 
                                                  AepBusConnection.PROPNAME_PROVIDER_DESCRIPTOR, 
                                                  Config.getValue("perf.aep.bus." + serviceName + ".descriptor", Config.getValue("perf.aep.bus.descriptor", null)));
        engineDescriptor.addMessageFactory("com.neeve.perf.aep.messages.Factory");

        // done
        return engineDescriptor;
    }
}
