#!/usr/bin/env python3
"""Yoxlanışın təsdiqlənmiş düzəlişləri (id, köhnə, yeni) → out/fixes.sql + out/fixes.md. Hər «köhnə» canlı mətndə dəqiq 1 dəfə olmalıdır."""
import json, re, sys
O = sys.argv[1]; L = {r["id"]: r for r in json.load(open(O + "/live.json"))}
M = [ # hökm / mənanı dəyişən
 (5264, 'O dedi:" bu\nnamalumdur".(belli değildir)', 'O dedi: "Bundan kaçış var mı? (Kaza etmek şarttır)".', "qəza labüddür (بُدٌّ)"),
 (5264, 'O dedi:" Kaza etmeleri bilinmiyor".', 'O dedi: "Kaza etmek kaçınılmazdır".', "qəza labüddür"),
 (5245, "Azat ettiğini geri alan", "Hibesini (hediyesini) geri alan", "hibə (هبة)"),
 (5456, "Onlar zina yaptılar, adam öldürdüler", "Onlar hırsızlık yaptılar, adam öldürdüler", "سرقوا"),
 (5637, "amel etmedikleri sürece onlara geçmiştir", "amel etmedikleri veya konuşmadıkları sürece onlara geçmiştir", "«və ya danışmadıqca» düşüb"),
 (5654, "Vallahi, Muhammed’i asla inkâr etmem. Öleceğim, yeniden dirileceğim, sonra da diriltileceğim ve Cennet’e gireceğim\" dedim.\n O da: \"Sen öldürülüp yeniden diriltilecek misin? Ben diriltildiğimde çok malım olacak, o zaman senin borcunu öderim\" dedi", "Vallahi, Allah seni öldürüp sonra diriltinceye kadar (Muhammed’i) inkâr etmem\" dedim.\n O da: \"Öyleyse beni bırak öleyim, sonra diriltileyim; o zaman bana mal ve evlat verilecek, senin borcunu öderim\" dedi", "dirilən Xabbab yox, Asdır"),
 (5743, "Recm cezası, hamilelik veya itiraf durumu olduğunda, evli erkekler ve kadınlar hakkında Allah'ın kitabında yer alan bir hükümdür.", "Recm, Allah'ın kitabında, erkeklerden ve kadınlardan evli olduğu hâlde zina eden kimse hakkında, delil (beyyine), hamilelik veya itiraf bulunduğunda (sabit olan) bir haktır.", "«zina edən» və «dəlil» şərtləri düşüb"),
 (5789, "Allah'ın malına dalarlar(*)2 ,", "Allah'ın malına haksız yere dalarlar(*)2 ,", "«haqsız yerə» düşüb (بغير حق)"),
 (5749, "ellerimiz, ayağımız ve kamçılarımızla", "ellerimiz, ayakkabılarımız ve ridalarımızla", "نعالنا وأرديتنا"),
 (5723, "onların sakatatını ve derilerini", "onların çullarını ve derilerini", "çul (جلال), sakatat yox"),
 (5723, "sakatatını payladım", "çullarını payladım", "çul"),
 (5595, "Dabbe'nin Duhan vakti", "Dabbe'nin kuşluk (duha) vakti", "ضحى"),
 (5328, "Ebu Bekir minbere çıktığında Enes ibn Malik işitmiştir.\n Ebu Bekir önce teşehhüdü okudu ve şöyle dedi", "Enes ibn Malik, Ömer'i (Resulullah sallallahu aleyhi ve sellemin) minberine çıktığında işitmiştir.\n (Ömer) Ebu Bekir'den önce teşehhüdü okudu ve şöyle dedi", "danışan Ömərdir"),
 (5496, 'Adam: "Peki sonra kim"?\nRasulullah: " Sonra Babandır"', 'Adam: "Peki sonra kim"?\nRasulullah: "Annendir"\nAdam: "Peki sonra kim"?\nRasulullah: " Sonra Babandır"', "üç dəfə «ana»"),
 (5474, "‘Üç dirhem.’", "‘Üç dinar.’", "dinar"), (5474, "‘Evet, üç dirhem.’", "‘Evet, üç dinar.’", "dinar"),
 (5653, "iki fersah(tahmini 5760 metre) uzakta", "fersahın üçte ikisi kadar uzakta", "ثلثي فرسخ"),
 (5620, "elenmemiş buğdayı", "elenmemiş arpayı", "الشعير"),
 (5616, "Hatta 3 hilal gördüğümüz oluyordu(yani üç ay oluyordu)", "hatta iki ayda üç hilal gördüğümüz oluyordu", "في شهرين"),
 (5240, "iki defa bu cümleyi söyledim", "üç defa bu cümleyi söyledim", "üç dəfə"),
 (5556, "İki kişi onların üçüncüsü yanlarında olmadan hakkında gizlice konuşmasınlar", "İki kişi, (üçüncüleri olan) arkadaşlarını dışarıda bırakarak gizlice konuşmasınlar", "دون صاحبهما"),
 (5783, "bize de bugünlerde oruç tutmak", "bize de Nahr (Kurban bayramı) günü oruç tutmak", "يوم النحر"),
 (5757, "ona Kur'an'ı hatim ederdi", "onunla Kur'an'ı ders ederdi (karşılıklı okurdu)", "يدارسه"),
 (5748, "Nuayman ve Nuayman’ın oğlu", "Nuayman veya Nuayman’ın oğlu", "«və ya»"),
 (5743, "müezzin sustuğunda aşağı indi", "müezzin sustuğunda ayağa kalktı", "قام"),
 (5766, 'Aynı zamanda her ayın birkaç gününü oruç tutmadan iftar ettiğini de görmedim', 'Aynı zamanda birkaç gününü oruç tutmadan iftar ettiği bir ay da bilmedim', 'mənası tərs çevrilib'),
 # ad / istinad
 (5434, "Ebu Huzeyfe ve Zeyd ibn Halid", "Ebu Hureyre ve Zeyd ibn Halid", "ravi"),
 (5734, "Ben Abdullah ibn Avf'a sordum", "Ben Abdullah ibn Ebi Evfa'ya sordum", "ravi"),
 (5738, "Abdullah bin Şeddad dedi ki, 'Ömer bin Xattab (Allah ondan razı olsun) bana anlattı ki:'\"", "Ebu Ammar Şeddad dedi ki, bana Ebu Umame (Allah ondan razı olsun) anlattı ki:\"", "ravi"),
 (5747, "Huzran (adlı şahıs)", "Humran (adlı şahıs)", "ad"),
 (5300, "Hevâzinliler ve Benû Nadir birliğinin", "Hevâzinliler ve Benû Nasr birliğinin", "qəbilə"), (5300, "Hevâzinliler ve Benû Nadir birliği,", "Hevâzinliler ve Benû Nasr birliği,", "qəbilə"),
 (5469, "(Bakara Suresi, 2:174)", "(Âl-i İmrân Suresi, 3:77)", "ayə istinadı"),
 (5391, "seni onunla evlenirdik", "seni onunla evlendirdik", "Əhzab 37"),
 # təmizlik
 (5310, "Bu cümle Ata ibn Ebi Rebah'ın kendi sözüdür, kendi fehmidir, hiçbir şer'i hüküm taşımaz; Rasulullah (صلى الله عليه وسلم)'in verdiği emirler icra olunmak içindir, terk olunmak için değil..\n", "", "şərh"),
 (5821, "beni bir kötüye bağlayacaksın,\n" if "beni bir kötüye bağlayacaksın,\n" in L[5821]["text_az"] else "beni bir kötüye bağlayacaksın,", "beni bir kütüğe bağlayacaksın,", "kütük"),
 (5821, "benden bir ok akacaksın", "sadağımdan bir ok alacaksın", "ox"),
]
t = L[5201]["text_az"]; i = t.index("(أحمد - ٧٨٨٤)"); j = t.index("(Ahmed, 7884)", i); M.append((5201, t[i:j], "", "ərəbcə qalıq"))
for r in L.values():  # kəsmə skriptinin qalıqları
    for m in re.finditer(r"[\s​]*\((?:​)?\s*(?:Eb[uû] Be?k[ei]?r|Ebu Beker|İmam|S[uü]nen|Sünen)\s*(?=\n\()", r["text_az"], re.I): M.append((r["id"], m.group(0), "", "yarımçıq mənbə qalığı"))
new = {}; ok = []
for id_, a, b, why in M:
    cur = new.get(id_, L[id_]["text_az"])
    if cur.count(a) != 1: print("UYĞUN DEYİL", id_, cur.count(a), repr(a[:80])); continue
    new[id_] = cur.replace(a, b); ok.append((id_, a, b, why))
q = lambda s: "'" + s.replace("'", "''") + "'"
sql = ["\\set ON_ERROR_STOP on", "begin;"]
for id_, n in sorted(new.items()):
    sql.append(f"do $$ declare n int; begin update hadith set text_az={'$t$'+n+'$t$'}, updated_at=now() where id={id_} and text_az={'$o$'+L[id_]['text_az']+'$o$'} and chapter_slug like 'my1b%'; get diagnostics n=row_count; if n<>1 then raise exception 'metn deyisib {id_}'; end if; end $$;")
NC = "my1b30c46"
sql += ["update hadith_chapter set chapter_no=chapter_no+1, updated_at=now() where book_slug='my1b30' and chapter_no >= (select chapter_no from hadith_chapter where slug='my1b30c31');",
 f"insert into hadith_chapter (slug,book_slug,chapter_no,name) select '{NC}','my1b30',chapter_no-1,'Cennet ve cehennemin yakın olması babı' from hadith_chapter where slug='my1b30c31';",
 f"update hadith set chapter_slug='{NC}', hadith_no=1, updated_at=now() where id=5796;",
 "update hadith set chapter_slug='my1b28c03', hadith_no=(select max(hadith_no)+1 from hadith where chapter_slug='my1b28c03'), updated_at=now() where id=5668;",
 "delete from hadith_chapter where slug='my1b31c07' and not exists (select 1 from hadith where chapter_slug='my1b31c07');",
 "update hadith_chapter set chapter_no=chapter_no-1, updated_at=now() where book_slug='my1b31' and chapter_no>7;",
 "update hadith h set chapter_no=c.chapter_no from hadith_chapter c where c.slug=h.chapter_slug and h.chapter_slug like 'my1b%' and h.chapter_no is distinct from c.chapter_no;",
 "do $$ begin if (select count(*) from hadith where chapter_slug like 'my1b%')<>651 or (select count(*) from hadith_chapter where slug like 'my1b%')<>360 or exists (select 1 from hadith_chapter where slug like 'my1b%' group by book_slug,chapter_no having count(*)>1) or exists (select 1 from hadith_chapter c where slug like 'my1b%' and not exists (select 1 from hadith h where h.chapter_slug=c.slug)) then raise exception 'say uygun deyil'; end if; end $$;"]
sql.append("commit;"); open(O + "/fixes.sql", "w").write("\n".join(sql) + "\n")
open(O + "/fixes.md", "w").write("# my1 düzəlişləri\n\n" + "\n".join(f"- **{i}** — {w}\n  - köhnə: `{a.strip()[:400]}`\n  - yeni: `{b.strip()[:400] or '(silinir)'}`" for i, a, b, w in ok))
print(len(ok), "düzəliş,", len(new), "hədis;", "qalıq:", sum(w.startswith("yarım") for *_, w in ok))
