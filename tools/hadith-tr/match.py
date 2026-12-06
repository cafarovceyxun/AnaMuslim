#!/usr/bin/env python3
"""Kanal yazılarındakı (kitab, nömrə) sitatlarını Muheymin hədislərindəki «(Əhməd-7571)» ilə tutuşdurur."""
import json, re, sys, collections
O = sys.argv[1]
AZ = {"Buhari": r"Bu[xh]ari", "Ahmed": r"Əhməd", "Müslim": r"M[uü]slim", "Malik": r"Malik|Muvatta|Muvəttə", "Tirmizi": r"Tirmizi",
      "Ebu Davud": r"Əbu Davud", "Nesai": r"N[əe]sai", "İbn Mace": r"[İi]bn Mac[əe]", "Darimi": r"Darimi",
      "İbn Ebi Şeybe": r"[İi]bn Əbi Şeyb[əe]", "İbn Hibban": r"[İi]bn Hibban", "Hakim": r"Hakim"}
d = json.load(open(O + "/muheymin.json", encoding="utf-8"))
idx = collections.defaultdict(list)
for h in d["hadiths"]:
    t = (h["text_az"] or "") + "\n" + (h["source"] or "")
    for k, rx in AZ.items():
        for m in re.finditer(r"(?:%s)\s*[-–—.,:№ ]{1,4}\s*(\d{1,5})" % rx, t):
            idx[(k, int(m.group(1)))].append(h)
if __name__ == "__main__":
    print("indeks", len(idx), collections.Counter(k for k, _ in idx).most_common())
    H = json.load(open(O + "/hadith.json", encoding="utf-8"))
    n = collections.Counter(); un = collections.Counter()
    for r in H:
        hit = [s for s in r["sources"] if (s["book"], s["no"]) in idx]
        first = (r["sources"][0]["book"], r["sources"][0]["no"]) in idx
        n["ilk mənbə" if first else "başqa mənbə" if hit else "yox"] += 1
        if not hit: un[r["sources"][0]["book"]] += 1
        if first:
            n["çox bab"] += len({h["chapter_slug"] for h in idx[(r["sources"][0]["book"], r["sources"][0]["no"])]}) > 1
    print(n, un.most_common())
