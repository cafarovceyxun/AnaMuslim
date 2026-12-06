#!/usr/bin/env python3
"""Bütün sətirlər (hazır + qalan + saxlanılan) bir JSON və bir CSV-də.  python3 export.py [qovluq=~/Desktop]"""
import csv, json, sys, datetime
from lib import *

out = Path(sys.argv[1]) if len(sys.argv) > 1 else Path.home() / "Desktop"
d = load()
plan = json.loads((OUT / "plan.json").read_text())
rev = set((OUT / "reviewed.txt").read_text().split())
part, tr = {}, {}
for n, ids in plan.items():
    for i in ids: part[i] = n
    p = OUT / "tr" / f"{n}.txt"
    if p.exists(): tr.update(parse(p.read_text(encoding="utf-8")))
title = {}
for p in sorted((OUT / "tr").glob("titles-*.txt")):
    title.update(l.split("\t", 1) for l in p.read_text(encoding="utf-8").splitlines() if "\t" in l)
V, B, C, S = ({x["slug"]: x for x in d[k]} for k in ("volumes", "books", "chapters", "subs"))


def status(i, slug):
    if slug in HELD_BOOKS: return "saxlanılıb"
    if i in tr: return "hazır" if part[i] in rev else "ikinci oxunuş gözləyir"
    return "çevrilməyib"


rows = []
for h in d["hadiths"]:
    c = C[h["chapter_slug"]]; b = B[c["book_slug"]]; v = V[b["volume_slug"]]; s = S.get(h["sub_chapter_slug"]) or {}
    t = tr.get(h["id"], {}); no = re.match(r"-?\s*(\d+)\s*[.\-]", clean(h["text_az"]))
    st = status(h["id"], b["slug"])
    rows.append({
        "id": h["id"], "status": st, "hadith_number": int(no.group(1)) if no else None, "volume_slug": v["slug"], "volume_no": int(v["slug"][1:]),
        "book_no": b["book_no"], "book_slug": b["slug"], "book_az": clean(b["name"]), "book_tr": title.get("b:" + b["slug"], ""),
        "chapter_no": c["chapter_no"], "chapter_slug": c["slug"], "chapter_az": clean(c["name"]), "chapter_tr": title.get("c:" + c["slug"], ""),
        "sub_chapter_no": s.get("sub_chapter_no"), "sub_chapter_slug": s.get("slug", ""), "sub_chapter_az": clean(s.get("name")),
        "sub_chapter_tr": title.get("s:" + s["slug"], "") if s else "", "hadith_no": h["hadith_no"],
        "text_ar": clean(h["text_ar"]), "text_az": clean(h["text_az"]), "text_tr": t.get("text", ""),
        "source_az": clean(h["source"]), "source_tr": (t.get("src") or source_auto(h["source"]) or "") if t else "",
        "note_az": clean(h["note"]), "note_tr": t.get("note", ""), "flag_az": t.get("flag", ""), "part": part.get(h["id"], ""),
    })
rows.sort(key=lambda r: (r["volume_no"], r["book_no"], r["chapter_no"], r["sub_chapter_no"] or 0, r["hadith_no"] or 0, r["id"]))
cnt = {}
for r in rows: cnt[r["status"]] = cnt.get(r["status"], 0) + 1
titles = [{"key": k, "status": "çevrilib, oxunuş gözləyir" if k in title else ("saxlanılıb" if held else "çevrilməyib"), "az": clean(x["name"]), "ar": clean(x.get("name_ar")), "tr": title.get(k, "")}
          for pre, coll, hb in (("v", V, lambda x: None), ("b", B, lambda x: x["slug"]), ("c", C, lambda x: x["book_slug"]), ("s", S, lambda x: C[x["chapter_slug"]]["book_slug"]))
          for x in coll.values() for k, held in [(f"{pre}:{x['slug']}", hb(x) in HELD_BOOKS)]]
tc = {}
for t in titles: tc[t["status"]] = tc.get(t["status"], 0) + 1
meta = {"name": "Muheymin — türkcə tərcümə", "exported": datetime.datetime.now().isoformat(timespec="minutes"), "rows": len(rows), "status_counts": cnt, "title_counts": tc}
(out / "Muheymin-turkce.json").write_text(json.dumps({"meta": meta, "titles": titles, "hadiths": rows}, ensure_ascii=False, indent=1), encoding="utf-8")
with open(out / "Muheymin-turkce.csv", "w", encoding="utf-8-sig", newline="") as f:
    w = csv.DictWriter(f, fieldnames=list(rows[0])); w.writeheader(); w.writerows(rows)
print(json.dumps(meta, ensure_ascii=False, indent=1))
