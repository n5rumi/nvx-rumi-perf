/**
 * Copyright (c) 2015 Neeve Research, LLC. All Rights Reserved.
 * Confidential and proprietary information of Neeve Research, LLC.
 * Copyright Version 1.0
 */
package com.neeve.perf.common;

import java.util.Properties;

public class SystemProperties {
    public static void dump() {
        Properties props = System.getProperties();
        System.out.println("OS Name          = " + props.getProperty("os.name"));
        System.out.println("OS Arch          = " + props.getProperty("os.arch"));
        System.out.println("OS Version       = " + props.getProperty("os.version"));
        System.out.println("JRE Spec Name    = " + props.getProperty("java.specification.name"));
        System.out.println("JRE Spec Version = " + props.getProperty("java.specification.version"));
        System.out.println("JRE Spec Vendor  = " + props.getProperty("java.specification.vendor"));
        System.out.println("JRE Version      = " + props.getProperty("java.version"));
        System.out.println("JRE Vendor       = " + props.getProperty("java.vendor"));
        System.out.println("JRE Home         = " + props.getProperty("java.home"));
        System.out.println("JVM Spec Name    = " + props.getProperty("java.vm.specification.name"));
        System.out.println("JVM Spec Version = " + props.getProperty("java.vm.specification.version"));
        System.out.println("JVM Spec Vendor  = " + props.getProperty("java.vm.specification.vendor"));
        System.out.println("JVM Impl Name    = " + props.getProperty("java.vm.name"));
        System.out.println("JVM Impl Version = " + props.getProperty("java.vm.version"));
        System.out.println("JVM Impl Vendor  = " + props.getProperty("java.vm.vendor"));
        System.out.println("Java Class Path  = " + props.getProperty("java.class.path"));
        System.out.println("JIT Compiler     = " + props.getProperty("java.compiler"));
    }
}
