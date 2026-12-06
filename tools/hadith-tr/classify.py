#!/usr/bin/env python3
"""scrape_telegram.py çıxışını hədis / hədis ehtimalı / digər qruplarına ayırır.

İstifadə: python3 -I tools/hadith-tr/classify.py tools/hadith-tr/out/muminlerinyolu.json tools/hadith-tr/out
Ərəbcə «təqdimat formaları» (ﻋﻦ kimi) NFKC ilə adi hərflərə çevrilir; mətn başqa dəyişdirilmir.
"""
import json, re, sys, unicodedata, collections

BOOKS = [  # (regex, normal ad)
    (r"Buhar[iıî]̇?", "Buhari"), (r"M[uü]slim", "Müslim"), (r"Ahm[ae]d", "Ahmed"),
    (r"Tirmiz[iî]", "Tirmizi"), (r"Eb[uû] ?D[aâ]v[uûy]d", "Ebu Davud"), (r"N[eə]sa[iî]", "Nesai"),
    (r"[İI]̇?bn[ -]?Mac[eə]", "İbn Mace"), (r"Muvatta", "Malik"), (r"Malik", "Malik"),
    (r"Darim[iî]", "Darimi"), (r"Beyhak[iî]", "Beyhaki"), (r"Taberan[iî]", "Taberani"),
    (r"[İI]̇?bn Hibban", "İbn Hibban"), (r"[İI]̇?bn Huzeyme", "İbn Huzeyme"),
    (r"[İI]̇?bn Ebi Şeybe", "İbn Ebi Şeybe"), (r"Eb[uû] Ya.?la", "Ebu Ya'la"),
    (r"Edeb.?ul.?M[uü]fred", "Edebu'l-Müfred"), (r"Bezzar", "Bezzar"), (r"Hakim", "Hakim"),
]
CITE = re.compile(r"(" + "|".join(b for b, _ in BOOKS) + r")[^\n\d]{0,25}?(\d{1,5})", re.I)
NARR = re.compile(r"Resul|Rasul|Rasūl|Nebi|Peygamber|ﷺ|sallallahu|\(sav\)|aleyhi ve sellem"
                  r"|رسول الله|النبي|صلى الله عليه", re.I)
ARABIC = re.compile(r"[؀-ۿ]")


def book_name(raw):
    for rx, name in BOOKS:
        if re.fullmatch(rx, raw, re.I):
            return name
    return raw


def main(src, outdir):
    posts = json.load(open(src, encoding="utf-8"))["posts"]
    groups = collections.defaultdict(list)
    for p in posts:
        t = unicodedata.normalize("NFKC", p["text"]) if p["text"] else ""
        rec = {"id": p["id"], "url": f"https://t.me/muminlerinyolu/{p['id']}", "date": p["date"],
               "text": t, "media": p["media"]}
        if not t:
            groups["media_only"].append(rec); continue
        sources, seen = [], set()
        for m in CITE.finditer(t):
            key = (book_name(m.group(1)), int(m.group(2)))
            if key not in seen:
                seen.add(key); sources.append({"book": key[0], "no": key[1]})
        rec["sources"] = sources
        rec["has_arabic"] = bool(ARABIC.search(t))
        rec["maybe_split"] = len(t) >= 4000  # Telegram 4096 limiti — davamı növbəti yazıda ola bilər
        if sources:
            groups["hadith"].append(rec)
        elif NARR.search(t):
            groups["hadith_unsourced"].append(rec)
        else:
            groups["other"].append(rec)
    for k, v in groups.items():
        with open(f"{outdir}/{k}.json", "w", encoding="utf-8") as f:
            json.dump(v, f, ensure_ascii=False, indent=1)
        print(f"{len(v):5}  {k}.json")
    bc = collections.Counter(s["book"] for r in groups["hadith"] for s in r["sources"][:1])
    print("ilk mənbəyə görə:", ", ".join(f"{b} {n}" for b, n in bc.most_common()))
    print("4000+ simvol (bölünmüş ola bilər):", sum(r.get("maybe_split", False) for v in groups.values() for r in v))


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
