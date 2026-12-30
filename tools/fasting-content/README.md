# Oruc bələdçisi — məzmun generatoru

Mənbə: Muheymin 2-ci cild → «Oruc kitabı» (`c2or2`, № 675–775), Səbilur-Rəşad → «Oruc kitabı» (`sr1b07`, № 709–810),
başqa bablardakı oruc hədisləri (№ 1, 554, 914, 915, 1056, 1521; Səbilur-Rəşad № 1255, 1260, 1693) və Quran.
Kitablar 2026-12-30-da oxunub.

1. `migration.sql` — `fasting_evidence` cədvəli. Əsas serverə **və** ehtiyata tətbiq olunur.
2. `evidence.py` — dəlillərin siyahısı (95 sətir, 61 mövzu). Hər çıxarış hədisin özündən başlanğıc və son ifadə ilə
   kəsilir; seed-də mətn yox, mövqe gedir, server özü kəsir. `--print` hər cütü (AZ / AR) çap edir — yazmazdan əvvəl
   bir-bir oxu.
3. `fasting_verify.sql` (generator yaradır) — bazadakı mətn gözlənilənlə eynidirmi (md5).

Girişlərin sorğuları `tools/zakat-content/README.md`-dədir. Mövzu açarları tətbiqdəki `FastingTopic` ilə eynidir — açar
dəyişsə dəlillər qopar.

⚠️ Bir hədisin rəvayətləri bir sətirdədir: başlanğıc ifadəsi başqa rəvayətdə də keçirsə, üçüncü elementlə («bundan sonra
axtar») kitab nömrəsini ver, yoxsa AZ bir rəvayətdən, AR başqasından kəsilir.

## Kitablarda tapılmayanlar

Niyyətin gecədən edilməsi, iftar duası və xurma ilə iftar, qəsdən yemək, qusmaq/həcəmə/dərman, hamilə və əmizdirən, qoca və
sağalmayan xəstə, qəzanın ardıcıllığı, Şəvvalın altı günü, bazar ertəsi və cümə axşamı, Arəfə və Aşuranın günahlara kəffarə
olması, uşağın orucu. Axtarış ərəbcə sözlərlə bütün cildlərdə aparılıb. Bunlar üçün hökm yazılmır, bələdçinin
«Bunlara dəlil tapmadıq» səhifəsində sadalanır.

№ 723-ün iki rəvayəti (yaxınlıq / «iftar etdi») istifadəçinin qərarı ilə yan-yana göstərilir.
