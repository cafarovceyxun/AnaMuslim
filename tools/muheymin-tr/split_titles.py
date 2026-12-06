#!/usr/bin/env python3
"""Kitab/bab/alt-bab başlıqlarını (İman xaric) out/in/titles-NN.txt hissələrinə bölür (≈180 başlıq). Yoxlama: check_titles.py"""
import json
from lib import *
d = load(); B = {b["slug"]: b for b in d["books"]}; C = {c["slug"]: c for c in d["chapters"]}
rows = [("v", v["slug"], v["name"], v.get("name_ar")) for v in d["volumes"]]
for b in sorted(d["books"], key=lambda b: (b["volume_slug"], b["book_no"])):
    if b["slug"] in HELD_BOOKS: continue
    rows.append(("b", b["slug"], b["name"], b.get("name_ar")))
    for c in sorted((c for c in d["chapters"] if c["book_slug"] == b["slug"]), key=lambda c: c["chapter_no"]):
        rows.append(("c", c["slug"], c["name"], c.get("name_ar")))
        for s in sorted((s for s in d["subs"] if s["chapter_slug"] == c["slug"]), key=lambda s: s["sub_chapter_no"]):
            rows.append(("s", s["slug"], s["name"], s.get("name_ar")))
N, plan = 180, {}
for i in range(0, len(rows), N):
    name = f"titles-{i // N + 1:02d}"; plan[name] = [f"{k}:{s}" for k, s, *_ in rows[i:i + N]]
    (OUT / "in" / f"{name}.txt").write_text("\n".join(f"{k}:{s}\t{clean(az)!s}\t{clean(ar)!s}".replace("\n", " ") for k, s, az, ar in rows[i:i + N]) + "\n", encoding="utf-8")
(OUT / "plan_titles.json").write_text(json.dumps(plan, indent=0))
print(len(rows), "başlıq,", len(plan), "hissə")
