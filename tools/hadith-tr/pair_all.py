#!/usr/bin/env python3
"""Hər my1 rəvayətini (sitat parçası) bütün Muheymin rəvayətləri ilə tutuşdurur → out/pairs.json. Yalnız oxu."""
import json, re, sys, math, collections
R = __file__.rsplit("/", 1)[0]; sys.path.insert(0, R); O = sys.argv[1]
import extract as E
AZ = E.sys.modules["match"].AZ; CH = {c["slug"]: c for c in E.d["chapters"]}
AZX = dict(AZ); AZX.update({"Humeydi": "Humeydi", "İshak ibn Rahaveyh": r"İshaq ibn R[aə]haveyh", "Ebu Ya'la": r"Əbu Y[əa]['’]?l[əa]", "Tayalisi": r"Tay[əa]lisi", "Abd ibn Humeyd": "Abd ibn Humeyd", "İbn Huzeyme": "[İi]bn Xuzeymə", "Abdullah ibnul-Mübarek": "Mubar[əa]k", "Buhari, Edebu'l-Müfred": r"Buxari[^\d\n]{0,12}[ƏE]dəbul", "Nesai": "Nəsai"})
def parts(t): return [p.strip() for p in re.split(r"(?:Digər|Başqa) bir rəvayətdə\s*:?|(?:وفي|و في) رواية[^\n:]*:?|\n\s*\n(?=-\s?Biz)", t or "") if len(p.strip()) > 40]
seg = []
for h in E.d["hadiths"]:
    a, r = parts(h["text_az"]), parts(h["text_ar"])
    for i, p in enumerate(a): seg.append((h, p, r[i] if len(r) == len(a) else ""))
V = [E.vec(E.grams(p)) for _, p, _ in seg]; inv = collections.defaultdict(list)
for i, v in enumerate(V):
    for g, x in v.items(): inv[g].append((i, x))
num = collections.defaultdict(list)
for i, (_, p, _) in enumerate(seg):
    for k, rx in AZX.items():
        for m in re.finditer(r"(?:%s)[^\d\n(]{0,22}?(\d{1,5})" % rx, p): num[(k, int(m.group(1)))].append(i)
L = [r for r in json.load(open(O + "/live_after.json")) if r["chapter_slug"] != "my1b35c01"]
# my1 babı → Muheymin babı
def muh(slug_map={}):
    if slug_map: return slug_map
    order = [l.split()[1] for l in open(R + "/names_tr.txt") if l.startswith("## ")]
    old = {o["ch"] for o in json.load(open(O + "/selected.json"))}; F = {o["ch"] for o in json.load(open(O + "/file_selected.json"))}; n = 0
    for bk in order:
        c = sorted((x for x in old if CH[x]["book_slug"] == bk), key=lambda x: CH[x]["chapter_no"])
        if not c: continue
        n += 1
        add = sorted((x for x in F if CH[x]["book_slug"] == bk and x not in c), key=lambda x: CH[x]["chapter_no"])
        for j, x in enumerate(c + add, 1): slug_map[f"my1b{n:02d}c{j:02d}"] = x
    slug_map["my1b30c46"] = "c7zu3ce7"; return slug_map
out = []
for r in L:
    t = r["text_az"]; prev = 0; pcs = []
    for m in re.finditer(r"\(([^()\n\d]{3,40}?)[,\s\-–]{1,3}(\d{1,5})(?:[-,]\d+)*\)\.?\s*(?=\n|$)", t): pcs.append((t[prev:m.start()], m.group(1).strip(" ,"), int(m.group(2)))); prev = m.end()
    if not pcs: pcs = [(t, r["source"] or "", 0)]
    for k, (txt, bk, n) in enumerate(pcs):
        if len(txt.strip()) < 25: continue
        s = collections.Counter()
        for g, x in E.vec(E.grams(txt)).items():
            for i, y in inv[g]: s[i] += x * y
        bk2 = next((b for b in AZX if b.lower() == bk.lower()), E.canon(bk))
        same = sorted(num.get((bk2, n), []), key=lambda i: -s[i]); best = s.most_common(3)
        out.append(dict(id=r["id"], k=k, src=f"{bk2} {n}", my=r["chapter_slug"], mch=muh().get(r["chapter_slug"], "?"), tr=txt.strip(),
            same=[(round(s[i], 2), i) for i in same[:2]], best=[(round(x, 2), i) for i, x in best]))
def ch(i): return seg[i][0]["chapter_slug"]
c = collections.Counter()
for o in out:
    sm, b = o["same"][0] if o["same"] else (0, None), o["best"][0] if o["best"] else (0, None)
    o["cls"] = "A dəqiq nömrə" if sm and sm[0] >= .15 else "B eyni hədis (mətn)" if b[0] >= .30 else "C zəif nömrə" if o["same"] else "D tapılmadı"
    pick = sm if o["cls"][0] in "AC" else b; o["pick"] = pick[1]; o["score"] = pick[0]; o["pch"] = ch(pick[1]); o["bch"] = o["pch"] == o["mch"]
    c[o["cls"]] += 1
    o["az"], o["ar"], o["hid"] = seg[pick[1]][1], seg[pick[1]][2], seg[pick[1]][0]["id"]
print(len(seg), "Muheymin rəvayəti;", len(out), "my1 rəvayəti", dict(c)); print("A/B qarşılığı my1 babından fərqli:", sum(not o["bch"] for o in out if o["cls"][0] in "AB"))
json.dump(out, open(O + "/pairs.json", "w"), ensure_ascii=False)
