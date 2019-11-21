/**
 * Copyright (c) 2015 Neeve Research, LLC. All Rights Reserved.
 * Confidential and proprietary information of Neeve Research, LLC.
 * Copyright Version 1.0
 */
package com.neeve.perf.link.link;

import com.neeve.util.*;
import com.neeve.stats.*;
import com.neeve.pkt.*;
import com.neeve.pkt.types.*;
import com.neeve.link.*;

/**
 * Implements the default packet manager - creates a single data packet that
 * is repeatedly sent and does ot post receive processing.
 */
final public class DefaultPacketManager implements IPacketManager {
    /*
     * Private scope members
     */
    final private StringBuilder sb = new StringBuilder();
    private PktPacket packet;
    private int dataSize = 128;
    private boolean same = false; // use same packet over and over
    private long last;

    /*
     * Create a new packet
     */
    final PktPacket createPacket() {
        final PktPacket packet = PktFactory.getInstance().createPacket(PktBodyTypesBase.DATA);
        final PktBodyData body = (PktBodyData)packet.getBody();
        body.setBufferLength(dataSize);
        body.getBuffer().putLong(0, UtlTime.now());
        return packet;
    }

    /**
     * Implementation of {@link IPacketManager#setProperty}
     */
    final public void setProperty(final String name, final String value) {
        if (name.equals("size")) {
            dataSize = Math.max(Integer.parseInt(value), 8); // to accomodate the timestamp
        }
        else if (name.equals("same")) {
            same = Boolean.parseBoolean(value);
        }
    }

    /**
     * Implementation of {@link IPacketManager#getPacketForSend}
     */
    final public PktPacket getPacketForSend() {
        if (same) {
            if (packet == null) {
                packet = createPacket();
                packet.acquire(); // to prevent it being released to the pool
            }
            return packet;
        }
        else {
            return createPacket();
        }
    }

    /**
     * Implementation of {@link IPacketManager#onReceive}
     */
    final public boolean onReceive(final PktPacket packet) {
        return false;
    }

    /**
     * Implementation of {@link IPacketManager#onMessageReceive}
     */
    final public void onMessageReceive(final ILnkMessage message) {
        throw new InternalError("default packet manager received a message!");
    }
}
