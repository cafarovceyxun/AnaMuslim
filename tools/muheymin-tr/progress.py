#!/usr/bin/env python3
"""Gedişat: hər hissə üçün giriş / tərcümə / ikinci oxunuş (out/reviewed.txt-də adı olan)."""
import json
from lib import *
plan = json.loads((OUT / "plan.json").read_text())
rev = set((OUT / "reviewed.txt").read_text().split()) if (OUT / "reviewed.txt").exists() else set()
done = {n for n in plan if (OUT / "tr" / f"{n}.txt").exists()}
books = {}
for n in plan:
    b = books.setdefault(n.split("-")[0], [0, 0, 0]); b[0] += 1; b[1] += n in done; b[2] += n in rev
for b, (t, d, r) in books.items():
    if d or r or b.startswith('c2'): print(f"{b}: {t} hissə, tərcümə {d}, ikinci oxunuş {r}")
print(f"cəmi {len(plan)} ({sum(n.startswith(EXTERNAL) and n not in done for n in plan)} hissə Gemini-dədir: 1-ci cildin qalanı və 6-cı cild), tərcümə {len(done)}, ikinci oxunuş {len(rev)}; oxunuş gözləyən: {' '.join(n for n in plan if n in done - rev)}; növbəti: {' '.join(sorted([n for n in plan if n not in done and not n.startswith(EXTERNAL)], key=lambda n: next((i for i, v in enumerate(NEXT_ORDER) if n.startswith(v)), -1))[:6])}")
