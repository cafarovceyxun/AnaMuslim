import json, re, sys, collections
R = __file__.rsplit("/", 1)[0]; sys.path.insert(0, R); O = sys.argv[1]
import extract as E
P = json.load(open(O + "/pairs.json")); CH = {c["slug"]: c["name"].strip().replace("\n", " ")[:70] for c in E.d["chapters"]}
def parts(t): return [p.strip() for p in re.split(r"(?:Digər|Başqa) bir rəvayətdə\s*:?|\n\s*\n(?=-\s?Biz)", t or "") if len(p.strip()) > 40]
byc = collections.defaultdict(list)
for h in E.d["hadiths"]:
    for p in parts(h["text_az"]): byc[h["chapter_slug"]].append((h["id"], p))
def cos(a, b):
    va, vb = E.vec(E.grams(a)), E.vec(E.grams(b)); return sum(x * vb.get(g, 0) for g, x in va.items())
bad = []
for o in P:
    n = re.search(r"(\d+)\D*$", o["src"]); L = byc.get(o["mch"], [])
    sc = sorted(((cos(o["tr"], p), h, p) for h, p in L), key=lambda x: -x[0])[:1]
    numin = bool(n) and any(re.search(r"(?<!\d)%s(?!\d)" % n.group(1), p) and cos(o["tr"], p) > .08 for _, p in L)
    o["own"] = round(sc[0][0], 2) if sc else 0; o["numin"] = numin; o["ownp"] = sc[0][2] if sc else ""
    if not numin and o["own"] < .28: bad.append(o)
json.dump(P, open(O + "/pairs.json", "w"), ensure_ascii=False)
print("öz babında nömrə də, güclü mətn də yoxdur:", len(bad))
for o in bad: print(f"{o['id']}.{o['k']} {o['src']} {o['cls'][0]}{o['score']} öz={o['own']} | {o['mch']} {CH.get(o['mch'])} || ən yaxın: {o['pch']} {CH[o['pch']]}\n     TR: {re.sub(chr(10),' ',o['tr'])[:150]}\n     AZ: {re.sub(chr(10),' ',o['ownp'])[:170]}")
