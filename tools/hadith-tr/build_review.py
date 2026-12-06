#!/usr/bin/env python3
"""my1-in ilk 529 hədisini Muheymindəki uyğun rəvayətlə yan-yana oxu paketlərinə yazır (out/review/pNN.txt). Yalnız oxu."""
import json, re, sys
R = __file__.rsplit("/", 1)[0]; sys.path.insert(0, R); O = sys.argv[1]
import extract as E
live = {r["text_az"]: r["id"] for r in json.load(open(O + "/live.json"))}
S = json.load(open(O + "/selected.json")); C = {r["key"]: r for r in json.load(open(O + "/candidates.json"))}; H = {h["id"]: h for h in E.d["hadiths"]}
AZ = dict(E.sys.modules["match"].AZ)
def parts(t): return [p.strip() for p in re.split(r"(?:Digər|Başqa) bir rəvayətdə\s*:?|(?:وفي|و في) رواية[^\n:]*:?", t or "") if p.strip()]
def cos(a, b):
    va, vb = E.vec(E.grams(a)), E.vec(E.grams(b)); return sum(x * vb.get(g, 0) for g, x in va.items())
items, miss = [], 0
for o in S:
    if o["text"] not in live: miss += 1
    blk = []
    for k in o["keys"]:
        c = C[k]; hid = c["hid"]
        if H[hid]["chapter_slug"] != o["ch"] and k == o["keys"][0]:
            # babı əl ilə verilib: o babda ən oxşar hədis
            cand = [h for h in E.d["hadiths"] if h["chapter_slug"] == o["ch"]]
            if cand: hid = max(cand, key=lambda h: cos(c["tr"], h["text_az"] or ""))["id"]
        az, ar = parts(H[hid]["text_az"]), parts(H[hid]["text_ar"])
        nums = [p for p in az if any(re.search(r"(?:%s)\s*[-–—.,:№ ]{1,4}\s*%d\b" % (AZ.get(b, "ZZZ"), n), p) for b, n in c["cites"])]
        best = max(nums or az, key=lambda p: cos(c["tr"], p)); i = az.index(best)
        arp = ar[i] if len(ar) == len(az) else ""
        blk.append((round(cos(c["tr"], best), 2), bool(nums), best[:2600], arp[:1800]))
    items.append((o, blk))
print("canlıda mətni fərqli:", miss, "cəmi", len(items))
items.sort(key=lambda x: x[0]["ch"])
N = 10; size = -(-len(items) // N); tot = 0
for p in range(N):
    out = []
    for o, blk in items[p * size:(p + 1) * size]:
        out.append(f"=== ID {live.get(o['text'], '?')} | bab: {E.sys.modules['match'].d and next(c['name'] for c in E.d['chapters'] if c['slug'] == o['ch']).strip()[:90]}\n[TR]\n{o['text']}")
        for s, n, az, ar in blk: out.append(f"[MUHEYMIN az | oxşarlıq {s}{' | eyni nömrə' if n else ' | nömrə YOX'}]\n{az}" + (f"\n[ar]\n{ar}" if ar else ""))
    t = "\n\n".join(out); tot += len(t); open(f"{O}/review/p{p + 1:02d}.txt", "w").write(t); print(p + 1, len(items[p * size:(p + 1) * size]), len(t))
