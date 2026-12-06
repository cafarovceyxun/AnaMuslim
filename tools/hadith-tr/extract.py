#!/usr/bin/env python3
"""Yazılardan yalnız hədis mətnini (sitata qədər) ayırır və Muheymin hədisinə bağlayır. Mətn dəyişdirilmir — yalnız kəsilir."""
import json, re, sys, math, unicodedata, collections
sys.path.insert(0, __file__.rsplit("/", 1)[0])
O = sys.argv[1]
from match import idx, d
TRN = str.maketrans("əxqığşçöüâîûİI", "ehkigscouaiuii")
def norm(t):
    t = re.sub(r"[؀-ۿ]+", " ", t).translate(TRN).lower().translate(TRN)
    t = "".join(c for c in unicodedata.normalize("NFD", t) if not unicodedata.combining(c))
    return re.sub(r"[^a-z]+", " ", t)
STOP = set("sallallahu aleyhi ve selem sellem rasulullah resulullah nebi peygamber dedi dediki allah radiyallahu anh anhu anha ibn bin bize rivayet etti danisdi nakletti ondan olan bir bu o da de ki".split())
def grams(t):
    c = collections.Counter()
    for w in norm(t).split():
        if w in STOP: continue
        w = w[:7]
        c[w] += 1
        for i in range(len(w) - 3): c[w[i:i + 4]] += 1
    return c
docs = [grams(h["text_az"] or "") for h in d["hadiths"]]
df = collections.Counter(g for c in docs for g in c)
N = len(docs)
def vec(c):
    v = {g: (1 + math.log(n)) * math.log(N / df[g]) for g, n in c.items() if df.get(g)}
    s = math.sqrt(sum(x * x for x in v.values())) or 1
    return {g: x / s for g, x in v.items()}
V = [vec(c) for c in docs]
inv = collections.defaultdict(list)
for i, v in enumerate(V):
    for g, x in v.items(): inv[g].append((i, x))
pos = {h["id"]: i for i, h in enumerate(d["hadiths"])}
def sims(t):
    s = collections.Counter()
    for g, x in vec(grams(t)).items():
        for i, y in inv[g]: s[i] += x * y
    return s
NAME = r"(?:Sah[iî]h[-i ]*)?(Buhar[iîı]̇?|Bukhari|M[uü]slim|Ahmed|Ahmet|Tirmiz[iî]|Eb[uû] ?D[aâ]v[uûy]d|N[eə]sa[iî]|[İI]̇?bn[ -]?Mac[eə]|Muvatta|Malik|Darim[iî]|[İI]̇?bn Ebi Şeybe|[İI]̇?bn Hibban|[İI]̇?bn Huzeyme|Hakim|Beyhak[iî]|Eb[uû] Ya.?la|Taberan[iî]|Bezzar)"
CITE = re.compile(r"[(\[📚📖 ]*" + NAME + r"[^\n\d()]{0,28}?[-–.,:; №#]*\(?(\d{1,5})\)?[^\n\S]*[)\]]?\.?", re.I)
CANON = [("buh|bukh","Buhari"),("m[uü]slim","Müslim"),("ahme","Ahmed"),("tirm","Tirmizi"),("eb[uû] ?d","Ebu Davud"),("n[eə]sa","Nesai"),("mac","İbn Mace"),("muvat|malik","Malik"),("darim","Darimi"),("şeybe","İbn Ebi Şeybe"),("hibban","İbn Hibban"),("huzeyme","İbn Huzeyme"),("hakim","Hakim"),("beyhak","Beyhaki"),("ya.?la","Ebu Ya'la"),("taber","Taberani"),("bezzar","Bezzar")]
def canon(s):
    for rx, n in CANON:
        if re.search(rx, s, re.I): return n
    return s
NARR = re.compile(r"Res[uû]l|Ras[uûū]l|Neb[iî]|Peygamber|ﷺ|sallall?ah|rivayet|\bişittim|haber verdi", re.I)
def main():
    out = []
    posts = []
    for k in ("hadith", "hadith_unsourced"):
        posts += json.load(open(f"{O}/{k}.json", encoding="utf-8"))
    for r in sorted(posts, key=lambda r: r["id"]):
        t = r["text"]
        ms = [m for m in CITE.finditer(t)]
        if not ms: continue
        # yan-yana sitatları birləşdir
        groups = []
        for m in ms:
            if groups and len(re.sub(r"\W", "", t[groups[-1][-1].end():m.start()])) < 25: groups[-1].append(m)
            else: groups.append([m])
        prev = 0
        for gi, g in enumerate(groups):
            seg = t[prev:g[0].start()].strip(" \n(📚📖-—_*#•")
            prev = g[-1].end()
            srcs = []
            for m in g:
                s = (canon(m.group(1)), int(m.group(2)))
                if s not in srcs: srcs.append(s)
            cand = {h["id"] for s in srcs for h in idx.get(s, [])}
            sm = sims(seg)
            ex = sorted(((sm[pos[i]], i) for i in cand), reverse=True)
            top = [(round(x, 3), d["hadiths"][i]["id"]) for i, x in sm.most_common(3)]
            out.append({"key": f"{r['id']}.{gi}", "post": r["id"], "n_groups": len(groups), "text": seg, "cites": srcs,
                        "tail": t[prev:].strip() if gi == len(groups) - 1 else "", "narr": bool(NARR.search(seg)),
                        "exact": ex[:1] and [round(ex[0][0], 3), ex[0][1]], "top": top})
    json.dump(out, open(f"{O}/segments.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    print("seqment", len(out), "tək sitatlı yazı", sum(o["n_groups"] == 1 for o in out))
    for name, sel in (("tək", [o for o in out if o["n_groups"] == 1]), ("çox", [o for o in out if o["n_groups"] > 1])):
        print(name, len(sel), "dəqiq nömrə", sum(bool(o["exact"]) for o in sel), "dəqiq&oxşar>.2", sum(bool(o["exact"]) and o["exact"][0] > .2 for o in sel),
              "dəqiq = top1", sum(bool(o["exact"]) and o["exact"][1] == o["top"][0][1] for o in sel if o["top"]), "simvol", sum(len(o["text"]) for o in sel))
    ex = [o["exact"][0] for o in out if o["exact"]]; ex.sort(); print("dəqiq oxşarlıq kvantil", [ex[int(len(ex) * q)] for q in (.05, .1, .25, .5, .75)])
    nx = sorted(o["top"][0][0] for o in out if not o["exact"] and o["top"]); print("nömrəsiz top1 kvantil", [nx[int(len(nx) * q)] for q in (.1, .25, .5, .75, .9)])
if __name__ == "__main__": main()
