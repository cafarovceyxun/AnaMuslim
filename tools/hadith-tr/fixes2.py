#!/usr/bin/env python3
"""İkinci düzəliş dəsti: bölmə, köçürmə, mənbə, dublikat → out/fixes2.sql"""
import json, re, sys
O = sys.argv[1]; D = json.load(open(O + "/backup_my1_pre_fixes2_2026-11-24.json")); H = {h["id"]: h for h in D["h"]}; C = {c["slug"]: c for c in D["ch"]}
P = json.load(open(O + "/pairs.json")); m2 = {o["mch"]: o["my"] for o in P}
mc = json.load(open(O + "/muheymin.json")); CN = {c["slug"]: c["chapter_no"] for c in mc["chapters"]}
q = lambda s: "$t$" + s + "$t$"
S = ["\\set ON_ERROR_STOP on", "begin;"]
def upd(i, **kw):
    S.append("do $$ declare n int; begin update hadith set " + ", ".join(f"{k}={q(v) if isinstance(v, str) else v}" for k, v in kw.items()) + f", updated_at=now() where id={i} and text_az=$o${H[i]['text_az']}$o$; get diagnostics n=row_count; if n<>1 then raise exception 'metn deyisib {i}'; end if; end $$;")
# 1) 5693
t = H[5693]["text_az"]; k = t.index("(Humeydi 103)") + len("(Humeydi 103)"); a, b = t[:k].strip(), t[k:].strip()
assert b.startswith("Ebu Muhelleb") and a.startswith("Abdullah İbn Mesud"); nv = m2["c1na4na44"]; print("namaz vaxtları:", nv, C[nv]["name"])
upd(5693, text_az=b)
S.append(f"insert into hadith (chapter_slug,hadith_no,text_ar,text_az,source,note) values ('{nv}',(select max(hadith_no)+1 from hadith where chapter_slug='{nv}'),'',{q(a)},'Humeydi 103',null);")
# 2) 5314
kq = sorted((x for x in m2 if x.startswith("c4qu1")), key=lambda x: CN[x]); nxt = next(x for x in kq if CN[x] > 49); bs = m2[nxt][:6]; last = max(int(s[-2:]) for s in C if s.startswith(bs)) + 1; nc = f"{bs}c{last:02d}"; pos = C[m2[nxt]]["chapter_no"]
print("yeni bab", nc, "əvvəl:", C[m2[nxt]]["name"], pos, "köhnə bab:", H[5314]["chapter_slug"], sum(h["chapter_slug"] == H[5314]["chapter_slug"] for h in D["h"]))
S += [f"update hadith_chapter set chapter_no=chapter_no+1, updated_at=now() where book_slug='{bs}' and chapter_no>={pos};", f"insert into hadith_chapter (slug,book_slug,chapter_no,name) values ('{nc}','{bs}',{pos},'Münafikun suresi hakkında gelenler babı');"]
upd(5314, chapter_slug=nc, hadith_no=1)
# 3-4) mənbələr
for i, old, new, src in ((5491, "(Buhari, 1892)", "(Müslim)", "Müslim"), (5492, "(Buhari, 1894)", "(Müslim)", "Müslim"), (5536, "(Buhari, 29)", "(Buhari, 2998)", H[5536]["source"].replace("Buhari 29", "Buhari 2998"))):
    assert H[i]["text_az"].count(old) == 1, (i, H[i]["text_az"][-60:]); upd(i, text_az=H[i]["text_az"].replace(old, new), source=src)
# 5) dublikatlar — yalnız bütün sitatları qalan sətirdə varsa
num = lambda t: set(re.findall(r"(\d{1,5})\)", t))
for d, keep in ():  # 5240, 5251: hədis silməsini trg_intercept_hadith_delete yalnız admin sessiyasında buraxır — tətbiqdən silinməlidir
    print("dublikat", d, "sitat", num(H[d]["text_az"]), "→", keep, num(H[keep]["text_az"]), "bab eyni:", H[d]["chapter_slug"] == H[keep]["chapter_slug"])
    if num(H[d]["text_az"]) <= num(H[keep]["text_az"]) and H[d]["chapter_slug"] == H[keep]["chapter_slug"]: S.append(f"delete from hadith where id={d} and text_az=$o${H[d]['text_az']}$o$;")
    else: print("  SİLİNMİR", d)
S.append("update hadith h set chapter_no=c.chapter_no from hadith_chapter c where c.slug=h.chapter_slug and h.chapter_slug like 'my1b%' and h.chapter_no is distinct from c.chapter_no;")
ndel = sum(s.startswith("delete from hadith where id") for s in S); n = len(H) + 1 - ndel
S.append(f"delete from hadith_chapter c where slug='{H[5314]['chapter_slug']}' and not exists (select 1 from hadith h where h.chapter_slug=c.slug);")
S.append(f"do $$ begin if (select count(*) from hadith where chapter_slug like 'my1b%')<>{n} or exists (select 1 from hadith_chapter c where slug like 'my1b%' and not exists (select 1 from hadith h where h.chapter_slug=c.slug)) or exists (select 1 from hadith_chapter where slug like 'my1b%' group by book_slug,chapter_no having count(*)>1) then raise exception 'say uygun deyil'; end if; end $$;")
S.append("commit;"); open(O + "/fixes2.sql", "w").write("\n".join(S) + "\n"); print("gözlənilən sətir", n, "silinən", ndel)
