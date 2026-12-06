# Muheymin → türkcə

7 cildin türkcə tərcüməsi (2026-11-23 başladı). **İman kitabı (`c1im2`) istifadəçinin qərarı ilə saxlanılıb** (`lib.py` → `HELD_BOOKS`).
Bazaya heç nə yazılmır; nəticələr `out/tr/`-dədir (git-ə düşmür).

- `fetch.py` → `out/source.json` (canlı bazanın nüsxəsi) · `split.py` → `out/in/` (247 hissə, ~24 min simvol)
- Axın hər hissə üçün: **Sonnet** tərcümə (`GUIDE.md`) → `check.py <hissə>` → **Opus** ikinci oxunuş (GUIDE «İkinci oxunuş») →
  hissə adı `out/reviewed.txt`-ə. Eyni anda ən çox 2 agent, agentə 2 hissə. `progress.py` növbətini göstərir.
- Sitat sətri (`source`) lüğətlə avtomatik çevrilir (`lib.source_auto`), 224-ü hissənin içində `SRC` kimi gəlir.
- `--- FLAG`: AZ ilə ərəbcə arasındakı fərqlər — sonda istifadəçiyə siyahı (azərbaycanca mətnin də səhvləridir).
- Ölçü: hissə başına 5 saatlıq Pro limitinin ~9–10%-i (tərcümə + oxunuş), həftəlik ~1,3% (247 hissə ≈ 3 həftəlik limit).
- Başlıqlar: `split_titles.py` (1735 başlıq, 10 hissə `titles-NN`), `PROMPT_TITLES.md`, `check_titles.py`; oxunuşdan keçən adlar `out/reviewed_titles.txt`. Simulyatorda sınaq: `sim_inject.py <hadith_db>` (əvvəl nüsxə al).
- Qalır: İman kitabı, birləşdirmə, baza sütunu, tətbiq dil seçimi.
- 2026-11-24: davam **planlı tapşırıqla** təzə sessiyalarda gedir (`muheymin-tr-davam`, hər gün 01:20/06:20/11:20/16:20/21:20); `out/RUNNING` kilididir,
  qərar lazım olan yerlər `out/decisions.md`-də.
- Tam ixrac (hazır + qalan): `python3 export.py` → Masaüstündə `Muheymin-turkce.json/.csv` (üstünə yazır).
- 2026-11-25: 1-ci cildin qalan 17 hissəsini (Namaz 15–31) istifadəçi **Gemini (Antigravity)** ilə çevirir (`lib.EXTERNAL`); biz 2-ci cilddən davam edirik. Gemini çıxışı gələndə `check.py` + ikinci oxunuşdan keçməlidir.
- 2026-11-26: 2-ci cild tamdır. İstifadəçi «3-cü cildi keç, 5-dən davam» dedi (Gemini 3-cü cildi çevirir): növbəti sıra `lib.NEXT_ORDER` — c5, c6, c7, c4, c3 (sabit `sorted`, kitab daxilində plan sırası qalır).
- Bütün problemlər bir səhifədə: `python3 problems_html.py "$PWD" ~/Desktop/tercümə/Muheymin-turkce.json ~/Desktop/tercümə/Muheymin_problemler.html` (decisions.md + Claude və Gemini FLAG-ları + Gemini işinin problemləri).
- 2026-11-29: «Gemini 6-nı edib, sən 7-ni et» — `lib.EXTERNAL` = c1, c6; növbəti sıra 5 → 7 → 4 → 3 (3 və 4-cü cildləri də Gemini çevirib, sıranın sonundadır).
- 2026-12-03: Gemini qeydlərinin tam yoxlanması — `out/gemcheck/in-NNN.txt` (49 paket, 1142 hədis) → `out-NNN.tsv`, `PROMPT_GEMCHECK.md` (Sonnet), YANLIŞ/QİSMƏN-lər sonra Opus ilə. 50-lik nümunə: `out/gemini_flag_check.tsv`.
- 2026-12-07: **AZ düzəliş təklifləri** (`edits.py`). Gemini-nin `flag_az` qeydləri (2321 hədis) → 1-ci mərhələ `PROMPT_EDITS_S1.md` (CİDDİ/XIRDA, 1660 ciddi) →
  2-ci mərhələ `PROMPT_EDITS_S2.md` (128 paket, minimal `old→new` cütləri bazanın xam mətninə) → `edits.py check` (ardıcıl tətbiq, ⚠️ işarələri:
  mötərizə silinir 233, böyük əlavə 15, ərəbcəsiz 2) → `edits.py sql` → Oracle-da `hadith_edits`-ə **1635 gözləyən təklif**
  (`editor_email = 'muheymin-audit'`, səbəb `reason` sütununda). Admin paneldə (Ayarlar → Düzəlişləri İdarə Et) təsdiqləyir/rədd edir.
  Geri almaq: `delete from hadith_edits where editor_email = 'muheymin-audit' and status = 'pending'`. Bazadakı qüsurlar: `out/edits/data_notes.tsv` (421, 379).
- 2026-12-07: **Türkcə tətbiqə çıxdı (baza).** `publish_tr.py` → `out/publish_tr.sql` (Masaüstündəki `Muheymin-turkce.json`-dan): `hadith.text_tr/source_tr/note_tr`
  və struktur cədvəllərinin `name_tr`-i (Oracle; sütunlar Frankfurt ehtiyatında da var, məlumat gecəlik sinxronla gedir). Yenidən işlətmək təhlükəsizdir
  (id/slug üzrə update). Tətbiq: yalnız **türkcə interfeysdə** hədis cildlərinə girəndə xəbərdarlıq dialoqu (AI tərcüməsi, məsuliyyət, əlaqə
  e-poçtu) və başlığın üstündə «Türkçe | Azerbaycanca» düymələri; türkcə rejimdə redaktə və səsləndirmə gizlidir. Kod: `HadithContentLanguage.kt`,
  `HadithContentLanguageUi.kt`, `HadithEntityMappers.kt` (`toModel(turkish)`), Room v5.
