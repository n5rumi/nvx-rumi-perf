#!/usr/bin/env python3
"""
Writes a suite plan for orchestrate.sh from the cell map that ResultsTemplate produced.

usage: make-plan.py <cells.tsv> <plan.tsv> --jvms oracle8,zing8 --reps 5
                    [--arms base,fix] [--topologies none,persist,cluster]
                    [--encodings serial] [--tunings default,mem,cpu] [--opts latency,throughput]

Runs topology none/persist on the single-box lane and cluster on the cluster lane. Within each
repetition, every configuration runs on each arm back to back, and the arm order alternates by
repetition, so slow drift on a box lands on both arms equally. Each (box, arm, repetition) gets
its own workbook, because Processor rewrites the whole file at the end of every run.
"""
import argparse
import csv

ap = argparse.ArgumentParser()
ap.add_argument("cells")
ap.add_argument("plan")
ap.add_argument("--jvms", required=True)
ap.add_argument("--reps", type=int, required=True)
ap.add_argument("--arms", default="base,fix")
ap.add_argument("--topologies", default="none,persist,cluster")
ap.add_argument("--encodings", default="serial")
ap.add_argument("--tunings", default="default,mem,cpu")
ap.add_argument("--opts", default="latency,throughput")
ap.add_argument("--tag", default="", help="prefix for run ids and workbooks, e.g. smoke")
a = ap.parse_args()

cells = {}
with open(a.cells) as f:
    for row in csv.reader((l for l in f if not l.startswith("#")), delimiter="\t"):
        topo, enc, jvm, tuning, side, r, c = row
        cells[(topo, enc, jvm, tuning, side)] = f"{r}-{c}"

arms = a.arms.split(",")
lines = []
for rep in range(1, a.reps + 1):
    order = arms if rep % 2 == 1 else list(reversed(arms))
    for jvm in a.jvms.split(","):
        for topo in a.topologies.split(","):
            lane, host = ("cluster", "perf7") if topo == "cluster" else ("single", "perf9")
            for opt in a.opts.split(","):
                side, tput = ("lat", "false") if opt == "latency" else ("tput", "true")
                for enc in a.encodings.split(","):
                    for tuning in a.tunings.split(","):
                        cell = cells[(topo, enc, jvm, tuning, side)]
                        for arm in order:
                            pre = f"{a.tag}-" if a.tag else ""
                            runid = f"{pre}r{rep}-{jvm}-{topo}-{opt}-{tuning}-{enc}-{arm}"
                            xlsx = f"{pre}{host}-{arm}-r{rep}.xlsx"
                            lines.append([lane, runid, arm, jvm, opt, tuning, topo, enc, xlsx, cell, tput])

with open(a.plan, "w") as f:
    for l in lines:
        f.write("\t".join(l) + "\n")
by_lane = {}
for l in lines:
    by_lane[l[0]] = by_lane.get(l[0], 0) + 1
print(f"wrote {a.plan}: {len(lines)} runs", by_lane)
