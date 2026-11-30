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
package com.neeve.perf.aep.engine;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Generates an empty results workbook for the AEP perf suite, in the layout of
 * <code>results/4.0.526.xlsx</code>, plus a cell map for the runner.
 *
 * <p>
 * {@link Processor} writes a run's results into an existing cell of the first sheet, named by
 * <code>-DOUTPUT_FILE</code> and <code>-DOUTPUT_CELL=&lt;row&gt;-&lt;col&gt;</code> (0-based), and
 * fails if the cell is missing. A hand-edited workbook can lack cells (4.0.526.xlsx lacks 5 of
 * its 144), so this creates every target cell, for any list of JVMs.
 *
 * <p>
 * Layout, per section (topology x serialization), as in 4.0.526.xlsx:
 * <ul>
 * <li>left, latency-optimized runs: C name, D JDK, E conserve memory, F conserve CPU,
 *     G affinitized, H configured rate, I/J/K mean/50th/99th latency (us);
 * <li>right, throughput-optimized runs: M name, N JDK, O conserve memory, P conserve CPU,
 *     Q affinitized, R achieved throughput.
 * </ul>
 * Each JVM gets three rows (default, conserve memory, conserve CPU) and two impact rows.
 *
 * <p>
 * Usage: <code>ResultsTemplate &lt;out.xlsx&gt; &lt;cells.tsv&gt; &lt;sheet name&gt; &lt;title&gt;
 * &lt;jvm&gt;...</code> where each jvm is <code>key:Name:JDK</code>, e.g.
 * <code>oracle8:Oracle:8</code>. Each cells.tsv line is
 * <code>topology encoding jvmKey tuning side row col</code>, with side <code>lat</code> or
 * <code>tput</code>.
 */
public class ResultsTemplate {
    final private static String[] TOPOLOGY_KEYS = {"none", "persist", "cluster"};
    final private static String[] TOPOLOGY_TITLES = {"Persistence=Off, Clustering=Off",
                                                     "Persistence=On, Clustering=Off",
                                                     "Persistence=On, Clustering=On"};
    final private static String[] ENCODING_KEYS = {"serial", "random"};
    final private static String[] ENCODING_TITLES = {"Serialization=Direct", "Serialization=Intermediate"};
    final private static String[] TUNING_KEYS = {"default", "mem", "cpu"};
    final private static String[][] TUNING_FLAGS = {{"N", "N"}, {"Y", "N"}, {"N", "Y"}};
    final private static int[] LATENCY_RATES = {50000, 50000, 25000};
    final private static int THROUGHPUT_RATE = 1000000;

    // columns (0-based)
    final private static int L_NAME = 2;
    final private static int L_MEAN = 8;
    final private static int T_NAME = 12;
    final private static int T_TPUT = 17;

    final private static class Jvm {
        final String key;
        final String name;
        final String jdk;

        Jvm(final String spec) {
            final String[] parts = spec.split(":");
            if (parts.length != 3) {
                throw new IllegalArgumentException("jvm '" + spec + "' must be key:Name:JDK");
            }
            key = parts[0];
            name = parts[1];
            jdk = parts[2];
        }
    }

    private final XSSFWorkbook book = new XSSFWorkbook();
    private final XSSFSheet sheet;
    private final CellStyle numberStyle;
    private final CellStyle percentStyle;
    private final List<String> map = new ArrayList<String>();
    private int rowNum;

    private ResultsTemplate(final String sheetName) {
        sheet = book.createSheet(sheetName);
        numberStyle = book.createCellStyle();
        numberStyle.setDataFormat(book.createDataFormat().getFormat("0.000"));
        percentStyle = book.createCellStyle();
        percentStyle.setDataFormat(book.createDataFormat().getFormat("0.0%"));
    }

    final private XSSFRow row() {
        final XSSFRow row = sheet.createRow(rowNum++);
        return row;
    }

    final private static void text(final XSSFRow row, final int col, final String value) {
        row.createCell(col, CellType.STRING).setCellValue(value);
    }

    final private void blank(final XSSFRow row, final int col) {
        final XSSFCell cell = row.createCell(col, CellType.BLANK);
        cell.setCellStyle(numberStyle);
    }

    final private static String colName(final int col) {
        return String.valueOf((char)('A' + col));
    }

    final private void impact(final XSSFRow row, final String label, final int baseRow, final int otherRow) {
        // excel rows are 1-based
        text(row, L_NAME + 2, label);
        for (int col = L_MEAN; col <= L_MEAN + 2; col++) {
            final String c = colName(col);
            final XSSFCell cell = row.createCell(col);
            cell.setCellFormula("IF(" + c + (baseRow + 1) + "=\"\",\"\",(" + c + (otherRow + 1) + "-" + c + (baseRow + 1) + ")/" + c + (baseRow + 1) + ")");
            cell.setCellStyle(percentStyle);
        }
        text(row, T_NAME + 2, label);
        final String c = colName(T_TPUT);
        final XSSFCell cell = row.createCell(T_TPUT);
        cell.setCellFormula("IF(" + c + (baseRow + 1) + "=\"\",\"\",(" + c + (otherRow + 1) + "-" + c + (baseRow + 1) + ")/" + c + (baseRow + 1) + ")");
        cell.setCellStyle(percentStyle);
    }

    final private void section(final int topology, final int encoding, final List<Jvm> jvms) {
        final String title = TOPOLOGY_TITLES[topology] + ", " + ENCODING_TITLES[encoding];
        XSSFRow row = row();
        text(row, L_NAME, title);
        text(row, T_NAME, title);

        row = row();
        text(row, L_NAME, "JVM");
        text(row, L_NAME + 2, "Conserve Memory");
        text(row, L_NAME + 3, "Conserve CPU");
        text(row, L_NAME + 4, "Affinitize CPU");
        text(row, L_NAME + 5, "Throughput (Max Configured)");
        text(row, L_MEAN, "Latency (us)");
        text(row, T_NAME, "JVM");
        text(row, T_NAME + 2, "Conserve Memory");
        text(row, T_NAME + 3, "Conserve CPU");
        text(row, T_NAME + 4, "Affinitize CPU");
        text(row, T_TPUT, "Throughput (Max Achieved)");

        row = row();
        text(row, L_NAME, "Name");
        text(row, L_NAME + 1, "JDK");
        text(row, L_MEAN, "Mean");
        text(row, L_MEAN + 1, "50th");
        text(row, L_MEAN + 2, "99th");
        text(row, T_NAME, "Name");
        text(row, T_NAME + 1, "JDK");

        for (final Jvm jvm : jvms) {
            final int firstRow = rowNum;
            for (int t = 0; t < TUNING_KEYS.length; t++) {
                row = row();
                if (t == 0) {
                    text(row, L_NAME, jvm.name);
                    text(row, L_NAME + 1, jvm.jdk);
                    text(row, T_NAME, jvm.name);
                    text(row, T_NAME + 1, jvm.jdk);
                }
                text(row, L_NAME + 2, TUNING_FLAGS[t][0]);
                text(row, L_NAME + 3, TUNING_FLAGS[t][1]);
                text(row, L_NAME + 4, "Y");
                row.createCell(L_NAME + 5, CellType.NUMERIC).setCellValue(LATENCY_RATES[topology]);
                for (int col = L_MEAN; col <= L_MEAN + 2; col++) {
                    blank(row, col);
                }
                text(row, T_NAME + 2, TUNING_FLAGS[t][0]);
                text(row, T_NAME + 3, TUNING_FLAGS[t][1]);
                text(row, T_NAME + 4, "Y");
                blank(row, T_TPUT);

                final String key = TOPOLOGY_KEYS[topology] + "\t" + ENCODING_KEYS[encoding] + "\t" + jvm.key + "\t" + TUNING_KEYS[t];
                map.add(key + "\tlat\t" + row.getRowNum() + "\t" + L_MEAN);
                map.add(key + "\ttput\t" + row.getRowNum() + "\t" + T_TPUT);
            }
            impact(row(), "Conserve Memory Impact", firstRow, firstRow + 1);
            impact(row(), "Conserve CPU Impact", firstRow, firstRow + 2);
        }
        rowNum++;
    }

    final private void build(final String title, final List<Jvm> jvms) {
        XSSFRow row = row();
        text(row, L_NAME, title);
        row = row();
        text(row, L_NAME, "Each run writes its own cells (Processor -DOUTPUT_FILE / -DOUTPUT_CELL). Latency in microseconds.");
        rowNum++;
        for (int topology = 0; topology < TOPOLOGY_KEYS.length; topology++) {
            row = row();
            text(row, L_NAME, "Optimization = LATENCY");
            text(row, T_NAME, "Optimization = THROUGHPUT");
            for (int encoding = 0; encoding < ENCODING_KEYS.length; encoding++) {
                section(topology, encoding, jvms);
            }
            rowNum++;
        }
    }

    final private void write(final String bookFile, final String mapFile) throws Exception {
        final BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(bookFile));
        try {
            book.write(bos);
        }
        finally {
            bos.close();
            book.close();
        }
        final PrintWriter pw = new PrintWriter(mapFile, "UTF-8");
        try {
            pw.println("#topology\tencoding\tjvm\ttuning\tside\trow\tcol");
            for (final String line : map) {
                pw.println(line);
            }
        }
        finally {
            pw.close();
        }
    }

    public static void main(final String[] args) throws Exception {
        if (args.length < 5) {
            System.err.println("usage: ResultsTemplate <out.xlsx> <cells.tsv> <sheet name> <title> <key:Name:JDK>...");
            System.exit(1);
        }
        final List<Jvm> jvms = new ArrayList<Jvm>();
        for (int i = 4; i < args.length; i++) {
            jvms.add(new Jvm(args[i]));
        }
        final ResultsTemplate template = new ResultsTemplate(args[2]);
        template.build(args[3], jvms);
        template.write(args[0], args[1]);
        System.out.println("wrote " + args[0] + " and " + args[1] + " (" + template.map.size() + " cells)");
    }
}
