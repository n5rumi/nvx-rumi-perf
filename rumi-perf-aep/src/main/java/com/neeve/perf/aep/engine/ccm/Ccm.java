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
package com.neeve.perf.aep.engine.ccm;

import java.util.Arrays;
import java.util.HashSet;

import com.neeve.aep.AepEngineDescriptor;
import com.neeve.aep.AepEventDispatcher;
import com.neeve.aep.annotations.EventHandler;
import com.neeve.config.Config;
import com.neeve.emx.EmxFactory;
import com.neeve.emx.EmxNwLnkAcceptor;
import com.neeve.emx.EmxNwLnkBlockingReader;
import com.neeve.emx.EmxNwLnkConnector;
import com.neeve.emx.EmxNwLnkReader;
import com.neeve.emx.EmxNwLnk;
import com.neeve.emx.IEmxNwLnkClientEndpoint;
import com.neeve.emx.IEmxNwLnkServerEndpoint;
import com.neeve.emx.IEmxNwLnkPeerEndpoint;
import com.neeve.event.IEventHandler;
import com.neeve.event.IEventMultiplexer;
import com.neeve.event.EventMultiplexerFreeThreadedSerialized;
import com.neeve.event.EventMultiplexerFreeThreadedSerialized;
import com.neeve.event.EventMultiplexerPassThrough;
import com.neeve.event.EventMultiplexerSingleThreaded;
import com.neeve.io.IOBuffer;
import com.neeve.io.IIOBufferBackedEntity;
import com.neeve.ods.StoreDescriptor;
import com.neeve.ods.StoreObjectFactoryRegistry;
import com.neeve.ods.StorePersisterDescriptor;
import com.neeve.ods.StoreReplicatorDescriptor;
import com.neeve.ods.impl.StoreReplicator;
import com.neeve.perf.aep.messages.Event;
import com.neeve.perf.aep.messages.Message;
import com.neeve.rog.IRogMessage;
import com.neeve.rog.log.RogMessageLog;
import com.neeve.sma.MessageBusBinding;
import com.neeve.sma.MessageBusBinding;
import com.neeve.sma.MessageBusBindingFactory;
import com.neeve.sma.MessageBusDescriptor;
import com.neeve.sma.MessageChannel;
import com.neeve.sma.MessageViewFactoryRegistry;
import com.neeve.sma.event.MessageEvent;
import com.neeve.sma.event.SmaEventTypes;
import com.neeve.util.UtlProc;
import com.neeve.util.UtlThread;
import com.neeve.util.UtlTime;

final class Ccm {
    abstract private class Replicator {
        protected String _descriptor;

        final String descriptor() {
            return _descriptor;
        }
    }

    final private class SocketReplicator extends Replicator {
        final private class AcceptCallback implements EmxNwLnkAcceptor.Callback {
            @Override
            final public void handleAcceptedLink(final EmxNwLnk link) {}
            @Override
            final public void handleAcceptorFailure(final Throwable cause) {}
        }

        final private class ReadCallback implements EmxNwLnkReader.Callback {
            @Override
            final public int handleReadData(final EmxNwLnk link, final IOBuffer iobuf, final int length) {
                return length; 
            }

            @Override
            final public void handleLinkClosure(final EmxNwLnk lnk) {
                System.out.println("Link closed by peer");
            }

            @Override
            final public void handleLinkFailure(final EmxNwLnk lnk, final Throwable cause) {
                cause.printStackTrace();
            }
        }

        private EmxNwLnk _link;

        SocketReplicator(final StoreReplicatorDescriptor descriptor) {
            _descriptor = "tcp://" + descriptor.getProperty(StoreReplicatorDescriptor.PROP_STORE_REPLICATOR_LOCALIFADDR) + ":" + descriptor.getProperty(StoreReplicatorDescriptor.PROP_STORE_REPLICATOR_LOCALPORT, "0");
        }

        final private EmxNwLnk prepare(final EmxNwLnk link) throws Exception {
            link.setReadBuffer(IOBuffer.create(8192), 0);
            link.configureBlockingRead(true);
            link.configureBlockingWrite(true);
            return link;

        }

        final private void connect() throws Exception {
            _link = prepare(EmxNwLnkConnector.create(_descriptor).connect());
        }

        final private void accept() throws Exception {
            _link = prepare(EmxNwLnkAcceptor.create(_descriptor, new AcceptCallback()).accept());
        }

        final private void startRead() throws Exception {
            new Thread(EmxNwLnkBlockingReader.create(_link, new ReadCallback())).start();
        }

        final void open(final boolean primary) throws Exception {
            if (primary) {
                connect();
            }
            else {
                accept();
                startRead();
            }
        }

        final void replicate(final IIOBufferBackedEntity message) throws Exception {
            _link.write(message.getSerializedBuffer(), 0, message.getSerializedBufferLength());
        }
    }

    final private class RdmaReplicator extends Replicator implements IEmxNwLnkPeerEndpoint.IDataReceiver {
        private IEmxNwLnkClientEndpoint _cep;
        private IEmxNwLnkServerEndpoint _sep;
        private IEmxNwLnkPeerEndpoint _pep;

        RdmaReplicator(final StoreReplicatorDescriptor descriptor) {
            _descriptor = "rdma://" + descriptor.getProperty(StoreReplicatorDescriptor.PROP_STORE_REPLICATOR_LOCALIFADDR) + ":" + descriptor.getProperty(StoreReplicatorDescriptor.PROP_STORE_REPLICATOR_LOCALPORT, "0");
        }

        final private void connect() throws Exception {
            _cep = EmxFactory.getInstance().createNwLnkClientEndpoint(EmxFactory.EmxImpl.UCX, _descriptor, null);
            _pep = _cep.connect();
        }

        final private void accept() throws Exception {
            _sep = EmxFactory.getInstance().createNwLnkServerEndpoint(EmxFactory.EmxImpl.UCX, _descriptor, null);
            _pep = _sep.accept();
        }

        final void open(final boolean primary) throws Exception {
            if (primary) {
                connect();
            }
            else {
                accept();
                _pep.read(this);
            }
        }

        final void replicate(final IRogMessage message) throws Exception {
            final IIOBufferBackedEntity bbe = (IIOBufferBackedEntity)message;
            _pep.write(bbe.getSerializedBuffer(), 0, bbe.getSerializedBufferLength());
        }

        @Override
        final public void onData(final long addr, final int offset, final int len) {
            //System.out.println("Received a message (len=" + len + ")");
        }
    }

    final private class MultiplexEventHandler implements IEventHandler {
        @Override
        final public void onEvent(final com.neeve.event.Event event) {
            _multiplexer.multiplexEvent(event, 0);
        }
    }

    final private class DispatchEventHandler implements IEventHandler {
        @Override
        final public void onEvent(final com.neeve.event.Event event) {
            switch (event.getType()) {
                case SmaEventTypes.MESSAGE:
                    onMessage((Message)(((MessageEvent)event).getMessageView()));
                    break;

                default:
                    break;
            }
//            _dispatcher.onEvent(event);
        }
    }

    final private static String APP_NAME = "processor";
    final private Processor _processor;
    final private boolean _primary;
    final private long _mainAffinity;
    final private AepEngineDescriptor _engineDescriptor;
    final private StoreDescriptor _storeDescriptor;
    final private MessageBusDescriptor _busDescriptor;
    final private RogMessageLog _log;
    final private RdmaReplicator _replicator;
    final private MultiplexEventHandler _multiplexEventHandler;
    final private DispatchEventHandler _dispatchEventHandler;
    final private IEventMultiplexer _multiplexer;
    final private AepEventDispatcher _dispatcher;
    private MessageBusBinding _binding;
    private MessageChannel _channel;
    private IRogMessage _inMessage;
    private IRogMessage _outMessage;

    Ccm(final Processor processor) throws Exception {
        // store variables
        _processor = processor;
        _primary = Config.getValue("processor.role", "Primary").equalsIgnoreCase("primary");

        // store main thread affinity
        _mainAffinity = UtlThread.parseAffinityMask(Config.getValue("processor.mainaffinity", "0"));
        
        // load descriptors
        _storeDescriptor = StoreDescriptor.exists(APP_NAME) ? StoreDescriptor.load(APP_NAME) : null;
        _busDescriptor = MessageBusDescriptor.load(APP_NAME, APP_NAME);
        _engineDescriptor = AepEngineDescriptor.load(APP_NAME);
        
        // register factories
        MessageViewFactoryRegistry.getInstance().registerMessageViewFactory("com.neeve.perf.aep.messages.MessageFactory"); 
        StoreObjectFactoryRegistry.getInstance().registerObjectFactory("com.neeve.perf.aep.messages.MessageFactory");

        // create the log
        if (_storeDescriptor != null && _storeDescriptor.getPersister() != null) {
            (_log = RogMessageLog.create("recovery", StorePersisterDescriptor.load(_storeDescriptor.getPersister()).getProperties())).open();
        }
        else {
            _log = null;
        }

        // create the replicator
        if (_storeDescriptor != null && _storeDescriptor.getReplicator() != null) {
            _replicator = new RdmaReplicator(StoreReplicatorDescriptor.load(_storeDescriptor.getReplicator()));
        }
        else {
            _replicator = null;
        }

        // create the dispatcher
        _dispatcher = AepEventDispatcher.create(new HashSet<Object>(Arrays.asList(new Object[] { this })), null);

        // create the event handlers
        _multiplexEventHandler = new MultiplexEventHandler();
        _dispatchEventHandler = new DispatchEventHandler();

        // create and open the multiplexer
        switch (_engineDescriptor.getEventMultiplexerType()) {
            case FreeThreadedSerialized:
                _multiplexer = EventMultiplexerFreeThreadedSerialized.create(_engineDescriptor.getName(),
                                                                             _engineDescriptor.getAdministrative(),
                                                                             _dispatchEventHandler,
                                                                             _engineDescriptor.getEventMultiplexerProperties());
                break;

            case DedicatedThreaded:
                _multiplexer = EventMultiplexerSingleThreaded.create(_engineDescriptor.getName(),
                                                                     _engineDescriptor.getAdministrative(),
                                                                     _dispatchEventHandler,
                                                                     _engineDescriptor.getEventMultiplexerProperties());
                break;

            default:
                _multiplexer = EventMultiplexerPassThrough.create(_engineDescriptor.getName(),
                                                                  _engineDescriptor.getAdministrative(),
                                                                  _dispatchEventHandler,
                                                                  _engineDescriptor.getEventMultiplexerProperties());

        }
        _multiplexer.open();
    }

    final private void checkAndStartMessaging() {
        try {
            if (_primary) {
                System.out.println("Starting messaging...");
                _binding = MessageBusBindingFactory.getInstance().createBinding(APP_NAME, _busDescriptor, _multiplexEventHandler);
                (_channel = _binding.getMessageChannel("client")).join(0);
                _binding.start();
            }
        }
        catch (Throwable e) {
            e.printStackTrace();
        }
    }

    final private void commit() throws Exception {
        try {
            // log
            if (_log != null) {
                _log.log(_inMessage, true, true);
            }

            // if primary, replicate and send outbound message
            if (_primary) {
                // replicate
                if (_replicator != null) {
                    _replicator.replicate(_inMessage);
                }

                // send
                if (_outMessage != null) {
                    _outMessage.setPostWireTs(_inMessage.getPostWireTs());
                    _channel.sendMessage(_outMessage, MessageChannel.ALREADY_SYNCD | MessageChannel.SENDER_ALREADY_RESOLVED | MessageChannel.SNO_ALREADY_RESOLVED | MessageChannel.KEY_ALREADY_RESOLVED | MessageChannel.KEY_ALREADY_VALIDATED);
                }
            }
        }
        finally {
            if (_outMessage != null) {
                _outMessage.dispose();
            }
            _inMessage = _outMessage = null; 
        }
    }

    @EventHandler
    final public void onMessage(final Message message) {
        try {
            // store inMessage
            _inMessage = message;

            // dispatch
            _processor.handleMessage(message);

            // commit
            commit();
        }
        catch (Throwable e) {
            e.printStackTrace();
        }
    }

    final void run() throws Exception {
        // affinitize
        UtlThread.setCPUAffinityMask(_mainAffinity);

        // output the PID
        System.out.println("PID is " + UtlProc.getPid());
        System.out.println("Persistence is " + (_log != null ? "ON" : "OFF"));
        System.out.println("Replication is " + (_replicator != null ? "ON (" + _replicator.descriptor() + ")" : "OFF"));
        System.out.println("Press any key to continue...");
        System.in.read();

        // open the replication channel
        if (_replicator != null) {
            _replicator.open(_primary);
        }
        
        // start messaging 
        checkAndStartMessaging();

        // block and wait. the remainder of the app is driven by inbound messages
        Thread.sleep(Long.MAX_VALUE);
    }

    final void sendMessage(final IRogMessage message) {
        _outMessage = message;
    }
}
