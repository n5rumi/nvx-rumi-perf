/**
 * Copyright (c) 2015 Neeve Research, LLC. All Rights Reserved.
 * Confidential and proprietary information of Neeve Research, LLC.
 * Copyright Version 1.0
 */
package com.neeve.perf.link.link;

import com.neeve.link.ILnkMessage;
import com.neeve.pkt.PktPacket;

/**
 * Defines the packet generator. A packet generator is used by the link 
 * performance tools to do pre-send and post-receive operations.
 */
public interface IPacketManager {
    /**
     * Set an operating  property
     */
    public void setProperty(final String name, final String value);

    /**
     * Get a packet to send.
     */
    public PktPacket getPacketForSend() throws Exception;

    /**
     * Process a received packet
     * 
     * @return Return false in case not processed. If not processed by the 
     * manager, the tool will acquire and release a reference to the packet
     * to force it to be pooled if attached to a pool.
     */
    public boolean onReceive(final PktPacket packet);

    /**
     * Process a received message
     */
    public void onMessageReceive(final ILnkMessage message);
}
