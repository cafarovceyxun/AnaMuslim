#!/usr/bin/env python3
"""PDF-dən gələn 103 hədis üçün oxu paketləri (p11, p12). Yalnız oxu."""
import json, re, sys
R = __file__.rsplit("/", 1)[0]; sys.path.insert(0, R); O = sys.argv[1]
import extract as E
AZ = E.sys.modules["match"].AZ; live = {r["text_az"]: r["id"] for r in json.load(open(O + "/live.json"))}
def parts(t): return [p.strip() for p in re.split(r"(?:Digər|Başqa) bir rəvayətdə\s*:?|(?:وفي|و في) رواية[^\n:]*:?|\n\s*\n(?=-)", t or "") if p.strip()]
def cos(a, b):
    va, vb = E.vec(E.grams(a)), E.vec(E.grams(b)); return sum(x * vb.get(g, 0) for g, x in va.items())
F = sorted(json.load(open(O + "/file_selected.json")), key=lambda o: o["ch"]); CH = {c["slug"]: c["name"] for c in E.d["chapters"]}
L = []
for o in F:
    P = []
    for h in E.d["hadiths"]:
        if h["chapter_slug"] != o["ch"]: continue
        a, r = parts(h["text_az"]), parts(h["text_ar"])
        for i, p in enumerate(a): P.append((cos(o["text"], p), p, r[i] if len(r) == len(a) else ""))
    P.sort(key=lambda x: -x[0]); n = re.search(r"(\d+)\D*$", o["src"])
    same = [p for p in P if n and re.search(r"[-,– ]\s*%s\b" % n.group(1), p[1])]
    pick = (same[:1] or P[:1]) + [p for p in P[:2] if not same or p[1] != same[0][1]]
    seen = []; [seen.append(p) for p in pick if p[1] not in [s[1] for s in seen]]
    t = f"=== ID {live.get(o['text'], '?')} | bab: {CH[o['ch']].strip()[:90]}\n[TR]\n{o['text']}"
    for s, a, r in seen[:2]: t += f"\n\n[MUHEYMIN az | oxşarlıq {s:.2f}{' | eyni nömrə' if same and a == same[0][1] else ' | nömrə YOX'}]\n{a[:6000]}" + (f"\n[ar]\n{r[:4000]}" if r else "")
    L.append(t)
for k, a, b in ((11, 0, 52), (12, 52, 103)):
    x = "\n\n".join(L[a:b]); open(f"{O}/review/p{k}.txt", "w").write(x); print(k, len(L[a:b]), len(x), "ID tapılmayan", x.count("=== ID ?"))
