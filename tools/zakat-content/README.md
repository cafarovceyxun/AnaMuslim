# Zəkat bələdçisi — məzmun generatoru

Mənbə: Muheymin 2-ci cild → «Zəkat kitabı» (`c2ze1`, № 596–674), Səbilur-Rəşad → «Zəkat kitabı» (`sr1b06`, № 642–708)
və Quran. Kitablar 2026-12-30-da tam oxunub.

1. `migration.sql` — `zakat_evidence` cədvəli. Əsas serverə **və** ehtiyata tətbiq olunur.
2. `evidence.py` — dəlillərin siyahısı (72 sətir, 42 mövzu). Hər çıxarış hədisin özündən başlanğıc və son ifadə ilə
   kəsilir; seed-də mətn yox, mövqe gedir, server özü kəsir. `--print` hər cütü (AZ / AR) çap edir — yazmazdan əvvəl
   bir-bir oxu.
3. `zakat_verify.sql` (generator yaradır) — bazadakı mətn gözlənilənlə eynidirmi (md5).

Girişlər canlı bazadan (yalnız oxuma):

```sql
select json_agg(t order by t.id) from (
  select h.id, h.hadith_no, b.volume_slug v, h.text_ar, h.text_az
  from hadith h join hadith_chapter c on c.slug = h.chapter_slug join hadith_book b on b.slug = c.book_slug) t;
select json_agg(t) from (
  select chapter_no c, verse_no v, text from quran_translations_data order by chapter_no, verse_no) t;
```

Mövzu açarları tətbiqdəki `ZakatTopic` ilə eynidir — açar dəyişsə dəlillər qopar.

⚠️ № 646-nın tərcüməsində məna səhvi var («ayrılırlar», ərəbcəsi «bərabər hesablaşırlar»); düzəliş moderasiya
növbəsindədir, dəlil kartı düzgün sözlə yazılıb (`AZ_FIXES`).

## Kitablarda tapılmayanlar

Qızılın ayrıca həddi, malın üstündən bir il keçməsi, inəyin həddi, taxılan zinətin zəkatı, borcun çıxılması, fitrənin
pulla verilməsi. Axtarış ərəbcə sözlərlə bütün cildlərdə aparılıb (الحول، تبيع/مسنة، عشرين دينار، الحلي، للبيع…).
Bunlar üçün hökm yazılmır, bələdçinin «Bunlara dəlil tapmadıq» səhifəsində sadalanır.
