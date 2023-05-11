/**
 * Copyright 2022 N5 Technologies, Inc
 *
 * This product includes software developed at N5 Technologies, Inc
 * (http://www.n5corp.com/) as well as software licenced to N5 Technologies,
 * Inc under one or more contributor license agreements. See the NOTICE
 * file distributed with this work for additional information regarding
 * copyright ownership.
 *
 * N5 Technologies licenses this file to you under the Apache License,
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
package com.neeve.perf.link;

import com.neeve.emx.EmxFactory;
import com.neeve.emx.IEmxNwLnkServerEndpoint;
import com.neeve.emx.IEmxNwLnkPeerEndpoint;
import com.neeve.io.IOBuffer;
import com.neeve.perf.common.SystemProperties;
import com.neeve.tools.interactive.commands.AnnotatedCommand;
import com.neeve.util.UtlConstants;
import com.neeve.util.UtlThread;

@AnnotatedCommand.Command(keywords = "RdmaStreamingReceiver", description = "A blocking receiver to test RDMA streaming performance")
public class RdmaStreamingReceiver extends AnnotatedCommand implements IEmxNwLnkPeerEndpoint.IDataReceiver {
    @Option(shortForm = 'd', longForm = "descriptor", required = true, description = "The connection descriptor to use e.g. rdma://192.168.1.7:12000")
    private String _descriptor;

    @Option(shortForm = 'c', longForm = "cpuAffinityMask", description = "which CPU(s) to affinitize the sending thread to")
    private String _cpuAffinityMask;

    private IOBuffer readBuffer = IOBuffer.create(1024);

    @Override
    final public void execute() throws Exception {
        // affinitize to CPU
        if (_cpuAffinityMask != null) {
            System.out.println("[RdmaStreamingReceiver] Affinitizing thread to CPU " + _cpuAffinityMask);
            UtlThread.setCPUAffinityMask(UtlThread.parseAffinityMask(_cpuAffinityMask));
        }

        // dump system props
        SystemProperties.dump();

        // accept connection
        System.out.println("[RdmaStreamingReceiver] Accepting link...");
        final IEmxNwLnkServerEndpoint sep = EmxFactory.getInstance().createNwLnkServerEndpoint(EmxFactory.EmxImpl.UCX, _descriptor, null);
        final IEmxNwLnkPeerEndpoint pep = sep.accept();

        // receive
        while (true) {
            pep.read(this);
        }
    }

    @Override
    final public void onData(final long addr, final int offset, final int length) {
        (readBuffer = IOBuffer.ensureCapacity(readBuffer, length, true)).putFrom(0, addr, offset, length);
    }

    public static void main(String args[]) throws Exception {
        try {
            System.setProperty(UtlConstants.THREAD_CPUENABLEAFFINITYMASKS_PROPNAME, "true");
            RdmaStreamingReceiver receiver = new RdmaStreamingReceiver();
            receiver.run(args);
        }
        catch (Exception e) {
            System.out.println("[RdmaStreamingReceiver] Received exception during benchmark run - " + e);
        }
    }
}
