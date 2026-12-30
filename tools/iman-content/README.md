# İman bələdçisi — məzmun generatoru

Mənbə: Quran, Muheymin 1-ci cild → «İman kitabı» (`c1im2`, № 1–90), Səbilur-Rəşad → «İman kitabı» (`sr1b02`, № 2–56),
Muheyminin ayrıca «Tövhid kitabı» (Mürşüd Yusifoğlu, docx) və başqa bablardakı hədislər.

1. `migration.sql` — `iman_evidence` cədvəli. Əsas serverə **və** ehtiyata tətbiq olunur.
2. `evidence.py` — dəlillərin siyahısı (157 sətir, 105 mövzu). Çıxarış hədisin özündən başlanğıc və son ifadə ilə kəsilir;
   seed-də mətn yox, mövqe gedir. `--print` hər cütü (AZ / AR) çap edir — yazmazdan əvvəl bir-bir oxu.
3. `iman_verify.sql` (generator yaradır) — bazadakı mətn gözlənilənlə eynidirmi (md5).

Girişlərin sorğuları `tools/zakat-content/README.md`-dədir. Mövzu açarları tətbiqdəki `ImanTopic` ilə eynidir — açar
dəyişsə dəlillər qopar.

«Tövhid kitabı» bazada yoxdur. Onun hədisləri mənbə nişanı («Buxari-7373») ilə cildlərdəki sətirlə tutuşdurulub, dəlil həmin
sətrə bağlanıb ki, oxucuda açılsın.

## Kitablarda tapılmayanlar

Rəsulların və kitabların sayı, Münkər/Nəkir adları. «Əzrail» adı da yoxdur, Quranda «ölüm mələyi» keçir (Səcdə 11). «Kiçik şirk»
və «gizli şirk» istifadəçinin sözü ilə zəif yazılıb («gizli şirk»in isnadı `my1` 35-ci kitab, № 16-da). Axtarış ərəbcə sözlərlə bütün cildlərdə və «Tövhid kitabı»nda
aparılıb. Bələdçinin «İmandan olduğu iddia olunan, amma dəlili olmayan şeylər» səhifəsində sadalanır.
