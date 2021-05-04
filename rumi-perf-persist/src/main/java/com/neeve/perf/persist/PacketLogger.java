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

import jargs.gnu.CmdLineParser;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import com.neeve.pkt.PktFactory;
import com.neeve.pkt.PktPacket;
import com.neeve.pkt.types.PktBodyTypesBase;
import com.neeve.pkt.types.PktBodyData;
import com.neeve.pkt.log.PktRecoveryLog;

final public class PacketLogger {
    final private PktRecoveryLog _log;

    PacketLogger(final int initialLogLength,
                 final boolean zeroOutInitial,
                 final int pageSize,
                 final int readBufferSize,
                 final int writeBufferSize,
                 final boolean flushUsingMappedMemory,
                 final boolean flushDirectFromPacket) throws Exception {
        // create log
        System.out.println("Creating log...");
        long ts = System.nanoTime();
        _log = PktRecoveryLog.create(".", "perf.log")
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

    final private PktPacket createPacket(final int size, final boolean activateODSSubheader) {
        final PktPacket packet = PktFactory.getInstance().createPacket(PktBodyTypesBase.DATA);
        ((PktBodyData)packet.getBody()).setBufferLength(size);
        if (activateODSSubheader) {
            packet.getHeader().activateODSSubheader(false); 
        }
        return packet;
    }

    final private void write(final int count,
                             final int rate,
                             final int size,
                             final boolean sync,
                             final boolean supportTailing,
                             final boolean activateODSSubheader,
                             final int flushAfter,
                             final boolean recordWriteTimes,
                             final long nanoTimeOverhead) {
        System.out.println("Writing...");
        final int[] createTimes = recordWriteTimes ? new int[count] : null;
        final int[] writeTimes = recordWriteTimes ? new int[count] : null;
        final int[] flushTimes = recordWriteTimes ? new int[count] : null;
        final int[] disposeTimes = recordWriteTimes ? new int[count] : null;
        final int[] totalTimes = recordWriteTimes ? new int[count] : null;
        try {
            int i = 0;
            final long start = System.nanoTime();
            long istart = start;
            int di = 0;
            final long nanosPerMsg = rate > 0 ? (1000000000l / rate) : 0;
            long next = start + nanosPerMsg;
            boolean warmUpCompleted = false;
            int postWarmUpCount = 0;
            long postWarmUpStart = 0;
            long numToFlush = flushAfter <= 0 ? Long.MAX_VALUE : flushAfter;
            int numFlushes = 0;
            while (i < count) {
                final long current = System.nanoTime();
                if (current >= next) {
                    long t0 = recordWriteTimes ? System.nanoTime() : 0l;
                    final PktPacket packet = createPacket(size, activateODSSubheader);
                    if (recordWriteTimes) createTimes[i] = (int)(System.nanoTime() - t0 - nanoTimeOverhead);
                    long t1 = recordWriteTimes ? System.nanoTime() : 0l;
                    _log.write(packet, sync ? PktRecoveryLog.FLG_SYNC : 0);
                    if (recordWriteTimes) writeTimes[i] = (int)(System.nanoTime() - t1 - nanoTimeOverhead);
                    if (--numToFlush == 0) {
                        t1 = recordWriteTimes ? System.nanoTime() : 0l;
                        _log.flush(sync ? PktRecoveryLog.FLG_SYNC : 0);
                        if (recordWriteTimes) flushTimes[i] = (int)(System.nanoTime() - t1 - nanoTimeOverhead);
                        numFlushes++;
                        numToFlush = flushAfter;
                    }
                    t1 = recordWriteTimes ? System.nanoTime() : 0l;
                    packet.dispose();
                    if (recordWriteTimes) disposeTimes[i] = (int)(System.nanoTime() - t1 - nanoTimeOverhead);
                    if (recordWriteTimes) totalTimes[i] = (int)(System.nanoTime() - t0 - ((numToFlush == flushAfter) ? 5 : 4) * nanoTimeOverhead);
                    next += nanosPerMsg;
                    di++;
                    i++;
                    if (warmUpCompleted) {
                        postWarmUpCount++;
                    }
                }
                if (!warmUpCompleted && current - start > 5000000000L) { // 5 second warmup
                    System.out.println("Warm up complete.");
                    postWarmUpStart = current;
                    warmUpCompleted = true;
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
            final int overallRate = (int)((postWarmUpCount * 1000000000L) / (current - postWarmUpStart));
            System.out.println("Done (Written=" + i + " [Post Warmup=" + postWarmUpCount + "] Rate=" + overallRate + ")");
            if (recordWriteTimes) {
                try {
                    // packet create times
                    System.out.println("Writing packet create times...");
                    FileOutputStream fos = new FileOutputStream(new File("createtimes.bin"));
                    DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(fos, 8192));
                    for (int k = 0; k < count; k++) {
                        dos.writeInt(k);
                        dos.writeInt(createTimes[k]);
                    }
                    dos.flush();
                    dos.close();

                    // write times
                    System.out.println("Writing write times...");
                    fos = new FileOutputStream(new File("writetimes.bin"));
                    dos = new DataOutputStream(new BufferedOutputStream(fos, 8192));
                    for (int k = 0; k < count; k++) {
                        dos.writeInt(k);
                        dos.writeInt(writeTimes[k]);
                    }
                    dos.flush();
                    dos.close();

                    // flush times
                    if (numFlushes > 0) {
                        System.out.println("Writing flush times...");
                        fos = new FileOutputStream(new File("flushtimes.bin"));
                        dos = new DataOutputStream(new BufferedOutputStream(fos, 8192));
                        for (int k = 0; k < numFlushes; k++) {
                            dos.writeInt(k);
                            dos.writeInt(flushTimes[k]);
                        }
                        dos.flush();
                        dos.close();
                    }

                    // packet dispose times
                    System.out.println("Writing packet dispose times...");
                    fos = new FileOutputStream(new File("disposetimes.bin"));
                    dos = new DataOutputStream(new BufferedOutputStream(fos, 8192));
                    for (int k = 0; k < count; k++) {
                        dos.writeInt(k);
                        dos.writeInt(disposeTimes[k]);
                    }
                    dos.flush();
                    dos.close();

                    // total times
                    System.out.println("Total times...");
                    fos = new FileOutputStream(new File("totaltimes.bin"));
                    dos = new DataOutputStream(new BufferedOutputStream(fos, 8192));
                    for (int k = 0; k < count; k++) {
                        dos.writeInt(k);
                        dos.writeInt(totalTimes[k]);
                    }
                    dos.flush();
                    dos.close();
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

    final private void read(final int count) {
        System.out.println("Reading..."); 
        try {
            long ts = System.nanoTime();
            final PktRecoveryLog.Reader reader = _log.createReader();
            System.out.println("Created reader in " + (((System.nanoTime() - ts)) / 1000l) + " us");

            int i = 0;
            int di = 0;
            final long start = System.nanoTime();
            long istart = start;
            boolean warmUpCompleted = false;
            int postWarmUpCount = 0;
            long postWarmUpStart = 0;
            PktPacket packet;
            for (int j = 0; j < count ; j++) {
                if ((packet = reader.next()) != null) {
                    packet.dispose();
                    di++;
                    i++;
                    if (warmUpCompleted) {
                        postWarmUpCount++;
                    }
                    final long current = System.nanoTime();
                    if (!warmUpCompleted && current - start > 5000000000L) { // 5 second warmup
                        System.out.println("Warm up complete.");
                        postWarmUpStart = current;
                        warmUpCompleted = true;
                    }
                    if (current - istart > 1000000000L) { // every 1 second
                        final int effectiveRate = (int)((di * 1000000000L) / (current - istart));
                        System.out.println("Read=" + i + " Rate=" + effectiveRate);
                        istart = current;
                        di = 0;
                    }
                }
            }
            final long current = System.nanoTime();
            final int overallRate = (int)((postWarmUpCount * 1000000000L) / (current - postWarmUpStart));
            System.out.println("Done (Read=" + i + " [Post Warmup=" + postWarmUpCount + "] Rate=" + overallRate + ")");
        }
        catch (Exception e) {
            System.out.println("Failure [" + e.toString() + "]...");
            e.printStackTrace();
        }
    }

    final private void run(final int count,
                           final int rate,
                           final int size,
                           final boolean sync,
                           boolean supportTailing,
                           final boolean tail,
                           final boolean activateODSSubheader,
                           final int flushAfter,
                           final boolean recordWriteTimes) {
        // dump run parameters
        if (tail) {
            supportTailing = true;
        }
        System.out.println(""); 
        System.out.println("*** Run Parameters");
        System.out.println("*** ...count=" + count);
        System.out.println("*** ...rate=" + rate);
        System.out.println("*** ...size=" + size);
        System.out.println("*** ...sync=" + sync);
        System.out.println("*** ...supportTailing=" + supportTailing);
        System.out.println("*** ...tail=" + tail);
        System.out.println("*** ...activateODSSubheader=" + activateODSSubheader);
        System.out.println("*** ...flushAfter=" + flushAfter + " (0=disabled)");
        System.out.println("*** ...recordWriteTimes=" + recordWriteTimes);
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
                        read(count);
                    }
                }.start();
            }

            // write
            write(count, rate, size, sync, supportTailing, activateODSSubheader, flushAfter, recordWriteTimes, nanoTimeOverhead);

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
                read(count); 
            }
        }
        finally {
            _log.close();
        }
    }

    private static void printUsage() {
        System.err.println("Usage PacketLogger");
        System.err.println("  [{-i, --initialLogLength} the preallocated length of the log]");
        System.err.println("    Specifies the preallocated length (in gigabytes) of the log (default=1)");
        System.err.println("  [{-z, --zeroOutInitial} zeroes out the preallocated length. only applies if --initialLength is specified and > 0]");
        System.err.println("    Specifies whether to zero out the preallocated length of the log (default=false)");
        System.err.println("  [{-m, --flushUsingMappedMemory} whether to flush using a memory mapped region of the log");
        System.err.println("    Specifies whether to use a memory mapped region of the log to perform flush operations (default=false)");
        System.err.println("  [{-d, --flushDirectFromPacket} whether to flush directly from packet or not");
        System.err.println("    Specifies whether to flush directly from packet to the file (default=false)");
        System.err.println("  [{-a, --writeBufferSize} specifies the log auto flush size]");
        System.err.println("    Specifies (in bytes) the threshold on in-memory cached log entries that trigger automatic flushes (default=8192)");
        System.err.println("  [{-p, --pageSize} specifies the disk subsystem page size]");
        System.err.println("    Specifies (in bytes) the page size to use when reading/writing from/to disk (default=8192)");
        System.err.println("  [{-f, --flushAfter} number of writes to flush after]");
        System.err.println("    Number of writes to flush after (default=0 i.e. no explicit flush)");
        System.err.println("  [{-d, --activateODSSubheader} active ODS subheader in packets being written]");
        System.err.println("    Activates ODS subheader in packets being written (default=false)");
        System.err.println("  [{-t, --supportTailing} run in mode that supports tailing]");
        System.err.println("    Run in mode that supports tailing (default=false)");
        System.err.println("  [{-x, --tail} run in tail mode]");
        System.err.println("    Run in tail mode i.e. concurrent read write. This option implicitly switches on --supportTailing (default=false)");
        System.err.println("  [{-c, --count} number of packets to write]");
        System.err.println("    Number of packets to write (default=10,000,000)");
        System.err.println("  [{-r, --rate} packet write rate]");
        System.err.println("    Rate at which to write packets (default=-1 (unlimited))");
        System.err.println("  [{-s, --size} size of packet to write]");
        System.err.println("    Size of packet to write (default=256)");
        System.err.println("  [{-y, --sync} sync during flush]");
        System.err.println("    Sync when flushing (default=false)");
        System.err.println("  [{-w, --wtime} record write times");
        System.err.println("    Records how long it takes to write each packet to the log (default=false)");
        System.err.println("  [{-h, --help} print this help string]");
    }

    // entry point
    final public static void main(final String[] args) throws Exception {
        final CmdLineParser parser = new CmdLineParser();
        final CmdLineParser.Option initialLogLengthOption = parser.addIntegerOption('i', "initialLogLength");
        final CmdLineParser.Option zeroOutInitialOption = parser.addBooleanOption('z', "zeroOutInitial");
        final CmdLineParser.Option flushUsingMappedMemoryOption = parser.addBooleanOption('m', "flushUsingMappedMemory");
        final CmdLineParser.Option flushDirectFromPacketOption = parser.addBooleanOption('e', "flushDirectFromPacket");
        final CmdLineParser.Option readBufferSizeOption = parser.addIntegerOption('b', "readBufferSize");
        final CmdLineParser.Option writeBufferSizeOption = parser.addIntegerOption('a', "writeBufferSize");
        final CmdLineParser.Option pageSizeOption = parser.addIntegerOption('p', "pageSize");
        final CmdLineParser.Option flushAfterOption = parser.addIntegerOption('f', "flushAfter");
        final CmdLineParser.Option activateODSSubheaderOption = parser.addBooleanOption('d', "activateODSSubheader");
        final CmdLineParser.Option supportTailingOption = parser.addBooleanOption('t', "supportTailing");
        final CmdLineParser.Option tailOption = parser.addBooleanOption('x', "tail");
        final CmdLineParser.Option countOption = parser.addIntegerOption('c', "count");
        final CmdLineParser.Option rateOption = parser.addIntegerOption('r', "rate");
        final CmdLineParser.Option sizeOption = parser.addIntegerOption('s', "size");
        final CmdLineParser.Option syncOption = parser.addBooleanOption('y', "sync");
        final CmdLineParser.Option recordWriteTimesOption = parser.addBooleanOption('w', "wtime");
        final CmdLineParser.Option helpOption = parser.addBooleanOption('h', "help");
        try {
            parser.parse(args);
            if (!((Boolean)parser.getOptionValue(helpOption, false))) {
                new PacketLogger((Integer)parser.getOptionValue(initialLogLengthOption, 1),
                                 (Boolean)parser.getOptionValue(zeroOutInitialOption, false),
                                 (Integer)parser.getOptionValue(pageSizeOption, 4096),
                                 (Integer)parser.getOptionValue(readBufferSizeOption, 8192),
                                 (Integer)parser.getOptionValue(writeBufferSizeOption, 8192),
                                 (Boolean)parser.getOptionValue(flushUsingMappedMemoryOption, false),
                                 (Boolean)parser.getOptionValue(flushDirectFromPacketOption, false)).run((Integer)parser.getOptionValue(countOption, 10000000),
                                                                                                         (Integer)parser.getOptionValue(rateOption, -1),
                                                                                                         (Integer)parser.getOptionValue(sizeOption, 256),
                                                                                                         (Boolean)parser.getOptionValue(syncOption, false),
                                                                                                         (Boolean)parser.getOptionValue(supportTailingOption, false),
                                                                                                         (Boolean)parser.getOptionValue(tailOption, false),
                                                                                                         (Boolean)parser.getOptionValue(activateODSSubheaderOption, false),
                                                                                                         (Integer)parser.getOptionValue(flushAfterOption, 0),
                                                                                                         (Boolean)parser.getOptionValue(recordWriteTimesOption, false));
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
