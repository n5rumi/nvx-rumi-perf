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
package com.neeve.perf.persist;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Reader;
import java.util.Properties;

import com.neeve.io.IOBuffer;
import com.neeve.ods.IStoreBinding;
import com.neeve.ods.StoreBinding;
import com.neeve.ods.StoreCommitEntry;
import com.neeve.perf.serialization.rumi.quark.Car;
import com.neeve.perf.serialization.rumi.quark.serial.CarBenchmark;
import com.neeve.pkt.PktFactory;
import com.neeve.pkt.PktPacket;
import com.neeve.pkt.log.PktRecoveryLog;
import com.neeve.pkt.types.PktBodyData;
import com.neeve.pkt.types.PktBodyTypesBase;
import com.neeve.rog.IRogMessage;
import com.neeve.util.UtlConstants;
import com.neeve.util.UtlThread;

import jargs.gnu.CmdLineParser;

final public class PacketLogger {
    final private class PacketProcessor {
        private int _i;
        private int _di;
        private long _start;
        private long _istart;
        private boolean _warmupCompleted;
        private int _postWarmupCount;
        private long _postWarmupStart;

        final void start() {
            _i = 0;
            _di = 0;
            _start = System.nanoTime();
            _istart = _start;
            _warmupCompleted = false;
            _postWarmupCount = 0;
            _postWarmupStart = 0;
        }

        final void handlePacket(final PktPacket packet) {
            if (packet != null) {
                packet.dispose();
            }
            _di++;
            _i++;
            if (_warmupCompleted) {
                _postWarmupCount++;
            }
            final long current = System.nanoTime();
            if (!_warmupCompleted && current - _start > 1000000000L) { // 1 second warmup
                System.out.println("Warm up complete.");
                _postWarmupStart = current;
                _warmupCompleted = true;
            }
            if (current - _istart > 1000000000L) { // every 1 second
                final int effectiveRate = (int)((_di * 1000000000L) / (current - _istart));
                System.out.println("Read=" + _i + " Rate=" + effectiveRate);
                _istart = current;
                _di = 0;
            }
        }

        final int count() {
            return _i;
        }

        final void done() {
            final long current = System.nanoTime();
            final int overallRate = (int)((_postWarmupCount * 1000000000L) / (current - _postWarmupStart));
            System.out.println("Done (Read=" + _i + " [Post Warmup=" + _postWarmupCount + "] Rate=" + overallRate + ")");
        }
    }

    final private class PacketReceiver implements PktRecoveryLog.IPacketReceiver {
        final private PacketProcessor _processor;

        PacketReceiver(final PacketProcessor processor) {
            _processor = processor;
        }

        @Override
        final public void onPacket(final PktPacket packet) {
            _processor.handlePacket(packet);
        }
    }

    final private class PacketBufferReceiver implements PktRecoveryLog.IPacketBufferReceiver {
        final private PacketProcessor _processor;
        final private PktFactory _packetFactory;
        final private PktPacket _packet;

        PacketBufferReceiver(final PacketProcessor processor) {
            _processor = processor;
            _packetFactory = PktFactory.getInstance();
            _packet = _packetFactory.createPacket(PktBodyTypesBase.DATA);
        }

        @Override
        final public void onPacket(final IOBuffer buffer, final int bufferPosition, final int packetLength, final long filePosition) {
            _packet.deserialize(buffer, bufferPosition, true);
            _packet.acquire();
            //_processor.handlePacket(_packetFactory.createPacket(buffer, bufferPosition, packetLength, true));
            _processor.handlePacket(_packet);
        }

        @Override
        final public void onBufferChange(final IOBuffer from, final IOBuffer to) {
        }
    }

    final private PktRecoveryLog _log;

    PacketLogger(final String logLocation,
                 final int initialLogLength,
                 final boolean zeroOutInitial,
                 final int pageSize,
                 final int readBufferSize,
                 final int writeBufferSize,
                 final boolean flushUsingMappedMemory,
                 final boolean flushDirectFromPacket) throws Exception {
        // create log
        System.out.println("Creating log...");
        long ts = System.nanoTime();
        _log = PktRecoveryLog.create(logLocation, "perf.log")
                             .setOpenMode(PktRecoveryLog.FileOpenMode.rw)
                             .setInitialLength(initialLogLength * 1024l * 1024l * 1024l)
                             .setZeroOutInitial(zeroOutInitial)
                             .setPageSize(pageSize)
                             .setReadBufferSize(readBufferSize)
                             .setWriteBufferSize(writeBufferSize)
                             .setFlushUsingMappedMemory(flushUsingMappedMemory)
                             .setFlushDirectFromPacket(flushDirectFromPacket);
        System.out.println("Created log in " + (((System.nanoTime() - ts)) / 1000l) + " us");
    }

    final private IRogMessage createMessage() {
        final IOBuffer serializedCar = IOBuffer.create(1024);
        final Car car = Car.create().deserializeFrom(serializedCar, 0, CarBenchmark.serializeTo(Car.Serializer.create(), serializedCar));
        System.out.println("MESSAGE SERIALIZED SIZE IS " + car.getSerializedBufferLength());
        return car;
    }

    final private PktPacket createPacket() {
        return PktFactory.getInstance().createPacket(PktBodyTypesBase.DATA);
    }

    final private PktPacket populatePacket(final IRogMessage message, final PktPacket packet, final boolean populateStorePacketMetadata) {
        message.serializeTo(packet);
        if (populateStorePacketMetadata) {
            StoreBinding.prepareStorePacketHeader(message,
                                                  packet,
                                                  IStoreBinding.Operation.Send,
                                                  message.getOid(),
                                                  message.getOfid(),
                                                  message.getObjectType(),
                                                  message.getTransactionId(),
                                                  message.getStableTransactionId(),
                                                  message.getCheckpointVersion(),
                                                  message.getContentEncodingType(),
                                                  false,
                                                  true,
                                                  null);
        }
        packet.sync();
        return packet;
    }

    final private void writeLatencies(final String filename, final int count, final int[] latencies) throws IOException {
        final FileOutputStream fos = new FileOutputStream(new File(filename));
        final DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(fos, 8192));
        for (int k = 0; k < count; k++) {
            dos.writeInt(latencies[k]);
        }
        dos.flush();
        dos.close();
    }

    final private void write(final int count,
                             final int rate,
                             final boolean sync,
                             final boolean supportTailing,
                             final boolean populateStorePacketMetadata,
                             final int flushAfter,
                             final boolean recordTimes,
                             final long nanoTimeOverhead) {
        System.out.println("Writing...");
        final IRogMessage message = createMessage();
        final PktPacket packet = createPacket();
        final int[] populateTimes = recordTimes ? new int[count] : null;
        final int[] writeTimes = recordTimes ? new int[count] : null;
        final int[] flushTimes = recordTimes ? new int[count] : null;
        final int[] totalTimes = recordTimes ? new int[count] : null;
        try {
            int i = 0;
            final long start = System.nanoTime();
            long istart = start;
            int di = 0;
            final long nanosPerMsg = rate > 0 ? (1000000000l / rate) : 0;
            long next = start + nanosPerMsg;
            long numToFlush = flushAfter <= 0 ? Long.MAX_VALUE : flushAfter;
            int numFlushes = 0;
            while (i < count) {
                final long current = System.nanoTime();
                if (current >= next) {
                    long t0 = recordTimes ? System.nanoTime() : 0l;
                    populatePacket(message, packet, populateStorePacketMetadata);
                    if (recordTimes) populateTimes[i] = (int)(System.nanoTime() - t0 - nanoTimeOverhead);
                    long t1 = recordTimes ? System.nanoTime() : 0l;
                    _log.write(packet, sync ? PktRecoveryLog.FLG_SYNC : 0);
                    if (recordTimes) writeTimes[i] = (int)(System.nanoTime() - t1 - nanoTimeOverhead);
                    if (--numToFlush == 0) {
                        t1 = recordTimes ? System.nanoTime() : 0l;
                        _log.flush(sync ? PktRecoveryLog.FLG_SYNC : 0);
                        if (recordTimes) flushTimes[numFlushes] = (int)(System.nanoTime() - t1 - nanoTimeOverhead);
                        numFlushes++;
                        numToFlush = flushAfter;
                    }
                    if (recordTimes) totalTimes[i] = (numToFlush == flushAfter) ? ((populateTimes[i] + writeTimes[i] + flushTimes[numFlushes-1])) : (populateTimes[i] + writeTimes[i]);
                    next += nanosPerMsg;
                    di++;
                    i++;
                }
                if (current - istart > 1000000000L) { // every 1 second
                    final int effectiveRate = (int)((di * 1000000000L) / (current - istart));
                    System.out.println("Written=" + i + " Rate=" + effectiveRate);
                    istart = current;
                    di = 0;
                }
            }
            _log.flush(sync ? PktRecoveryLog.FLG_SYNC : 0);
            final long current = System.nanoTime();
            final int overallRate = (int)((count * 1000000000L) / (current - start));
            System.out.println("Done (Written=" + i + " Rate=" + overallRate + ")");
            if (recordTimes) {
                try {
                    // packet populate times
                    System.out.println("Writing packet populate times...");
                    writeLatencies("populatetimes.bin", count, populateTimes);

                    // write times
                    System.out.println("Writing write times...");
                    writeLatencies("writetimes.bin", count, writeTimes);

                    // flush times
                    if (numFlushes > 0) {
                        System.out.println("Writing flush times...");
                        writeLatencies("flushtimes.bin", numFlushes, flushTimes);
                    }

                    // total times
                    System.out.println("Total times...");
                    writeLatencies("totaltimes.bin", count, totalTimes);
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
                System.out.println("Done");
            }
        }
        catch (Exception e) {
            System.out.println("Failure [" + e.toString() + "]...");
            e.printStackTrace();
        }
    }

    final private void readUsingMemoryMappedReader(final int count, final boolean usePacketBufferReceiver) throws IOException {
        final PacketProcessor processor = new PacketProcessor();
        long ts = System.nanoTime();
        final PktRecoveryLog.MemoryMappedReader reader = usePacketBufferReceiver ? _log.createMemoryMappedReader(new PacketBufferReceiver(processor)) : _log.createMemoryMappedReader(new PacketReceiver(processor));
        try {
            System.out.println("Created reader in " + (((System.nanoTime() - ts)) / 1000l) + " us");
            processor.start();
            while (processor.count() < count) {
                reader.read();
            }
            processor.done();
        }
        finally {
            reader.close(); 
        }
    }

    final private void readUsingRafReader(final int count) throws IOException {
        long ts = System.nanoTime();
        final PktRecoveryLog.Reader reader = _log.createReader();
        try {
            System.out.println("Created reader in " + (((System.nanoTime() - ts)) / 1000l) + " us");
            final PacketProcessor processor = new PacketProcessor();
            processor.start();
            PktPacket packet;
            for (int j = 0; j < count ; j++) {
                if ((packet = reader.next()) != null) {
                    processor.handlePacket(packet);
                }
            }
            processor.done();
        }
        finally {
            reader.close(); 
        }
    }

    final private void read(final int count, final boolean readUsingMappedMemory, final boolean usePacketBufferReceiver) {
        System.out.println("Reading (memoryMapped=" + readUsingMappedMemory + ", count=" + count + ")..."); 
        try {
            if (readUsingMappedMemory) {
                readUsingMemoryMappedReader(count, usePacketBufferReceiver);
            }
            else {
                readUsingRafReader(count);
            }
        }
        catch (Exception e) {
            System.out.println("Failure [" + e.toString() + "]...");
            e.printStackTrace();
        }
    }

    final private void run(final int count,
                           final int rate,
                           final boolean sync,
                           boolean supportTailing,
                           final boolean tail,
                           final boolean populateStorePacketMetadata,
                           final int flushAfter,
                           final boolean readUsingMappedMemory,
                           final boolean usePacketBufferReceiver,
                           final boolean recordTimes) {
        // dump run parameters
        if (tail) {
            supportTailing = true;
        }
        System.out.println(""); 
        System.out.println("*** Run Parameters");
        System.out.println("*** ...count=" + count);
        System.out.println("*** ...rate=" + rate);
        System.out.println("*** ...sync=" + sync);
        System.out.println("*** ...supportTailing=" + supportTailing);
        System.out.println("*** ...tail=" + tail);
        System.out.println("*** ...populateStorePacketMetadata=" + populateStorePacketMetadata);
        System.out.println("*** ...flushAfter=" + flushAfter + " (0=disabled)");
        System.out.println("*** ...readUsingMappedMemory=" + readUsingMappedMemory);
        System.out.println("*** ...usePacketBufferReceiver=" + usePacketBufferReceiver);
        System.out.println("*** ...recordTimes=" + recordTimes);
        System.out.println("");

        // calculate nanoTime overhead
        long nanoTimeOverhead = 0l;
        long start = System.nanoTime();
        System.out.println("Calculating nanoTime() overhead...");
        for (int i = 0; i < 100000000; i++) {
            System.nanoTime();
        }
        nanoTimeOverhead = (System.nanoTime() - start) / 100000000;
        
        // write and read
        try {
            // open log
            System.out.println("Opening log...");
            long ts = System.nanoTime();
            _log.open(supportTailing ? PktRecoveryLog.FLG_SUPPORT_TAILING : 0);
            System.out.println("Opened log in " + (((System.nanoTime() - ts)) / 1000l) + " us");

            // if tail, then start the read
            if (tail) {
                new Thread() {
                    @Override
                    final public void run() {
                        read(count, readUsingMappedMemory, usePacketBufferReceiver);
                    }
                }.start();
            }

            // write
            write(count, rate, sync, supportTailing, populateStorePacketMetadata, flushAfter, recordTimes, nanoTimeOverhead);

            // spacer
            System.out.println(""); 

            // read
            if (!tail) {
                // close log
                System.out.println("Closing log...");
                ts = System.nanoTime();
                _log.close();
                System.out.println("Log closed in " + (((System.nanoTime() - ts)) / 1000l) + " us");

                // open again
                System.out.println("Opening log...");
                ts = System.nanoTime();
                _log.open(supportTailing ? PktRecoveryLog.FLG_SUPPORT_TAILING : 0);
                System.out.println("Opened log in " + (((System.nanoTime() - ts)) / 1000l) + " us");

                // read
                read(count, readUsingMappedMemory, usePacketBufferReceiver);
            }
        }
        finally {
            _log.close();
        }
    }

    private static void printUsage() {
        System.err.println("Usage PacketLogger");
        System.err.println("--------------------------------------------------------------------------------------------------------------------");
        System.err.println("  [{-l, --logLocation} the directory where to create the log]");
        System.err.println("    Specifies the directory where the log should be created (default=\".\")");
        System.err.println("  [{-i, --initialLogLength} the preallocated length of the log]");
        System.err.println("    Specifies the preallocated length (in gigabytes) of the log (default=1)");
        System.err.println("  [{-z, --zeroOutInitial} zeroes out the preallocated length. only applies if --initialLength is specified and > 0]");
        System.err.println("    Specifies whether to zero out the preallocated length of the log (default=false)");
        System.err.println("--------------------------------------------------------------------------------------------------------------------");
        System.err.println("  [{-v, --populateStorePacketMetadata} populate metadata in packets being written as done by ODS binding when storing/replicating packets]");
        System.err.println("    Populate packet metadata in packets being written (default=false)");
        System.err.println("  [{-m, --flushUsingMappedMemory} whether to flush using a memory mapped IO");
        System.err.println("    Specifies whether to use a memory mapped IO to perform flush operations (default=false)");
        System.err.println("  [{-d, --flushDirectFromPacket} whether to flush directly from packet or not");
        System.err.println("    Specifies whether to flush directly from packet to the file (default=false)");
        System.err.println("  [{-a, --writeBufferSize} specifies the write buffer size]");
        System.err.println("    Specifies (in bytes) the threshold on in-memory cached log entries that trigger automatic flushes (default=8192)");
        System.err.println("  [{-f, --flushAfter} number of writes to flush after]");
        System.err.println("    Number of writes to flush after (default=0 i.e. no explicit flush)");
        System.err.println("  [{-y, --sync} sync during flush]");
        System.err.println("    Sync when flushing (default=false)");
        System.err.println("--------------------------------------------------------------------------------------------------------------------");
        System.err.println("  [{-e, --readUsingMappedMemory} whether to read using a memory mapped IO");
        System.err.println("    Specifies whether to use memory mapped IO to perform read operations (default=false)");
        System.err.println("  [{-b, --readBufferSize} specifies the read buffer size");
        System.err.println("    Specifies (in bytes) the size of the buffer used to perform reads. Does not apply if --readUsingMappedMemory is specified (default=8192)");
        System.err.println("  [{-g, --usePacketBufferReceiver} whether to use a packet buffer receiver to receive packets on read. (default is packet receiver)");
        System.err.println("    Specifies whether to use a packet buffer receiver to receive read packets. Only applies if --readUsingMappedMemory is specified  (default=false)");
        System.err.println("  [{-p, --pageSize} specifies the disk subsystem page size]");
        System.err.println("    Specifies (in bytes) the default for read buffer and write buffer sizes (default=8192)");
        System.err.println("--------------------------------------------------------------------------------------------------------------------");
        System.err.println("  [{-t, --supportTailing} run in mode that supports tailing]");
        System.err.println("    Run in mode that supports tailing (default=false)");
        System.err.println("  [{-x, --tail} run in tail mode]");
        System.err.println("    Run in tail mode i.e. concurrent read write. This option implicitly switches on --supportTailing (default=false)");
        System.err.println("--------------------------------------------------------------------------------------------------------------------");
        System.err.println("  [{-c, --count} number of packets to write]");
        System.err.println("    Number of packets to write (default=10,000,000)");
        System.err.println("  [{-r, --rate} packet write rate]");
        System.err.println("    Rate at which to write packets (default=-1 (unlimited))");
        System.err.println("--------------------------------------------------------------------------------------------------------------------");
        System.err.println("  [{-w, --time} record write times");
        System.err.println("    Records how long it takes to write each packet to the log (default=false)");
        System.err.println("--------------------------------------------------------------------------------------------------------------------");
        System.err.println("  [{-j, --affinity} CPU affinity of the write/read thread");
        System.err.println("    Sets the CPU affinity of the thread performing the read/write (default=false)");
        System.err.println("--------------------------------------------------------------------------------------------------------------------");
        System.err.println("  [{-h, --help} print this help string]");
        System.err.println("");
    }

    // entry point
    final public static void main(final String[] args) throws Exception {
        final CmdLineParser parser = new CmdLineParser();
        final CmdLineParser.Option logLocationOption = parser.addStringOption('l', "logLocation");
        final CmdLineParser.Option initialLogLengthOption = parser.addIntegerOption('i', "initialLogLength");
        final CmdLineParser.Option zeroOutInitialOption = parser.addBooleanOption('z', "zeroOutInitial");
        final CmdLineParser.Option populateStorePacketMetadataOption = parser.addBooleanOption('v', "populateStorePacketMetadata");
        final CmdLineParser.Option flushUsingMappedMemoryOption = parser.addBooleanOption('m', "flushUsingMappedMemory");
        final CmdLineParser.Option flushDirectFromPacketOption = parser.addBooleanOption('d', "flushDirectFromPacket");
        final CmdLineParser.Option writeBufferSizeOption = parser.addIntegerOption('a', "writeBufferSize");
        final CmdLineParser.Option flushAfterOption = parser.addIntegerOption('f', "flushAfter");
        final CmdLineParser.Option syncOption = parser.addBooleanOption('y', "sync");
        final CmdLineParser.Option readUsingMappedMemoryOption = parser.addBooleanOption('e', "readUsingMappedMemory");
        final CmdLineParser.Option readBufferSizeOption = parser.addIntegerOption('b', "readBufferSize");
        final CmdLineParser.Option usePacketBufferReceiverOption = parser.addBooleanOption('g', "usePacketBufferReceiver");
        final CmdLineParser.Option pageSizeOption = parser.addIntegerOption('p', "pageSize");
        final CmdLineParser.Option supportTailingOption = parser.addBooleanOption('t', "supportTailing");
        final CmdLineParser.Option tailOption = parser.addBooleanOption('x', "tail");
        final CmdLineParser.Option countOption = parser.addIntegerOption('c', "count");
        final CmdLineParser.Option rateOption = parser.addIntegerOption('r', "rate");
        final CmdLineParser.Option recordTimesOption = parser.addBooleanOption('w', "time");
        final CmdLineParser.Option affinityOption = parser.addStringOption('j', "affinity");
        final CmdLineParser.Option helpOption = parser.addBooleanOption('h', "help");
        try {
            parser.parse(args);
            if (!((Boolean)parser.getOptionValue(helpOption, false))) {
                final String affinityStr = (String)parser.getOptionValue(affinityOption , null);
                if (affinityStr != null) {
                    System.setProperty(UtlConstants.THREAD_CPUENABLEAFFINITYMASKS_PROPNAME, "true");
                    UtlThread.setCPUAffinityMask(UtlThread.parseAffinityMask(affinityStr));
                }
                new PacketLogger((String)parser.getOptionValue(logLocationOption, "."), 
                                 (Integer)parser.getOptionValue(initialLogLengthOption, 1),
                                 (Boolean)parser.getOptionValue(zeroOutInitialOption, false),
                                 (Integer)parser.getOptionValue(pageSizeOption, 4096),
                                 (Integer)parser.getOptionValue(readBufferSizeOption, 8192),
                                 (Integer)parser.getOptionValue(writeBufferSizeOption, 8192),
                                 (Boolean)parser.getOptionValue(flushUsingMappedMemoryOption, false),
                                 (Boolean)parser.getOptionValue(flushDirectFromPacketOption, false)).run((Integer)parser.getOptionValue(countOption, 10000000),
                                                                                                         (Integer)parser.getOptionValue(rateOption, -1),
                                                                                                         (Boolean)parser.getOptionValue(syncOption, false),
                                                                                                         (Boolean)parser.getOptionValue(supportTailingOption, false),
                                                                                                         (Boolean)parser.getOptionValue(tailOption, false),
                                                                                                         (Boolean)parser.getOptionValue(populateStorePacketMetadataOption, false),
                                                                                                         (Integer)parser.getOptionValue(flushAfterOption, 0),
                                                                                                         (Boolean)parser.getOptionValue(readUsingMappedMemoryOption, false),
                                                                                                         (Boolean)parser.getOptionValue(usePacketBufferReceiverOption, false),
                                                                                                         (Boolean)parser.getOptionValue(recordTimesOption, false));
            }
            else {
                printUsage();
            }
        }
        catch (CmdLineParser.OptionException e) {
            System.err.println(e.getMessage());
            printUsage();
        }
    }
}
