#!/usr/bin/env python3
"""«Zayıf Şefaat hadisi.pdf» OCR-i (səhifə şəkilləri ilə tutuşdurulub) → out/sefaat.sql + out/sefaat.txt."""
import re, sys
O = sys.argv[1]; t = open(O + "/files_txt/Zayıf Şefaat hadisi.pdf.ocr.txt", encoding="utf-8").read()
FIX = [("isleyenlerine aittir.\" Hadisinin", "işleyenlerine aittir.\" Hadisinin"), ("Lafız Imam", "Lafız İmam"), ("(imam Ahmed'de", "(İmam Ahmed'de"), ("Hureys, Eş'as", "Hureys , Eş'as"), ("tahdis etti .'\n", "tahdis etti .(1)\n"), ("kimsedir.2\n", "kimsedir.(2)\n"), ("Sadece Üç hadis rivayet etmiştir.\n", "Sadece Üç hadis rivayet etmiştir.(3)\n"),
 ("El-Bennâninin", "El-Bennâni'nin"), ("tahdis\nettı", "tahdis\netti"), ("Tandis ettı", "Tahdis etti"), ("Sabit'ten4\nZıkret", "Sabit'ten(4)\nZikret"), ("hadisi șu", "hadisi şu"), ("Izdırab", "Izdırab"), ("Ebu Cenab '-Ken", "Ebu Cenab -Ken"), ("ederek- & dedi", "ederek-(5) dedi"), ("demiş ki\nHadisi", "demiş ki :\nHadisi"),
 ("Er-akkaşinin Enes Radıyallahu antan", "Er-Rakkaşinin Enes Radıyallahu anh'tan"), ("bir kılmda vardırki", "bir ksıımda vardırki"), ("(Sözünü bitirince)", "(Sözünü bitiirince)"), ("Er-akkaştan", "Er-Rakkaştan"), ("rivayet etmiştir. 8\n", "rivayet etmiştir.(8)\n"), ("demişlerdir. °\n", "demişlerdir.(9)\n"), ("EI-Mürrinin", "El-Mürrinin"), ("rivayet etti. 1°\n", "rivayet etti.(10)\n"),
 ("edilmezi demiştir", "edilmez \" demiştir"), ("hadislerdir. \"11\n", "hadislerdir. \"(11)\n"), ("demiştir. 12\n", "demiştir.(12)\n"), (": 'Züheyr b.", ": \"Züheyr b."), ("vardır.i\n", "vardır.\"\n"), ("Es-Setiyani,\nNafi'den", "Es-Sehtiyani,\nNafii'den"), ("tahdis etti. 13\n", "tahdis etti.(13)\n"), ("Hakkında i O kaviyy", "Hakkında \"O kaviyy"), ("görmemiştir. 14 Buhari", "görmemiştir.(14) Buhari"), ("zikretmiştir. 15\n", "zikretmiştir.(15)\n"),
 ("görmezdimi Buhari", "görmezdim\" Buhari"), ("yere serdiğini", "yere serpdiğini"), ("\" Nebi Sallahu aleyhi ve sellem\nVadide", "\"Nebi Sallahu aleyhi ve sellem\nVadide"), ("15 = ikmali", "15 = İkmali"),
 ("koşulmasını istemez.", "koşulmasını bağışlamaz.")]  # sonuncu PDF-in ayə səhvidir (Nisa 48), istifadəçi təsdiqi ilə
for a, b in FIX:
    assert a in t, a; t = t.replace(a, b)
t = re.sub(r"\n*\[səhifə \d+\]\n*", "\n", t); t = t.split("OVE AHİRU")[0]
t = re.sub(r"\bIbn", "İbn", t); t = re.sub(r"\bIsnad", "İsnad", t); t = re.sub(r"\bIlelut", "İlelut", t)
for a, b in (("Imamların", "İmamların"), ("Ibrahim", "İbrahim"), ("Ikiside", "İkiside"), ("Içinde", "İçinde"), ("Ismail", "İsmail"), ("Ithafuş", "İthafuş"), ("Şuabul-\nIman", "Şuabul-\nİman")): t = t.replace(a, b)
t = re.sub(r"(?m) ?:?\s*L$", " :", t).replace("tariki : :", "tariki :")
t = re.sub(r"[ \t]*[:;.]?[ \t]*==>[ \t]*\.?", ":", t); t = t.replace("\nibni Adiyyde", "\nİbni Adiyyde")
body, notes = t.split("Dipnotlar\n")
def flow(x):
    o = []
    for l in (l.strip() for l in x.strip().split("\n")):
        if not l: continue
        new = re.match(r"\d-\) |Bu hadisin|BEN ?DE? DİYORUM|BEN DİYORUM|\"Benim|Lafız|Tirmizi (aynı|der|diyor)|Ebu Ya'la |İbni? Hibban (da|No)|Bize Ahmed b|Her ikiside|Çünkü|İsnadda|Hadisi yazılır|Aynı zamanda|Bunu |Kendisi Meçhulül|Sadece Üç|Ve ibni|El-Belci|Ebu isa|İbni? Adiyyde|İbn ömer|Bezzarda|Hadisin (Ravisi|İsnad)|Benim şefaatim|Bize Abbas", l)
        if o and not new: o[-1] += ("" if o[-1].endswith("-") else " ") + l
        else: o.append(l)
    return "\n\n".join(o)
body = flow(body)
ns = []
for l in (l.strip() for l in notes.strip().split("\n")):
    m = re.match(r"(\d{1,2}) ?= ?(.*)", l)
    if m: ns.append(f"{m.group(1)}: {m.group(2)}")
    elif l: ns[-1] += ("" if ns[-1].endswith("-") else " ") + l
assert [int(n.split(":")[0]) for n in ns] == list(range(1, 16)), ns
head, body = body.split("\n\n", 1)
text = "ZAYIF RİVAYET — Şefaatim ümmetimin büyük günah işleyenlerinedir hadisi\n\n" + '"' + head.lstrip('"') + "\n\n" + body; note = "\n".join(ns)
q = lambda s: "'" + s.replace("'", "''") + "'"
open(O + "/sefaat.txt", "w").write(text + "\n\n--- QEYD SAHƏSİ ---\n" + note)
open(O + "/sefaat.sql", "w").write(f"""\\set ON_ERROR_STOP on
begin;
do $$ begin if exists (select 1 from hadith where chapter_slug='my1b35c01' and text_az like '%Bistam b. Hurays%') or not exists (select 1 from hadith_chapter where slug='my1b35c01') then raise exception 'artiq var / bab yoxdur'; end if; end $$;
insert into hadith (chapter_slug,hadith_no,text_ar,text_az,source,note) values ('my1b35c01',(select max(hadith_no)+1 from hadith where chapter_slug='my1b35c01'),'',{q(text)},'Zayıf rivayet',{q(note)});
commit;
""")
print(len(text), len(note), "işarələr", re.findall(r"\((\d{1,2})\)", text))
