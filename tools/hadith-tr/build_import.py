#!/usr/bin/env python3
"""selected.json + names_tr.txt + zəif hədis bəyanları → out/import.sql (cild `my1`). Yalnız əlavə edir: `my1` varsa dayanır.

Quruluş: Muheymin kitabı/babı (türkcə ad) → hədis; sonda ayrıca «Zayıf Hadislerin Beyanı» kitabı.
"""
import json, re, sys, unicodedata, collections
O = sys.argv[1]; HERE = __file__.rsplit("/", 1)[0]
VOL, VNAME, AUTHOR = "my1", "Müminlerin Yolu (Türkçe)", "t.me/muminlerinyolu"
DESC = "Telegram kanalından, sahibinin izniyle. Bab adları Muheymin'den çevrilmiştir."
NAMES, BOOKS, b = {}, collections.OrderedDict(), None
for l in open(HERE + "/names_tr.txt", encoding="utf-8"):
    l = l.strip().replace("[s]", "sallallahu aleyhi ve sellem")
    if l.startswith("## "): _, b, n = l.split(" ", 2); BOOKS[b] = n
    elif " | " in l and not l.startswith("#"): k, v = l.split(" | ", 1); NAMES[b + k] = v
CHNO = {c["slug"]: c["chapter_no"] for c in json.load(open(O + "/muheymin.json"))["chapters"]}
S = json.load(open(O + "/selected.json"))
P = {p["id"]: unicodedata.normalize("NFKC", p["text"]) for p in json.load(open(O + "/muminlerinyolu.json"))["posts"]}
def cut(i, start=None, end=None):
    t = P[i]
    if start: assert start in t, (i, start); t = t[t.index(start):]
    if end: assert end in t, (i, end); t = t[:t.index(end)]
    return t.strip()
# (başlıq, [yazı hissələri]) — mətn kanalın öz sözüdür, yalnız fiqh hökmü/polemika başlıqları kəsilib
WEAK = [("Yeni doğan çocuğa akika kesilmesi hadisi", [cut(34)]), ("Şaban ayının on beşinci gecesi hadisi", [cut(129, "Zayıf bir hadisin beyanı", "Not: Ramazan dışında")]),
 ("Mehdi hakkında gelen rivayetler", [cut(746, "1."), cut(747), cut(748), cut(749)]), ("Yanlış fetva verenin vebali hadisi", [cut(994)]), ("Kostantiniyye'nin fethi hadisi", [cut(995)]),
 ("Ayakta su içmenin yasaklandığı hadis", [cut(1008)]), ("Adiyy ibn Hatim hadisi (Tevbe, 31)", [cut(1016), cut(1017)]), ("Şehidin altı özelliği hadisi", [cut(1020)]),
 ("Her aydan üç gün (beyaz günler) orucu hadisi", [cut(1435)]), ("Rumlar insanların en çoğu olacak hadisi", [cut(1436)]), ("Şeytanın vesvesesi, meleğin telkini hadisi", [cut(1440)]),
 ("Rumlardan sonra Deccal'e sefer edeceksiniz hadisi", [cut(1448)]), ("Meşhur bir hadis (İbn Mace, Zührî - Ağarr rivayeti)", [cut(1468)]), ("Hasan el-Basrî'nin tokat rivayeti", [cut(1481)]),
 ("Cuma günü Kehf suresi okumak hadisi", [cut(1494), cut(1495)]), ("Gizli şirk - Deccal'den daha çok korktuğum hadisi", [cut(1847)]),
 ("Muaz'ın ictihad rivayeti", [cut(1848, "Muaz’ın (İbn Cebel"), cut(1849, "Bu hadisin isnadı sakıttır"), cut(1850), cut(1851)]), ("Ayetel Kürsi okumanın faziletine getirilen rivayet", [cut(1873), cut(1874), cut(1875)])]
q = lambda s: "null" if s is None else "'" + s.replace("\x00", "").replace("'", "''") + "'"
sql = ["\\set ON_ERROR_STOP on", "begin;", f"do $$ begin if exists (select 1 from hadith_volume where slug='{VOL}') or exists (select 1 from hadith where chapter_slug like '{VOL}b%') then raise exception 'my1 artiq var'; end if; end $$;",
       f"insert into hadith_volume (slug,name,author,description) values ({q(VOL)},{q(VNAME)},{q(AUTHOR)},{q(DESC)});"]
by = collections.defaultdict(list)
for o in S: by[o["ch"]].append(o)
nb = nc = nh = 0; lines = []
def hadith(cs, no, ar, text, src): sql.append(f"insert into hadith (chapter_slug,hadith_no,text_ar,text_az,source,note) values ({q(cs)},{no},{q(ar)},{q(text)},{q(src)},null);")
for bk, bname in BOOKS.items():
    chs = sorted((c for c in by if c.startswith(bk) and c in NAMES), key=lambda c: CHNO[c])
    if not chs: continue
    nb += 1; bs = f"{VOL}b{nb:02d}"; sql.append(f"insert into hadith_book (slug,volume_slug,book_no,name) values ({q(bs)},{q(VOL)},{nb},{q(bname)});")
    for i, c in enumerate(chs, 1):
        nc += 1; cs = f"{bs}c{i:02d}"; sql.append(f"insert into hadith_chapter (slug,book_slug,chapter_no,name) values ({q(cs)},{q(bs)},{i},{q(NAMES[c])});")
        for j, o in enumerate(sorted(by[c], key=lambda o: o["post"]), 1):
            nh += 1; hadith(cs, j, o["ar"], o["text"], ", ".join(f"{a} {n}" for a, n in o["cites"]))
    lines.append(f"{bname}: {len(chs)} bab, {sum(len(by[c]) for c in chs)} hədis")
nb += 1; nc += 1; bs = f"{VOL}b{nb:02d}"; cs = bs + "c01"
sql.append(f"insert into hadith_book (slug,volume_slug,book_no,name) values ({q(bs)},{q(VOL)},{nb},'Zayıf Hadislerin Beyanı');")
sql.append(f"insert into hadith_chapter (slug,book_slug,chapter_no,name) values ({q(cs)},{q(bs)},1,'Zayıf hadislerin beyanı');")
for j, (title, parts) in enumerate(WEAK, 1): hadith(cs, j, "", f"ZAYIF RİVAYET — {title}\n\n" + "\n".join(parts), "Zayıf rivayet")
lines.append(f"Zayıf Hadislerin Beyanı: 1 bab, {len(WEAK)} bəyan")
tot = nh + len(WEAK)
sql.append(f"do $$ begin if (select count(*) from hadith where chapter_slug like '{VOL}b%') <> {tot} or (select count(*) from hadith_book where volume_slug='{VOL}') <> {nb} or (select count(*) from hadith_chapter c join hadith_book b on b.slug=c.book_slug where b.volume_slug='{VOL}') <> {nc} then raise exception 'say uygun deyil'; end if; end $$;")
sql.append("commit;")
open(O + "/import.sql", "w", encoding="utf-8").write("\n".join(sql) + "\n")
assert nh == len(S), (nh, len(S))
print("\n".join(lines)); print(f"CƏMİ {nb} kitab, {nc} bab, {nh} hədis + {len(WEAK)} bəyan")
