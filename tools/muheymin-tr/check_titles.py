#!/usr/bin/env python3
"""python3 check_titles.py titles-01 …  Çıxış formatı: açar<TAB>türkcə (hər sətir bir başlıq)."""
import json, sys
from lib import *
plan = json.loads((OUT / "plan_titles.json").read_text())
for n in sys.argv[1:] or plan:
    p = OUT / "tr" / f"{n}.txt"
    if not p.exists(): print(n, "YOXDUR"); continue
    got = dict(l.split("\t", 1) for l in p.read_text(encoding="utf-8").splitlines() if "\t" in l)
    src = dict((l.split("\t")[0], l.split("\t")[1]) for l in (OUT / "in" / f"{n}.txt").read_text(encoding="utf-8").splitlines())
    bad = [k for k in plan[n] if not got.get(k, "").strip()]
    az = [k for k, v in got.items() if re.search(r"[əƏxXqQwW]", v)]
    num = [k for k in plan[n] if k in got and re.findall(r"\d+", src[k]) != re.findall(r"\d+", got[k])]
    ln = [k for k in plan[n] if k in got and len(src[k]) > 25 and not .6 < len(got[k]) / len(src[k]) < 1.5]
    print(f"{n}: {len(got)}/{len(plan[n])}; əskik {bad[:5]}, az hərf {az[:5]}, rəqəm {num[:5]}, uzunluq {ln[:5]}")
