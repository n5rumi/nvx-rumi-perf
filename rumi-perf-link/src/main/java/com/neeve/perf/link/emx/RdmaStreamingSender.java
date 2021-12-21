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

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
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

@AnnotatedCommand.Command(keywords = "RdmaStreamingSender", description = "A blocking sender to test streaming Rdma sends")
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

    final private void write(int[] buffer_) throws IOException {
        System.out.print("..[RdmaStreamingSender] preparing data for write...");
        ByteBuffer buff = ByteBuffer.allocate(Math.multiplyExact(buffer_.length, 4));
        IntBuffer intBuff = buff.asIntBuffer();
        intBuff.put(buffer_);
        buff.position(0);
        System.out.print("done.\n..[RdmaStreamingSender] writing: " + buff.limit() + "..");
        BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(new File("latencies.bin")));
        DataOutputStream dos = new DataOutputStream(bos);
        dos.write(buff.array(), 0, buff.limit());
        dos.flush();
        dos.close();
        bos.flush();
        bos.close();
        System.out.println("done.");
    }

    @Override
    final public void execute() throws Exception {
        // affinitize to CPU
        if (_cpuAffinityMask != null) {
            System.out.println("[RdmaStreamingSender] - thread-affinity:" + _cpuAffinityMask);
            UtlThread.setCPUAffinityMask(UtlThread.parseAffinityMask(_cpuAffinityMask));
        }

        // dump config props
        SystemProperties.dump();

        // dump test parameters
        DecimalFormat dfmt = new DecimalFormat("#,###");
        System.out.println("[RdmaStreamingSender] - message size:" + _messageSize);
        System.out.println("[RdmaStreamingSender] - test count:" + dfmt.format(_testCount));

        // establish connection
        System.out.println("[RdmaStreamingSender] Establishing link...");
        final IEmxNwLnkClientEndpoint cep = EmxFactory.getInstance().createNwLnkClientEndpoint(EmxFactory.EmxImpl.UCX, _descriptor, null);
        final IEmxNwLnkPeerEndpoint pep = cep.connect();

        // create the message write buffer
        System.out.println("[RdmaStreamingSender] Creating write buffer...");
        final IOBuffer writeBuffer = IOBuffer.create(_messageSize);

        // allocate the latency recordeer
        System.out.println("[RdmaStreamingSender] Creating latency recorder...");
        int[] latencies = new int[_testCount * 2];
        int latencyIdx = 0;

        // calculate nanoTime overhead
        System.out.println("[RdmaStreamingSender] Calculating nanoTime overhead...");
        long nanoTimeOverhead = 0l;
        long start = UtlTime.now();
        for (int i = 0; i < 100000000l; i++) {
            UtlTime.now();
        }
        nanoTimeOverhead = (UtlTime.now() - start) / 100000000l;
        System.out.println("[RdmaStreamingSender] nano-overhead:" + nanoTimeOverhead + "ns");

        // run test
        int i = 0;
        long ts1, ts2;
        System.out.println("[RdmaStreamingSender] Running test (" + _testCount + " messages)...");
        start = UtlTime.now();
        final long nanosPerMsg = _rate > 0 ? (1000000000l / _rate) : 0;
        long next = start + nanosPerMsg;
        while (i < _testCount) {
            ts1 = UtlTime.now();
            if (ts1 >= next) {
                pep.write(writeBuffer, 0, writeBuffer.getLength());
                ts2 = UtlTime.now();
                latencies[latencyIdx++] = i;
                latencies[latencyIdx++] = (int)(ts2 - ts1 - nanoTimeOverhead);
                next += nanosPerMsg;
                i++;
            }
        }
        System.out.println("[RdmaStreamingSender] Test complete.");

        // write latencies
        System.out.println("[RdmaStreamingSender] Writing latency files...");
        write(latencies);

        // done
        System.out.println("[RdmaStreamingSender] Test complete.");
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
