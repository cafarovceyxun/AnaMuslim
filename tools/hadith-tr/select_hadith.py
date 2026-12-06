#!/usr/bin/env python3
"""segments.json → namizəd hədislər (candidates.json) + gözlə oxumaq üçün qısa siyahı (read.txt)."""
import json, re, sys, collections
O = sys.argv[1]
S = json.load(open(O + "/segments.json", encoding="utf-8"))
d = json.load(open(O + "/muheymin.json", encoding="utf-8"))
H = {h["id"]: h for h in d["hadiths"]}
AR = re.compile(r"[؀-ۿ]"); LA = re.compile(r"[A-Za-zÇĞİÖŞÜçğıöşüÂâÎîÛûəƏ]")
WEAK = re.compile(r"zay[ıi]ft|zay[ıi]f (bir )?(had|riv|riw|nak)|\bda[iî]f|uydurma|m[uü]nkerdir|senedi", re.I)
COMM = re.compile(r"^\W*(soru|cevap|not|dikkat|sonuç|kaynak|fetva)\b\s*[:：]|\b(gördüğün|görüldüğü|anlaş[ıi]l|demek ki|yukar[ıi]da|iddia|şüphe(ci|si)|k[aâ]firdirler|m[uü]şriktir|taklit|mezhep|içtihat|alimler|[âa]limler|ey insanlar|kardeşler|deli[lr] getir|bidat)", re.I | re.M)
def strip_ar(t):
    ls = t.split("\n"); ar, la = [], []
    i = 0
    while i < len(ls) and (not LA.search(ls[i]) or len(AR.findall(ls[i])) > 3 * len(LA.findall(ls[i]))): i += 1
    return "\n".join(ls[:i]).strip(), "\n".join(ls[i:]).strip()
res, drop = [], collections.Counter()
for o in S:
    ar, tr = strip_ar(o["text"])
    tr = re.sub(r"^[\W\d_]*?(?=[\w\"“‘'«({\-])", "", tr).strip()
    if len(LA.findall(tr)) < 60: drop["qısa"] += 1; continue
    if not o["narr"]: drop["rəvayət sözü yox"] += 1; continue
    if WEAK.search(o["tail"][:600]) or WEAK.search(tr): drop["zəif müzakirəsi"] += 1; continue
    if COMM.search(tr): drop["izah/şərh"] += 1; continue
    if len(tr) > 2600: drop["çox uzun"] += 1; continue
    if re.search(r"[؀-ۿ]{3,}[^\n]*[؀-ۿ\s]{80,}", tr): drop["ərəbcə ortada"] += 1; continue
    t1 = o["top"][0] if o["top"] else (0, None)
    if o["exact"] and o["exact"][0] >= .2 and o["exact"][0] >= .6 * t1[0]: how, hid, sc = "nömrə", o["exact"][1], o["exact"][0]
    elif t1[0] >= .3: how, hid, sc = "mətn", t1[1], t1[0]
    else: how, hid, sc = "?", (o["top"] or [[0, 0]])[0][1], t1[0]
    res.append(dict(key=o["key"], post=o["post"], ng=o["n_groups"], ar=ar, tr=tr, cites=o["cites"], how=how, hid=hid, score=sc, tail=o["tail"]))
print(len(S), "→", len(res), dict(drop)); print(collections.Counter(r["how"] for r in res), collections.Counter("tək" if r["ng"] == 1 else "çox" for r in res))
# təkrarlar
def toks(t): return set(re.findall(r"[a-zçğıöşüâîû]{4,}", t.lower()))
keep = []
for r in sorted(res, key=lambda r: -len(r["tr"])):
    a = toks(r["tr"])
    if any(len(a & b) / max(1, min(len(a), len(b))) > .85 for b, _ in keep): continue
    keep.append((a, r))
keep = sorted((r for _, r in keep), key=lambda r: r["post"])
print("təkrarsız", len(keep), "simvol", sum(len(r["tr"]) for r in keep), collections.Counter(r["how"] for r in keep), "bab", len({H[r["hid"]]["chapter_slug"] for r in keep}))
json.dump(keep, open(O + "/candidates.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
json.dump(sorted(keep, key=lambda r: r["post"]), open(O + "/candidates.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
