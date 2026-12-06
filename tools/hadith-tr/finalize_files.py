#!/usr/bin/env python3
"""file_candidates.json + oxunmuş qərarlar → out/file_selected.json. Mətn kəsilir; yalnız OCR dırnaq zibili düzəlir."""
import json, re, sys
R = __file__.rsplit("/", 1)[0]; sys.path.insert(0, R); O = sys.argv[1]
import extract as E
F = {x["f"][:4] + str(x["n"]): x for x in json.load(open(O + "/file_candidates.json"))}
F = {k.replace("Zühd", "Z").replace("İMAR", "I").replace("oruc", "O").replace("kurb", "K").replace("Had ", "H"): v for k, v in F.items()}
S = json.load(open(O + "/selected.json")); C = {r["key"]: r for r in json.load(open(O + "/candidates.json"))}
H = {h["id"]: h for h in E.d["hadiths"]}; BK = {c["slug"]: c["book_slug"] for c in E.d["chapters"]}; CH = {c["slug"]: c for c in E.d["chapters"]}
QADR = H[C["1078.0"]["hid"]]["chapter_slug"]
have = {tuple(c) for o in S for c in o["cites"]}
# (açar, başlanğıc, son (daxil deyil), sitat, bab) — None: olduğu kimi / avtomatik
P = [("K4","Ebu Kilabe",0,0,0),("K5","AbdurRahman ibn Ebi",0,0,0),("K12","Nafi',",0,0,0),("K13","Abdullah ibn Habbeb",0,0,0),
("I15","Zeyd ibn Muhammed",0,0,0),("I22",0,0,0,0),("I24",0,0,0,0),("I26",0,0,0,0),("I27",0,0,0,0),("I28","Zuhri'den",0,0,"c4em3qa14"),
("I31",0,"(Humeydi 863)","Humeydi 863","c4em3em15"),("I31","Bize ibn Uleyye",0,0,"c4em3re16"),("I35",0,"(Humeydi 739)","Humeydi 739","c4em3re16"),("I35","Bize Muhammed ibn Yusuf",0,0,"c4em3re16"),("I36",0,0,0,0),("I37",0,0,0,0),
("H3",0,0,0,0),("H5",0,0,0,0),("H13",0,0,0,0),("H14",0,0,0,0),("H15",0,0,0,0),("H17","Ubeydullah bin",0,0,0),("H18",0,0,0,0),("H20","Ebu Seleme",0,0,0),("H24",0,0,0,0),("H25",0,0,0,0),("H26",0,0,0,0),("H27",0,0,0,0),("H28",0,0,0,0),("H31",0,0,0,0),("H33","Said ibn Müseyyeb",0,0,"auto"),("H34",0,0,"Buhari, Edebu'l-Müfred 359",0),
("O9",0,0,0,0),("O10","Ebu Hureyra'dan",0,0,0),("O16",0,0,0,0),("O17","Ubeydullah ibn",0,0,0),("O21",0,0,0,0),("O22",0,0,0,0),("O40",0,"(Tayellisi 1711)","Tayalisi 1711",0),
("O44",0,"(Ishak ibn","İshak ibn Rahaveyh 937",0),("O44","Zeyneb bint",0,0,0),("O50",0,0,0,0),("O51","Sabit",0,0,0),("O64",0,0,0,0),("O66",0,"(Ishak ibn","İshak ibn Rahaveyh 1300-1301",0),("O69",0,0,0,0),("O70","Hişam ibn Urva",0,0,0),("O71",0,0,0,0),("O72",0,0,0,0),("O73",0,0,0,0),
("O74","El-Hakem","(Abd ibn Humeyd","Abd ibn Humeyd 669",0),("O74","Humeyd ibn Abdurrahman",0,0,0),("O75",0,0,0,0),("O80",0,"(Humeydi 379)","Humeydi 379",QADR),("O80","Aişe radıyallahu",0,0,"c2or2et42"),("O83",0,0,0,0),("O84",0,0,0,0),("O85",0,0,0,0),
("O87",0,"(Humeydi 1260)","Humeydi 1260","c2or2ya38"),("O87","ibn Cureyç",0,0,"c2or2ne37"),("O88",0,0,0,0),("O89",0,0,0,0),
("Z1","Ebu Hureyra",0,0,0),("Z2",0,0,0,0),("Z3",0,0,0,0),("Z5",0,0,0,0),("Z7",0,0,0,0),("Z9",0,0,0,0),("Z10","Ebu Sait",0,0,0),("Z11",0,0,0,0),("Z14",0,0,0,0),("Z16",0,"(Humeydi 1094)","Humeydi 1094","c7zu3du3"),("Z16","Ukbe ibnul",0,0,"auto"),
("Z31",0,0,0,0),("Z33",0,"(Ebu Ye","Ebu Ya'la 5280",0),("Z33","Enes ibn Malik",0,0,0),("Z34",0,0,0,0),("Z35",0,0,0,0),("Z36",0,"(Buhârî, Edebul","Buhari, Edebu'l-Müfred 254","c7zu3eg9"),("Z36","Bize Ebu Kureyb",0,0,"auto"),
("Z37",0,"(İshak ibn","İshak ibn Rahaveyh 83","auto"),("Z37","Ebun-Nadr","(Abdullah ibnul-Mübarek","Abdullah ibnul-Mübarek 39","auto"),("Z37","Bize Süleyman",0,0,"auto"),("Z39",0,0,0,0),("Z41",0,0,0,0),("Z44","Enes radıyallahu",0,0,0),("Z46",0,0,0,0),("Z57",0,0,0,0),("Z65",0,0,0,0),
("Z66",0,"(İshak ibn","İshak ibn Rahaveyh 1548","c7zu3mo31"),("Z66","Sehl ibn Sa'd",0,0,"auto"),("Z69",0,0,0,0),("Z71",0,0,0,0),("Z72",0,0,0,0),("Z74",0,0,0,0),("Z75","Bize Asım",0,0,0),("Z77",0,0,0,0),("Z82","Ebu Osman en",0,0,0),("Z83",0,0,0,0),("Z84","Abdir-Rahman",0,0,0),("Z87",0,0,0,0),("Z90",0,0,0,0),("Z91",0,0,0,0)]
AR = re.compile(r"[؀-ۿﭐ-ﻼ]")
def clean(t, ocr):
    t = "\n".join(l for l in t.split("\n") if len(AR.findall(l)) < 6)
    if ocr:
        t = re.sub(r"(?m)^\s*(?:[iIl¿|*']|‚)\s*(?=[\"' ]?[A-ZÖÇŞİÜ])", '"', t) if re.search(r"(?m)^\s*(?:[iIl¿|*]|‚)\s+['\"]?[A-ZÖÇŞİÜ]", t) else t
        t = re.sub(r"(?<=[.!?…])i(?=\s|$|\")", '"', t); t = t.replace("‚", ",").replace("¿'", '"').replace("¿", '"'); t = re.sub(r"\bIbn\b", "İbn", t); t = re.sub(r"\bIshak", "İshak", t)
    if ocr:
        for a, b in (("dedi: i ", 'dedi: "'), ("dedi:i ", 'dedi:"'), ("dedi:l ", 'dedi:"'), ("\ni ibn", '\n"İbn'), ("veriliri.", 'verilir".'), ("kastediyordui", 'kastediyordu"'), ("geliyor? i", 'geliyor? "'), ("ebi eleme", "ebi Seleme"), ("radıyallahu ahudan", "radıyallahu anhudan"), ("Sabit ten, Enes ten", "Sabit'ten, Enes'ten"), ("Nafi den", "Nafi'den"), ("Şakik ten", "Şakik'ten"), ("Cibriil", "Cibril"), ("salla lahu", "sallallahu"), ("anh a ilave", "anha ilave"), ("istiyoridu", "istiyordu"), ("miydi?i", 'miydi?"'), ("sevimli olanıid", "sevimli olanı")): t = t.replace(a, b)
    t = t.replace('* Halbuki', 'Halbuki').replace('*"', '"').replace(' *"', ' "')
    t = re.sub(r"\n\s*[./]\s*(?=\n|$)", ".", t)
    t = re.sub(r"[ \t]*\n[ \t]*", "\n", t).strip()
    # PDF sətir bölünməsi: cümlə ortasında birləşdir
    o = []
    for l in t.split("\n"):
        if o and not re.search(r"[.!?:;\"”}»]$", o[-1]) : o[-1] += " " + l
        else: o.append(l)
    t = re.sub(r"(\([^()\n]{3,40}\d[^()\n]*\)\.?) (?=[-A-ZÇĞİÖŞÜ])", r"\1\n", "\n".join(o))
    for _ in range(3): t = re.sub(r"[\s(,./\"]*(?:Eb[uû] Be?k[ei]?r|İmam|S[uü]nen|Sünen)\s*$", "", t)
    return re.sub(r"[\s(]+$", "", re.sub(r" {2,}", " ", t)).lstrip("- )")
out, dup = [], []
myt = [(set(re.findall(r"[a-zçğıöşüâîû]{4,}", o["text"].lower())), o["keys"][0]) for o in S]
for k, st, en, cite, ch in P:
    x = F[k]; t = x["seg"]
    if st: assert st in t, (k, st, t[:120]); t = t[t.index(st):]
    if en: assert en in t, (k, en); t = t[:t.index(en)]
    src = cite or f"{x['cite'][0]} {x['cite'][1]}"
    if not cite and tuple(x["cite"]) in have and k not in ("I37", "H17", "Z34"): dup.append((k, src, "eyni sitat")); continue
    c = clean(t, k[0] == "O")
    w = set(re.findall(r"[a-zçğıöşüâîû]{4,}", c.lower()))
    b = max(((len(w & a) / max(1, min(len(w), len(a))), kk) for a, kk in myt if len(a) > 8), default=(0, ""))
    if b[0] > .8 and k != "H24": dup.append((k, src, b)); continue
    chap = x["ch"]
    if ch == "auto" or x["how"] == "?" and not ch:
        bk = {"K": "c5qu7", "I": "c4em3", "H": "c4he4", "O": "c2or2", "Z": "c7zu3"}[k[0]]
        top = [(round(v, 2), H[E.d["hadiths"][i]["id"]]["chapter_slug"]) for i, v in E.sims(t).most_common(40)]; tb = [z for z in top if z[1].startswith(bk)]
        print("AUTO", k, src, top[0], CH[top[0][1]]["name"][:50], "| kitabda", tb[0] if tb else None, tb and CH[tb[0][1]]["name"][:50]); chap = (tb or top)[0][1]
    elif ch: chap = ch
    out.append(dict(key=k, text=c + f"\n({src})", src=src, ch=chap))
print(len(out), "dublikat", dup)
old = {o["ch"] for o in S}
for c in sorted({o["ch"] for o in out} - old): print("YENİ BAB", c, CH[c]["chapter_no"], CH[c]["name"].replace("\n", " "), [o["key"] for o in out if o["ch"] == c])
json.dump(out, open(O + "/file_selected.json", "w"), ensure_ascii=False, indent=1)
