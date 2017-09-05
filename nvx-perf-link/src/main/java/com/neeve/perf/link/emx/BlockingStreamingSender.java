/**
 * Copyright (c) 2015 Neeve Research, LLC. All Rights Reserved.
 * Confidential and proprietary information of Neeve Research, LLC.
 * Copyright Version 1.0
 */
package com.neeve.perf.link.emx;

import java.nio.ByteBuffer;

import com.neeve.emx.EmxNwLnkConnector;
import com.neeve.emx.EmxNwLnk;
import com.neeve.tools.interactive.commands.AnnotatedCommand;
import com.neeve.perf.common.SystemProperties;

@AnnotatedCommand.Command(keywords = "BlockingStreamingSender", description = "A blocking sender to test streaming performance using EMX links")
public class BlockingStreamingSender extends AnnotatedCommand {
    @Option(shortForm = 'd', longForm = "descriptor", required = true, description = "The connection descriptor to use e.g. tcp://192.168.1.7:12000&localifaddr=192.168.1.8&localport=12000&tcpnodelay=true")
    String descriptor;

    @Option(shortForm = 's', longForm = "serializedMessageSize", defaultValue = "256", required = true, description = "The size of serialized message")
    int serializedMessageSize;

    @Option(shortForm = 'b', longForm = "writeBufferSize", defaultValue = "8192", required = true, description = "The size of the write buffer size")
    int bufferSize;

    @Option(shortForm = 'c', longForm = "count", defaultValue = "10000000", description = "The number of packets to send")
    long count;

    public void execute() throws Exception {
        SystemProperties.dump();
        final int messagesPerBuffer = (bufferSize / serializedMessageSize) + 1;
        final ByteBuffer[] buffers = new ByteBuffer[] {ByteBuffer.allocateDirect(serializedMessageSize * messagesPerBuffer)};
        final EmxNwLnkConnector connector = EmxNwLnkConnector.create(descriptor);
        final EmxNwLnk link = connector.connect();
        link.configureBlockingWrite(true);
        final long start = System.currentTimeMillis();
        int numSent = 0;
        int deltaNumSent = 0;
        long deltaStart = start;
        while (numSent < count) {
            buffers[0].clear();
            link.write(buffers, 1);
            numSent += messagesPerBuffer;
            deltaNumSent += messagesPerBuffer; 
            final long now = System.currentTimeMillis();
            if (now - deltaStart >= 1000l) {
                final long deltaRate = (deltaNumSent * 1000l) / (now - deltaStart);
                final long overallRate = (numSent * 1000l) / (now - start);
                System.out.println("RATE [" + deltaRate + "," + overallRate + "]");
                deltaStart = now;
                deltaNumSent = 0;
            }
        }
        link.close();
    }

    public static void main(String args[]) throws Exception {
        try {
            BlockingStreamingSender sender = new BlockingStreamingSender();
            sender.run(args);
        }
        catch (Exception e) {
            System.out.println("Received exception during benchmark run - " + e);
        }
    }
}
