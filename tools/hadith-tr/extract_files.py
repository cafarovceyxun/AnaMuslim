#!/usr/bin/env python3
"""Kanalın Muheymin PDF-lərindən my1-də olmayan hədisləri çıxarır → out/file_candidates.json (oxunub təsdiqlənməlidir)."""
import re, sys, json
R = __file__.rsplit("/", 1)[0]; sys.path.insert(0, R); O = sys.argv[1]
import extract as E
d = E.d; BK = {c["slug"]: c["book_slug"] for c in d["chapters"]}; CH = {c["slug"]: c for c in d["chapters"]}; H = {h["id"]: h for h in d["hadiths"]}
C = {r["key"]: r for r in json.load(open(O + "/candidates.json"))}; S = json.load(open(O + "/selected.json"))
have = {C[k]["hid"] for o in S for k in o["keys"]}
FILES = [("oruc_kitabi.pdf.ocr.txt", "c2or2"), ("kurbanlıklar_kitabı_tr.pdf.txt", "c5qu7"), ("İMARA-KİTABI.pdf.txt", "c4em3"), ("Zühd ve Rikak Kitabı.pdf.txt", "c7zu3"), ("Had ve Cezalar.pdf.txt", "c4he4")]
out = []
for f, b in FILES:
    t = open(f"{O}/files_txt/{f}", encoding="utf-8").read(); t = re.sub(r"\s*\x0c?\s*\[səhifə \d+\]\s*", "\n", t)
    prev = 0; n = 0
    for m in E.CITE.finditer(t):
        seg = t[prev:m.start()]; prev = m.end(); n += 1
        if len(seg.strip()) < 40: continue
        c0 = (E.canon(m.group(1)), int(m.group(2))); sm = E.sims(seg)
        c = {h["id"] for h in E.idx.get(c0, []) if BK.get(h["chapter_slug"]) == b}
        if c: hid = max(c, key=lambda i: sm[E.pos[i]]); how = "nömrə"; sc = sm[E.pos[hid]]
        else:
            i, sc = sm.most_common(1)[0]; hid = d["hadiths"][i]["id"]; how = "mətn" if sc > .3 and BK.get(H[hid]["chapter_slug"]) == b else "?"
        out.append(dict(f=f[:8], n=n, seg=seg.strip(), cite=c0, hid=hid, how=how, score=round(sc, 2), ch=H[hid]["chapter_slug"], have=hid in have))
json.dump(out, open(O + "/file_candidates.json", "w"), ensure_ascii=False, indent=1)
