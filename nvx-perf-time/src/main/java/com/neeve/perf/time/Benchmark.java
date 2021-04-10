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
package com.neeve.perf.time;

import jargs.gnu.CmdLineParser;

import com.neeve.util.UtlConstants;
import com.neeve.util.UtlTime;

public class Benchmark {
    final private static String MODE_NATIVE = "native"; // use native wall time
    final private static String MODE_EPOCH = "epoch";   // use non-native wall time
    final private static String MODE_NANO = "nano";     // use System.nanoTime()
    final private static int WARMUPCOUNT = 10000;
    final private static int COUNT = 100000000;
    final private boolean useNanoTime;

    Benchmark(final String mode) {
        if (mode.equalsIgnoreCase(MODE_NATIVE)) {
            System.setProperty(UtlConstants.TIME_USENATIVE_PROPNAME, "true");
            useNanoTime = false;
        }
        else if (mode.equalsIgnoreCase(MODE_EPOCH)) {
            System.setProperty(UtlConstants.TIME_USENATIVE_PROPNAME, "false");
            useNanoTime = false;
        }
        else if (mode.equalsIgnoreCase(MODE_NANO)) {
            useNanoTime = true;
        }
        else {
            throw new IllegalArgumentException("invalid mode '" + mode + "'");
        }
    }

    final private long runUsingNanoTime() {
        System.out.println("USING System.nanoTime()");
        for (int i = 0; i < WARMUPCOUNT ; i++) {
            System.nanoTime();
        }
        long start = System.nanoTime();
        for (int i = 0 ; i < COUNT ; i++) {
            System.nanoTime();
        }
        return (System.nanoTime() - start) / COUNT;
    }

    final private long runUsingNow() {
        System.out.println("USING UtlTime.now() [NATIVE TIME IS " + (UtlTime.isNativeTimeEnabled() ? "ENABLED" : "DISABLED") + "]");
        for (int i = 0; i < WARMUPCOUNT ; i++) {
            UtlTime.now();
        }
        long start = UtlTime.now();
        for (int i = 0 ; i < COUNT ; i++) {
            UtlTime.now();
        }
        return (UtlTime.now() - start) / COUNT;
    }

    final private void run() {
        long val = 0;
        if (useNanoTime) {
            val = runUsingNanoTime();
        }
        else {
            val = runUsingNow();
        }
        System.out.println("Time overhead is " + val + " nanos");
    }

    final private static void printUsage() {
        System.err.println("Usage Benchmark");
        System.err.println("  [{-m, --mode} mode to use to fetch time]");
        System.err.println("    Specifies the mode used to fetch time for the benchmark. Valid options are 'native', 'epoch' and 'nano' (default='native')");
        System.err.println("  [{-h, --help} print this help string]");
    }

    // entry point
    final public static void main(final String[] args) throws Exception {
        final CmdLineParser parser = new CmdLineParser();
        final CmdLineParser.Option modeOption = parser.addStringOption('m', "mode");
        final CmdLineParser.Option helpOption = parser.addBooleanOption('h', "help");
        try {
            parser.parse(args);
            if (!((Boolean)parser.getOptionValue(helpOption, false))) {
                new Benchmark((String)parser.getOptionValue(modeOption, MODE_NATIVE)).run();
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
