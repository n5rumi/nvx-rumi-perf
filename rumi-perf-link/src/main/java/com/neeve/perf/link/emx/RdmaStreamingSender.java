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
 * with the License. You may obtain a copy of the License at:
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.neeve.perf.link.emx;

import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.text.DecimalFormat;

import com.neeve.emx.EmxFactory;
import com.neeve.emx.IEmxNwLnkClientEndpoint;
import com.neeve.emx.IEmxNwLnkPeerEndpoint;
import com.neeve.io.IOBuffer;
import com.neeve.perf.common.SystemProperties;
import com.neeve.tools.interactive.commands.AnnotatedCommand;
import com.neeve.util.UtlConstants;
import com.neeve.util.UtlThread;
import com.neeve.util.UtlTime;

@AnnotatedCommand
.Command(keywords = "RdmaStreamingSender", description = "A blocking sender to test RDMA streaming sends")
public class RdmaStreamingSender extends AnnotatedCommand {
    @Option(shortForm = 'd', longForm = "descriptor", required = true, description = "The connection descriptor to use e.g. rdma://192.168.1.7:12000")
    private String _descriptor;

    @Option(shortForm = 'm', longForm = "messageSize", defaultValue = "256", required = true, description = "The size of the message to stream")
    private int _messageSize;

    @Option(shortForm = 't', longForm = "testCount", defaultValue = "100000000", description = "The test count")
    private int _testCount;

    @Option(shortForm = 'r', longForm = "rate", defaultValue = "1000000", description = "The send rate")
    private int _rate;

    @Option(shortForm = 'c', longForm = "cpuAffinityMask", description = "which CPU(s) to affinitize the sending thread to")
    private String _cpuAffinityMask;

    @Option(shortForm = 'o', longForm = "oneWayLatency", description = "whether to calculate one-way latency values")
    private boolean _oneWay;

    @Option(shortForm = 'f', longForm = "writeToFile", description = "whether to write latency values to a file")
    private boolean _writeToFile;

    final private static int val(long arr, int idx) {
        //System.out.println("val:" + idx);
        return IOBuffer.getInt(arr, idx*4);
    }

    final private static void swap(long arr, int a, int b) {
        //System.out.println("swap:" + a + "," + b);
        int t = val(arr, a);
        IOBuffer.putInt(arr, a*4, val(arr, b));
        IOBuffer.putInt(arr, b*4, t);
    }

    /*
     *  Calculate percentile
     *  
     *  This Quickselect routine is based on the algorithm described in
     *  "Numerical recipes in C", Second Edition,
     *  Cambridge University Press, 1992, Section 8.5, ISBN 0-521-43108-5
     *  This code by Nicolas Devillard - 1998. Public domain.
     */
    final private static int percentile(long arr , int n, double rank) {
        //System.out.println("percentile: " + n + ", " + rank);

        int low, high;
        int percentile_idx;
        int middle, ll, hh;

        low = 0; 
        high = n - 1; 
        percentile_idx = (int)(high * (rank / 100.0));

        for (;;) {
            if (high <= low) { /* One element only */
                return val(arr, percentile_idx);
            }

            if (high == low + 1) {  /* Two elements only */
                if (val(arr, low) > val(arr, high)) {
                    swap(arr, low, high);
                }
                return val(arr, percentile_idx);
            }

            /* Find median of low, middle and high items; swap into position low */
            middle = (low + high) / 2;
            if (val(arr, middle) > val(arr, high)) {swap(arr, middle, high); }
            if (val(arr, low) > val(arr, high))    {swap(arr, low, high); }
            if (val(arr, middle) > val(arr, low))  {swap(arr, middle, low); }

            /* Swap low item (now in position middle) into position (low+1) */
            swap(arr, middle, low + 1);

            /* Nibble from each end towards middle, swapping items when stuck */
            ll = low + 1;
            hh = high;
            for (;;) {
                do ll++; while (val(arr, low) > val(arr, ll));
                do hh--; while (val(arr, hh) > val(arr, low));
                if (hh < ll) {
                    break;
                }
                swap(arr, ll, hh);
            }

            /* Swap middle item (in position 'low') back into correct position */
            swap(arr, low, hh);

            /* Re-set active partition */
            if (hh <= percentile_idx) {
                low = ll;
            }
            if (hh >= percentile_idx) {
                high = hh - 1;
            }
        }
    }

    final private void printHeader() {
        System.out.println("+-------------------------------------------------------------------------------------------------------------------------------+");
        System.out.println("|              |                                          latency (nsec)                                                        |");
        System.out.println("+--------------+--------+--------+--------+--------+----------+-----------+------------+-------------+--------+--------+--------+");
        System.out.println("| # iterations | 50%ile | 75%ile | 90%ile | 99%ile | 99.9%ile | 99.99%ile | 99.999%ile | 99.9999%ile |   max  | avg(d) | avg(o) |");
        System.out.println("+--------------+--------+--------+--------+--------+----------+-----------+------------+-------------+--------+--------+--------+");
    }

    final private static void process(final IOBuffer fileBuffer,
                                      final long latencies, 
                                      final long dtotal, 
                                      final long total, 
                                      final int dcount, 
                                      final int count,
                                      final int max) throws Exception {
        System.out.format("%14d %8d %8d %8d %8d %10d %11d %12d %13d %8d %8.2f %8.2f\n", 
                           dcount, 
                           percentile(latencies, dcount, 50.0), 
                           percentile(latencies, dcount, 75.0), 
                           percentile(latencies, dcount, 90.0), 
                           percentile(latencies, dcount, 99.0), 
                           percentile(latencies, dcount, 99.9), 
                           percentile(latencies, dcount, 99.99), 
                           percentile(latencies, dcount, 99.999), 
                           percentile(latencies, dcount, 99.9999),
                           max, 
                           ((double)dtotal)/dcount, 
                           ((double)total)/count);
        if (fileBuffer != null) IOBuffer.copy(latencies, 0, fileBuffer.getNativeAddress(), (count - dcount) * 4, dcount * 4);
    }

    @Override
    final public void execute() throws Exception {
        // affinitize to CPU
        if (_cpuAffinityMask != null) {
            System.out.println("[RdmaStreamingSender] Affinitizing thread to CPU " + _cpuAffinityMask);
            UtlThread.setCPUAffinityMask(UtlThread.parseAffinityMask(_cpuAffinityMask));
        }

        // dump config props
        SystemProperties.dump();

        // dump test parameters
        DecimalFormat dfmt = new DecimalFormat("#,###");
        System.out.println("[RdmaStreamingSender] Message size:" + _messageSize);
        System.out.println("[RdmaStreamingSender] Test count:" + dfmt.format(_testCount));

        // establish connection
        System.out.println("[RdmaStreamingSender] Establishing link...");
        final IEmxNwLnkClientEndpoint cep = EmxFactory.getInstance().createNwLnkClientEndpoint(EmxFactory.EmxImpl.UCX, _descriptor, null);
        final IEmxNwLnkPeerEndpoint pep = cep.connect();

        // create the message write buffer
        System.out.println("[RdmaStreamingSender] Creating write buffer...");
        final IOBuffer writeBuffer = IOBuffer.create(_messageSize);

        // open latencies file
        final RandomAccessFile file = _writeToFile ? new RandomAccessFile("latencies.send.bin", "rw") : null;
        final IOBuffer fileBuffer;
        if (file != null) {
            file.setLength(0);
            file.setLength(_testCount * 4);
            fileBuffer = IOBuffer.wrap(file.getChannel().map(FileChannel.MapMode.READ_WRITE, 0, file.length()));
        }
        else {
            fileBuffer = null;
        }

        // allocate the latency buffer
        System.out.println("[RdmaStreamingSender] Creating latency buffer...");
        final long latencies = IOBuffer.allocateMemoryBlock(_rate * 4, true);

        // calculate nanoTime overhead
        System.out.println("[RdmaStreamingSender] Calculating nanoTime overhead...");
        long nanoTimeOverhead = 0l;
        long start = UtlTime.now();
        for (int i = 0; i < 100000000l; i++) {
            UtlTime.now();
        }
        nanoTimeOverhead = (UtlTime.now() - start) / 100000000l;
        System.out.println("[RdmaStreamingSender] ..." + nanoTimeOverhead + "ns");

        // run test
        int i = 0;
        long ts1, ts2;
        System.out.println("[RdmaStreamingSender] Running test (" + _testCount + " messages)...");
        printHeader();
        start = UtlTime.now();
        long dstart = start;
        final long nanosPerMsg = _rate > 0 ? (1000000000l / _rate) : 0;
        long next = start + nanosPerMsg;
        long dtotal = 0l;
        long total = 0l;
        int max = 0;
        int di = 0;
        while (i < _testCount) {
            ts1 = UtlTime.now();
            if (ts1 >= next) {
                pep.write(writeBuffer, 0, writeBuffer.getLength());
                ts2 = UtlTime.now();
                int latency = (int)(ts2 - ts1 - nanoTimeOverhead);
                if (_oneWay) latency /= 2;
                if (latency > max) max = latency;
                IOBuffer.putInt(latencies, di*4, latency);
                total += latency;
                dtotal += latency;
                next += nanosPerMsg;
                i++;
                di++;
                if (di == _rate || (ts2 - dstart) >= 1000000000l) {
                    process(fileBuffer, latencies, dtotal, total, di, i, max);
                    dstart = UtlTime.now();
                    dtotal = 0l;
                    di = 0;
                    max = 0;
                }
            }
        }
        if (di > 0) {
            process(fileBuffer, latencies, dtotal, total, di, i, max);
        }

        // free latencies memory
        IOBuffer.freeMemoryBlock(latencies, _rate * 4);

        // done
        if (file != null) {
            fileBuffer.dispose();
            file.close();
            System.out.println("[RdmaStreamingSender] Test complete (run rumi-reporter on latencies.send.bin to calculate latency stats).");
        }
        else {
            System.out.println("[RdmaStreamingSender] Test complete.");
        }
    }

    public static void main(String args[]) throws Exception {
        try {
            System.setProperty(UtlConstants.THREAD_CPUENABLEAFFINITYMASKS_PROPNAME, "true");
            RdmaStreamingSender sender = new RdmaStreamingSender();
            sender.run(args);
        }
        catch (Exception e) {
            System.out.println("[RdmaStreamingSender] Received exception during benchmark run - " + e);
        }
    }
}
