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
package com.neeve.perf.app.processor.client;

import java.io.File;
import java.nio.file.Paths;

import com.neeve.ci.ManifestProductInfo;
import com.neeve.config.Config;
import com.neeve.config.VMConfigurer;
import com.neeve.tools.interactive.InteractiveTool;
import com.neeve.tools.interactive.commands.AnnotatedCommand;
import com.neeve.util.UtlTailoring;

import com.neeve.perf.app.messages.*;

public class Cli {
    @AnnotatedCommand.Command(keywords = "open", description="")
    final public class Open extends AnnotatedCommand {
        @Override
        final public void execute() throws Exception {
            _client.open();
        }
    }

    @AnnotatedCommand.Command(keywords = "close", description="")
    final public class Close extends AnnotatedCommand {
        @Override
        final public void execute() throws Exception {
            _client.close();
        }
    }

    /*
     * Private members
     */
    final private InteractiveTool _interactiveTool;
    final private Client _client;

    /*
     * Constructor
     */
    public Cli() throws Exception {
        _interactiveTool = new InteractiveTool("Rumi Perf Processor CLI", null, ManifestProductInfo.loadProductInfo("rumi-tools"));
        _interactiveTool.registerAnnotatedCommands(this);
        _client = new Client("0");
    }

    /*
     * Main entry point
     */
    final private void run() throws Exception {
        Thread.currentThread().setName("Rumi-Perf-Processor-CLI");
        _interactiveTool.run();
    }

    public static void main(String args[]) {
        try {
            // configure Rumi runtime
            VMConfigurer.configure(new File(Paths.get(Config.getRootDirectory().toString(), "conf", "config.xml").toString()), UtlTailoring.ENV_SUBSTITUTION_RESOLVER);
            Config.initializeEnvironment();

            // run
            new Cli().run();
            System.exit(0);
        }
        catch (Throwable e) {
            e.printStackTrace();
            System.exit(-1);
        }
    }
}
