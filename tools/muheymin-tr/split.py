#!/usr/bin/env python3
"""out/source.json → out/in/<kitab>-NN.txt hissələri (~24 min simvol AZ). Mövcud hissələr yenidən bölünmür.

İstifadə: python3 tools/muheymin-tr/split.py
"""
import json
from lib import *

LIMIT = 24000


def main():
    d = load()
    chap = {c["slug"]: c for c in d["chapters"]}; sub = {s["slug"]: s for s in d["subs"]}
    book = {b["slug"]: b for b in d["books"]}
    (OUT / "in").mkdir(exist_ok=True); (OUT / "tr").mkdir(exist_ok=True)
    plan, auto = {}, 0
    order = lambda h: (chap[h["chapter_slug"]]["chapter_no"], (sub.get(h["sub_chapter_slug"]) or {}).get("sub_chapter_no", 0), h["hadith_no"] or 0, h["id"])
    for bslug in sorted(book, key=lambda s: (s[:2], book[s]["book_no"])):
        if bslug in HELD_BOOKS:
            continue
        rows = sorted((h for h in d["hadiths"] if chap[h["chapter_slug"]]["book_slug"] == bslug), key=order)
        cur, size, n, last = [], 0, 0, None
        def flush():
            nonlocal cur, size, n, last
            if not cur: return
            n += 1; name = f"{bslug}-{n:02d}"
            p = OUT / "in" / f"{name}.txt"
            plan[name] = [h["id"] for h in cur]
            body, last_c = [f"# {book[bslug]['name']}"], None
            for h in cur:
                c = (h["chapter_slug"], h["sub_chapter_slug"])
                if c != last_c:
                    body.append(f"# Bab: {clean(chap[c[0]]['name'])}" + (f" / {clean(sub[c[1]]['name'])}" if c[1] in sub else "")); last_c = c
                body.append(f"=== {h['id']}\n[AZ]\n{clean(h['text_az'])}")
                if clean(h["text_ar"]): body.append(f"[AR]\n{clean(h['text_ar'])}")
                if clean(h["source"]) and source_auto(h["source"]) is None: body.append(f"[SRC]\n{clean(h['source'])}")
                if clean(h["note"]): body.append(f"[NOTE]\n{clean(h['note'])}")
            p.write_text("\n".join(body) + "\n", encoding="utf-8")
            cur, size, last = [], 0, None
        for h in rows:
            l = len(h["text_az"] or "") + len(h["note"] or "")
            if cur and size + l > LIMIT: flush()
            cur.append(h); size += l
            auto += bool(clean(h["source"])) and source_auto(h["source"]) is not None
        flush()
    (OUT / "plan.json").write_text(json.dumps(plan, indent=0), encoding="utf-8")
    print(len(plan), "hissə;", sum(map(len, plan.values())), "sətir; avtomatik mənbə", auto,
          "; əl ilə", sum(bool(clean(h["source"])) and source_auto(h["source"]) is None for h in d["hadiths"]))


if __name__ == "__main__":
    main()
