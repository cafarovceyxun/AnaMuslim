#!/usr/bin/env python3
"""out/file_selected.json-u canlı my1 cildinə əlavə edən SQL (yalnız əlavə; babları Muheymin sırasına görə yenidən nömrələyir)."""
import json, sys, collections
O = sys.argv[1]; HERE = __file__.rsplit("/", 1)[0]; V = "my1"
CH = {c["slug"]: c for c in json.load(open(O + "/muheymin.json"))["chapters"]}
def names(f):
    m, order, b = {}, [], None
    for l in open(HERE + "/" + f, encoding="utf-8"):
        l = l.strip().replace("[s]", "sallallahu aleyhi ve sellem")
        if l.startswith("## "): b = l.split(" ", 2)[1]; order.append(b)
        elif " | " in l and not l.startswith("#"): k, v = l.split(" | ", 1); m[b + k] = v
    return m, order
N0, order = names("names_tr.txt"); N1, _ = names("names_tr_files.txt")
old = {o["ch"] for o in json.load(open(O + "/selected.json"))}; F = json.load(open(O + "/file_selected.json"))
q = lambda s: "'" + s.replace("'", "''") + "'"
slug, sql, nb = {}, ["\\set ON_ERROR_STOP on", "begin;"], 0
newc = 0
for bk in order:
    chs = sorted((c for c in old if CH[c]["book_slug"] == bk), key=lambda c: CH[c]["chapter_no"])
    if not chs: continue
    nb += 1; bs = f"{V}b{nb:02d}"
    for i, c in enumerate(chs, 1): slug[c] = f"{bs}c{i:02d}"
    add = sorted({o["ch"] for o in F if CH[o["ch"]]["book_slug"] == bk} - set(chs), key=lambda c: CH[c]["chapter_no"])
    if not any(CH[o["ch"]]["book_slug"] == bk for o in F): continue
    for c in chs: sql.append(f"do $$ begin if not exists (select 1 from hadith_chapter where slug={q(slug[c])} and name={q(N0[c])}) then raise exception 'bab uygun deyil {slug[c]}'; end if; end $$;")
    for j, c in enumerate(add, len(chs) + 1): slug[c] = f"{bs}c{j:02d}"
    for no, c in enumerate(sorted(chs + add, key=lambda c: CH[c]["chapter_no"]), 1):
        if c in add: newc += 1; sql.append(f"insert into hadith_chapter (slug,book_slug,chapter_no,name) values ({q(slug[c])},{q(bs)},{no},{q(N1[c])});")
        else: sql.append(f"update hadith_chapter set chapter_no={no}, updated_at=now() where slug={q(slug[c])} and chapter_no<>{no};")
for o in F:
    s = slug[o["ch"]]
    sql.append(f"insert into hadith (chapter_slug,hadith_no,text_ar,text_az,source,note) values ({q(s)},(select coalesce(max(hadith_no),0)+1 from hadith where chapter_slug={q(s)}),'',{q(o['text'])},{q(o['src'])},null);")
sql.append(f"update hadith h set chapter_no=c.chapter_no, updated_at=now() from hadith_chapter c where c.slug=h.chapter_slug and h.chapter_slug like '{V}b%' and h.chapter_no is distinct from c.chapter_no;")
sql.append(f"do $$ begin if (select count(*) from hadith where chapter_slug like '{V}b%')<>{547 + len(F)} or (select count(*) from hadith_chapter where slug like '{V}b%')<>{325 + newc} or (select count(*) from hadith where chapter_slug not like '{V}b%')<3998 or exists (select 1 from hadith_chapter where slug like '{V}b%' group by book_slug,chapter_no having count(*)>1) then raise exception 'say uygun deyil'; end if; end $$;")
sql.append("commit;"); open(O + "/append.sql", "w").write("\n".join(sql) + "\n"); print(len(F), "hədis,", newc, "yeni bab")
print(collections.Counter(CH[o["ch"]]["book_slug"] for o in F))
