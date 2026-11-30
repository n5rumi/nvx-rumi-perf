#!/usr/bin/env python3
"""
Compares two arms of a suite run from the workbooks the runs wrote.

usage: compare.py <plan.tsv> <results dir> [--arms base,fix] [--csv out.csv] [--md out.md]

Reads every workbook named in the plan from <results dir> (the lab boxes' results/ directory,
copied back), using only the standard library. For each configuration and metric it reports the
median of the repetitions on each arm, the change from the first arm to the second, and both
arms' ranges across repetitions. A change counts only when the ranges do not overlap; otherwise
it is reported as within noise, because p99 alone moves about +/-20% between identical runs.

Separated ranges happen by chance too: with n runs per arm, two identical builds separate with
probability 2 / C(2n, n), which is 10% at n=3 and 0.8% at n=5. Across many comparisons a few flags
are therefore expected even when nothing changed, and the summary prints how many. A real
regression shows as flags that lean one way (mostly WORSE), not as one or two flags. Fewer than 3
runs on either arm gives no verdict.
"""
import math
import argparse
import os
import re
import statistics
import sys
import xml.etree.ElementTree as ET
import zipfile

NS = {"m": "http://schemas.openxmlformats.org/spreadsheetml/2006/main"}


def col_letter(c):
    s = ""
    c += 1
    while c:
        c, r = divmod(c - 1, 26)
        s = chr(65 + r) + s
    return s


def read_numbers(path):
    """Returns {A1 ref: float} for every numeric cell on the first sheet."""
    z = zipfile.ZipFile(path)
    sheet = ET.fromstring(z.read("xl/worksheets/sheet1.xml"))
    out = {}
    for c in sheet.iter("{%s}c" % NS["m"]):
        v = c.find("m:v", NS)
        if v is not None and c.get("t") in (None, "n"):
            try:
                out[c.get("r")] = float(v.text)
            except (TypeError, ValueError):
                pass
    return out


ap = argparse.ArgumentParser()
ap.add_argument("plan")
ap.add_argument("results")
ap.add_argument("--arms", default="base,fix")
ap.add_argument("--csv")
ap.add_argument("--md")
a = ap.parse_args()
arm_a, arm_b = a.arms.split(",")

books = {}
values = {}   # (config, metric) -> {arm: [values]}
missing = []
with open(a.plan) as f:
    for line in f:
        lane, runid, arm, jvm, opt, tuning, topo, enc, xlsx, cell, tput = line.rstrip("\n").split("\t")
        path = os.path.join(a.results, xlsx)
        if path not in books:
            books[path] = read_numbers(path) if os.path.exists(path) else {}
        row, col = (int(x) for x in cell.split("-"))
        metrics = ["tput"] if tput == "true" else ["mean", "p50", "p99"]
        rep = re.match(r"(?:.*-)?r(\d+)-", runid).group(1)
        for i, m in enumerate(metrics):
            ref = f"{col_letter(col + i)}{row + 1}"
            v = books[path].get(ref)
            key = ((jvm, topo, opt, tuning, enc), m)
            if v is None:
                missing.append(f"{runid} {m} ({xlsx}!{ref})")
            else:
                values.setdefault(key, {}).setdefault(arm, []).append(v)

rows = []
for (cfg, m), byarm in sorted(values.items()):
    va, vb = byarm.get(arm_a, []), byarm.get(arm_b, [])
    if not va or not vb:
        continue
    ma, mb = statistics.median(va), statistics.median(vb)
    delta = (mb - ma) / ma * 100 if ma else 0.0
    overlap = not (max(va) < min(vb) or max(vb) < min(va))
    higher_is_better = m == "tput"
    if min(len(va), len(vb)) < 3:
        verdict = "too few runs"
    elif overlap:
        verdict = "within noise"
    elif (mb > ma) == higher_is_better:
        verdict = "BETTER"
    else:
        verdict = "WORSE"
    rows.append([*cfg, m, len(va), len(vb), ma, mb, delta, min(va), max(va), min(vb), max(vb), verdict])

hdr = ["jvm", "topology", "opt", "tuning", "encoding", "metric", "n_" + arm_a, "n_" + arm_b,
       "median_" + arm_a, "median_" + arm_b, "delta_%", "min_" + arm_a, "max_" + arm_a,
       "min_" + arm_b, "max_" + arm_b, "verdict"]
if a.csv:
    with open(a.csv, "w") as f:
        f.write(",".join(hdr) + "\n")
        for r in rows:
            f.write(",".join(f"{x:.4f}" if isinstance(x, float) else str(x) for x in r) + "\n")
if a.md:
    with open(a.md, "w") as f:
        f.write("| JVM | Topology | Opt | Tuning | Metric | %s | %s | Change | %s range | %s range | Verdict |\n" % (arm_a, arm_b, arm_a, arm_b))
        f.write("|---|---|---|---|---|---|---|---|---|---|---|\n")
        for r in rows:
            jvm, topo, opt, tuning, enc, m = r[:6]
            fmt = (lambda x: f"{x:,.0f}") if m == "tput" else (lambda x: f"{x:.3f}")
            f.write(f"| {jvm} | {topo} | {opt} | {tuning} | {m} | {fmt(r[8])} | {fmt(r[9])} | {r[10]:+.1f}% | "
                    f"{fmt(r[11])}-{fmt(r[12])} | {fmt(r[13])}-{fmt(r[14])} | {r[15]} |\n")

worse = [r for r in rows if r[15] == "WORSE"]
better = [r for r in rows if r[15] == "BETTER"]
judged = [r for r in rows if r[15] != "too few runs"]
chance = sum(2 / math.comb(r[6] + r[7], r[6]) for r in judged)
print(f"{len(rows)} comparisons: {len(worse)} worse, {len(better)} better, "
      f"{len(judged) - len(worse) - len(better)} within noise, {len(rows) - len(judged)} with too few runs")
print(f"flags expected by chance alone if the arms are identical: {chance:.1f} (split about evenly between worse and better)")
for r in worse:
    print("  WORSE ", r[:6], f"{r[10]:+.1f}%")
for r in better:
    print("  BETTER", r[:6], f"{r[10]:+.1f}%")
if missing:
    print(f"{len(missing)} values missing, first: {missing[:5]}", file=sys.stderr)
