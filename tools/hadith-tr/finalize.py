#!/usr/bin/env python3
"""candidates.json + əl ilə oxunmuş qərarlar → selected.json (hədislər, Muheymin babı ilə). Mətn yalnız kəsilir, dəyişdirilmir."""
import json, re, sys, collections
O = sys.argv[1]
d = json.load(open(O + "/muheymin.json")); H = {h["id"]: h for h in d["hadiths"]}
CH = {c["slug"]: c for c in d["chapters"]}
C = {r["key"]: r for r in json.load(open(O + "/candidates.json"))}
# «?» qrupundan babı oxunub təsdiqlənənlər (boş = təklif olunan bab düzdür)
Q = {k: "" for k in """18.0 53.0 79.0 178.0 183.0 208.0 214.0 230.0 235.0 237.0 239.0 254.0 256.0 277.0:c5ci2al6 284.0 294.0 307.0 310.0 313.0 316.0 356.0 414.0
444.0 448.0 468.0 479.0 493.0 543.0 559.0 634.0 653.0 669.0 742.0 777.0 777.2 789.3 798.1 813.3 821.0 829.0 848.0 862.0 965.0 1046.0 1050.0 1061.1 1072.0 1186.0 1193.0
1195.0 1295.0 1330.0 1341.0 1346.0 1346.2 1367.1 1384.0 1385.0 1399.0 1407.0 1417.0 1470.0 1485.0 1485.1 1552.0 1565.1 1591.0 1598.3 1599.1 1602.0 1622.0 1655.0 1836.0
1868.0 1753.1 156.0 174.0 641.0:c1im2qe39 201.0:c1na4te48 202.1:c1na4ru53 243.0:c7zi1du16 236.0 238.0 639.0:c7zi1du16 227.0:c7zu3mo31 224.0:c6ed2mo13 1416.0:c6ed2mo13
225.0:c6ed2mu14 1291.0:@1291.1 1291.2:@1291.1 1837.1:c4su2he14 1822.0:@907.1 1822.1:@907.1 1079.0:@1078.0 1669.0:@1078.0 1174.1:@1174.2 1222.0:@714.0 632.0:@1337.0""".split()}
Q = {k.split(":")[0]: (k.split(":")[1] if ":" in k else "") for k in Q}
DROP = set("865.0 907.0 940.1 1117.0 1705.0 1705.4 1741.0 1743.0 1720.0 777.1 199.0 130.0 1803.0x 1656.0 1197.0 1818.2 1764.0 1790.0 1818.0".split())
# başlıq/şərh sətirləri: mətn verilən ifadədən başlayır
START = {"1773.0":"Bize Süfyan","1773.1":"Bize Haşim","1820.0":"Bize Süfyan","1820.3":"Bize Muhammed","190.0":"İbnu Ömer","1836.1":"Bize Süfyan","1846.1":"Bize Abdullah", "20.0": "Bize Ğunder", "49.2": "Kureyb", "79.0": "Allâh Rasûlü", "181.0": "Bera bin", "156.0": "Rasulullah", "201.0": "Ebu Hureyra", "202.1": "Aişa",
 "593.0": "Ebu Hureyra", "757.0": "Rasulullah", "789.1": "Bir adam", "821.0": "Urva ibnuz", "829.0": "Ebu Sait", "866.1": "Bize Affan", "942.0": "Bize Sa", "999.0": "Zeyd b.",
 "1200.0": "Ubeydul", "1218.0": "Ebu Seleme", "1242.0": "Ubade", "1244.0": "İbn Ömer", "1295.0": "Ebu Cuheyfe", "1322.0": "Ömer bin Hafs", "1323.0": "Aişe", "1346.0": "Bize İbn Numeyr", "1399.0": "Affan", "1407.0": "Said b",
 "1620.0": "Haccac", "1632.0": "Bize Müsed", "1669.0": "İbn Ömer", "1773.4": "Bize Yahya", "1818.2x": None, "1836.0": "Bize Ya", "1197.0x": None, "1019.0": "Bize AbdurRahman", "1294.0": "Ebu Kil", "1293.0": "Abdullah ibn Mes", "1335.0": "Bize Humeydi", "1479.0": "Bize Abdullah", "1552.0": "Bize Ebu Numan", "1549.0": "Ubeydullah ibn", "20.1x": None}
TAIL = re.compile(r"[\s(\[📚,.​_⬇️❤️/]*(?:Eb[uû] Be?k[ei]?r|İmam|S[uü]nenu?l?|Sünenü?[’']?l-?Kübra|Sunenul-Kübra|Musannef|M[aâ]lik, el|Sahih(?:,? ?(?:el|al))?|Müsned-i|Sunen et|Buhârî, 3293 ve|49 el-Ahzab 3323)?[\s,(/​📚]*$")
AR = re.compile(r"[\u0600-\u06FF]")
PRE = re.compile(r"^\W*(?:ve\s+)?(?:(?:bir\s+)?di?[gğ]er|ba[sş]ka)\s+(?:bir\s+)?rivayet\w*(?:\s+ise)?\s*[:;]?\s*", re.I)
base = lambda k: k.split(".")[0]
out, why = [], collections.Counter()
def hid_ch(r):
    if r["key"] in Q and Q[r["key"]]:
        v = Q[r["key"]]
        return H[C[v[1:]]["hid"]]["chapter_slug"] if v[0] == "@" else v
    return H[r["hid"]]["chapter_slug"]
for r in sorted(C.values(), key=lambda r: (r["post"], int(r["key"].split(".")[1]))):
    k = r["key"]
    if k in DROP: why["əl ilə atıldı"] += 1; continue
    if r["how"] == "?" and k not in Q: why["babı təsdiqlənmədi"] += 1; continue
    if base(k) in ("786", "799", "1740", "1742", "1749", "1761", "1772", "1741"): why["fətva/məqalə yazısı"] += 1; continue
    t = r["tr"]
    if START.get(k):
        i = t.find(START[k])
        if i < 0: print("BAŞLANĞIC TAPILMADI", k, repr(t[:90]))
        else: t = t[i:]
    elif k in START: why["əl ilə başlıq yoxlanmalı"] += 1; print("BAX", k, repr(t[:330])); 
    for _ in range(3): t = TAIL.sub("", t)
    t = re.sub(r"(?m)^[\s⏺⚫⬇️🌙🔴●⸻_*\u200b]+$", "", t); t = re.sub(r"[🔴⏺⬇️❤️🌸]", "", t)
    t = re.sub(r"[ \t]+\n", "\n", re.sub(r"\n{3,}", "\n\n", t)).replace("​", "").strip()
    ch = hid_ch(r)
    m = PRE.match(t)
    if m and out and out[-1]["post"] == r["post"] and not out[-1].get("closed"):
        out[-1]["text"] += "\n\n" + t; p = out[-1]
        p["text"] += f"\n({r['cites'][0][0]}, {r['cites'][0][1]})"
        p["cites"] += [c for c in r["cites"] if c not in p["cites"]]; p["keys"].append(k); why["rəvayət kimi birləşdi"] += 1; continue
    if m: t = t[m.end():]
    out.append(dict(keys=[k], post=r["post"], ar=(r["ar"] if len(AR.findall(r["ar"])) >= 20 else ""), text=t + f"\n({r['cites'][0][0]}, {r['cites'][0][1]})", cites=list(r["cites"]), ch=ch, how=r["how"], score=r["score"]))
last = {}
for o in out: last[(o["cites"][0][0], o["cites"][0][1], o["ch"])] = o
n0 = len(out); out = [o for o in out if last[(o["cites"][0][0], o["cites"][0][1], o["ch"])] is o]; why["eyni hədisin köhnə paylaşımı"] = n0 - len(out)
print(len(out), dict(why))
used = collections.Counter(o["ch"] for o in out); bad = [c for c in used if c not in CH]; print("bab", len(used), "kitab", len({CH[c]["book_slug"] for c in used if c in CH}), "yanlış bab", bad)
bl = [(o["keys"][0], m.group(0)) for o in out for m in [re.search(r"k[âa]firdir|mü[sş]rik\w*tir|t[âa]ğut|tekfir|selefi|[şs]eyhler|diyoruz ki|diyorum ki|g[öo]r[üu]ld[üu]ğü|sonu[çc] olarak|soru|https?:|@|t\.me|👇|❓|❌|✅", o["text"], re.I)] if m]
print("diqqət", bl)
json.dump(out, open(O + "/selected.json", "w"), ensure_ascii=False, indent=1)
