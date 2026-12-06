#!/usr/bin/env python3
"""Tərcümə hissəsini mənbə ilə tutuşdurur.  python3 tools/muheymin-tr/check.py c1te3-01 [...]  |  --all"""
import json, sys
from collections import Counter
from lib import *

AR = re.compile(r"[؀-ۿ]+")
CIT = re.compile(r"[-–—]\s*(\d{1,5})(?=[^\d\n]{0,12}\)|\s*[,;)])")


def check(az, tr, src_needed, note):
    e = []
    t = tr["text"]
    a = clean(az)
    na, nt = re.match(r"-?\s*(\d+)\s*[.\-]", a), re.match(r"-?\s*(\d+)\s*[.\-]", t)
    if (na and na.group(1)) != (nt and nt.group(1)): e.append(f"başdakı nömrə: {na and na.group(1)} → {nt and nt.group(1)}")
    for ch in "{}":
        if a.count(ch) != t.count(ch): e.append(f"'{ch}' sayı {a.count(ch)} → {t.count(ch)}")
    for ch in "()":
        if abs(a.count(ch) - t.count(ch)) > max(0, a.count(ch) // 25): e.append(f"'{ch}' sayı {a.count(ch)} → {t.count(ch)}")
    da, dt = Counter(re.findall(r"\d+", a)), Counter(re.findall(r"\d+", t))
    if da != dt: e.append(f"rəqəmlər: əskik {dict(da-dt)} artıq {dict(dt-da)}")
    la, lt = [len([l for l in x.split("\n") if l.strip()]) for x in (a, t)]
    if la != lt: e.append(f"sətir sayı {la} → {lt}")
    ra, rt = len(re.findall(r"^.{0,12}rəvayətdə\W*$", a, re.M)), len(re.findall(r"^.{0,12}rivayette\W*$", t, re.M))
    r = len(t) / max(1, len(a))
    if len(a) > 150 and not 0.82 < r < 1.28: e.append(f"uzunluq nisbəti {r:.2f}")
    bad = re.findall(r"\S*[əƏxXqQwW]\S*", AR.sub("", t + " " + tr.get("note", "") + " " + tr.get("src", "")))
    if bad and not all("w" in b and "http" in b for b in bad): e.append(f"azərbaycanca hərf: {bad[:5]}")
    if Counter(AR.findall(a)) != Counter(AR.findall(t)): e.append("içəridəki ərəbcə fərqlidir")
    if bool(src_needed) != bool(tr.get("src")): e.append("SRC " + ("əskik" if src_needed else "artıq"))
    if bool(note) != bool(tr.get("note")): e.append("NOTE " + ("əskik" if note else "artıq"))
    elif note and not 0.75 < len(tr["note"]) / len(note) < 1.35: e.append("NOTE uzunluğu")
    if re.search(r"Peygamber|sallallahu aleyhi ve sellem (nin|in|e|den)\b", t) : e.append("«Peygamber»/ayrı şəkilçi")
    return e


def run(name, H, plan, quiet=False):
    p = OUT / "tr" / f"{name}.txt"
    if not p.exists(): return None
    res = parse(p.read_text(encoding="utf-8")); bad = 0
    for i in plan[name]:
        h = H[i]
        if i not in res: print(f"{name} {i}: YOXDUR"); bad += 1; continue
        src = clean(h["source"]) if clean(h["source"]) and source_auto(h["source"]) is None else ""
        for m in check(h["text_az"], res[i], src, clean(h["note"])):
            bad += 1; print(f"{name} {i}: {m}")
    extra = set(res) - set(plan[name])
    if extra: print(f"{name}: artıq id {extra}"); bad += 1
    print(f"{name}: {len(res)}/{len(plan[name])} sətir, {bad} qeyd, {sum('flag' in r for r in res.values())} FLAG")
    return bad


def main():
    plan = json.loads((OUT / "plan.json").read_text()); H = {h["id"]: h for h in load()["hadiths"]}
    names = [n for n in plan if (OUT / "tr" / f"{n}.txt").exists()] if "--all" in sys.argv else sys.argv[1:]
    tot = sum(run(n, H, plan) or 0 for n in names)
    if "--all" in sys.argv: print(f"cəmi {len(names)}/{len(plan)} hissə, {tot} qeyd")


if __name__ == "__main__":
    main()
