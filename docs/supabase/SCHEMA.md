# Supabase sxemi — 2026-10-03 (son miqrasiyadan sonra; məlumat 2026-10-06)

> **2026-12-21 — «Səbilur-Rəşad» cildi (`sr1`), sxem dəyişmədi.** «سبيل الرشاد»ın (əs-Seyyid Əbul-Məati ən-Nuri və Mahmud
> Muhəmməd Xəlil) azərbaycanca tərcüməsinin ilk dalğası: № 1–810 (İman, Təharət, Namaz, Cənazələr, Zəkat, Oruc) — 7 kitab,
> 117 bab, 132 alt-bab, `hadith` id 5828–6637. Kitabdakı «əbvab» bölməsi = bab, onun içindəki bab = alt-bab; bölmənin ilk
> babından əvvəlki hədislər bölmə adlı alt-babdadır (tətbiq babda ya alt-bab, ya birbaşa hədis göstərir). `hadith_no` =
> kitabdakı ümumi nömrə, `name_ar` hər səviyyədə dolu, `source` = mətndəki mənbə sətirləri («Buxari-142; Muslim-…»).
> Tərcümə süni intellektlədir (cildin `description`-ında yazılıb). Skriptlər `tools/hadith-compare/out/tercume/`
> (gitignore): `bablar_qur.py` → `cild_qur.py` → `sr1_import.sql`.
> **Dalğa 2 (2026-12-21):** 8-ci kitab `sr1b08` «Həcc kitabı» — № 811–967, 37 bab, 10 alt-bab, id 6638–6794 (`cild_qur2.py` →
> `sr1_dalga2.sql`); № 646/647/741-in `text_az`-ı düzəldildi, təsvir «№ 1–967».
> **Dalğa 3 (2026-12-22):** `sr1b09` Nikah, `sr1b10` Talaq, `sr1b11` Qul azad etmə, `sr1b12` Müamilələr — № 968–1203, 57 bab,
> 23 alt-bab, id 6795–7030 (`cild_qur3.py` → `sr1_dalga3.sql`); mövcud hədislər dəyişmədi, təsvir «№ 1–1203». Növbəti dalğalar
> eyni cildə əlavə olunacaq.

> **2026-11-23 — «Müminlerin Yolu (Türkçe)» cildi (`my1`), sxem dəyişmədi.** `t.me/muminlerinyolu` kanalından (sahibinin
> icazəsi ilə) 633 türkcə hədis + 19 «zəif rəvayət» bəyanı: 35 kitab, 361 bab, `hadith` id 5175–5827 (5722–5824 kanalın
> Muheymin PDF-lərindən: oruc, əmirlik, hədlər, qurban, zühd; `extract_files → finalize_files → build_append`). Kitab/bab adları
> Muheymindən türkcəyə çevrilib, hədis öz Muheymin babına düşür; son kitab (`my1b35`) zəif hədis bəyanlarıdır
> (`source = 'Zayıf rivayet'`). `text_az` burada **türkcədir**. id 4329–5174 boşluğu quru sınaqdandır (sequence geri qayıtmır).
> 2026-11-24: 632 hədis Muheyminlə tutuşduruldu, 37 hədisin mətni düzəldildi, 5796 və 5668 bab dəyişdi; sonra 5693 ikiyə bölündü
> (5827), 5314 köçdü, 3 mənbə düzəldi (`tools/hadith-tr/fixes.py`, `fixes2.py`). Təkrar 5240, 5251 silinməyib.
> Skriptlər `tools/hadith-tr/` (scrape → classify → extract → select → finalize → build_import). ⚠️ **psql-dən hədis silinmir:** `trg_intercept_hadith_delete` admin JWT-si
> olmayan silməni `hadith_edits`-ə yönləndirir (psql-də `editor_email` null → xəta, tranzaksiya geri qayıdır). Sətir silmək üçün tətbiqdə
> admin hesabı lazımdır. Yalnız `hadith_volume` sətrini silmə: kitab/bab kaskadla gedər, hədislər yetim qalar.


`public` sxemindəki hər şey: cədvəllər, sütunlar, məhdudiyyətlər, indekslər, RLS, trigger-lər,
funksiyalar və icazələr.

**Mənbə:** 2026-07-27 tarixli xam dump + ondan sonra işlədilən miqrasiyalar. Nəticə iki dəst
yoxlama ilə təsdiqlənib: 22 struktur yoxlaması (RLS, trigger, funksiya, siyasət, indeks, grant) və
moderasiya axınının 9 davranış yoxlaması — hamısı **OK**. Sxem dəyişəndə bu faylı yeniləyin.

**Məlumat düzəlişi: 2026-11-13 (Oracle, sxem dəyişməyib)** — «Quran və təfsir kitabı»nda (`c4qu1`) Nisa babı yox idi,
Nisa ayələrinə aid № 1454–1457 (`hadith` id 1817–1820) Ali-İmran babında (`c4qu1al28`) qalmışdı. Yeni bab
`c4qu1ni29` («Nisa surəsi haqqında gələnlər babı.», `chapter_no` 29) yaradıldı, dörd hədis ora köçdü (`hadith_no` 1–4);
Maidə və sonrakı bablar bir pillə sürüşdü (29→30 … 63→64), həmin hədislərin `chapter_no`-su da. Slug-lar
**dəyişdirilmədi** (`c4qu1ma29` indi 30-cu babdır) — slug sabit identifikatordur, nömrə deyil.
⚠️ Sonradan kitabla (Word faylı) tutuşdurulanda məlum oldu ki, **Muheyminin özündə Nisa babı yoxdur** — № 1454–1457
kitabda Ali-İmran babının altındadır. Bu bab kitabdan kənar redaktə düzəlişidir və **istifadəçinin qərarı ilə saxlanılır** (2026-11-13); bax
`docs/hadith/HADITH_AUDIT_2026-11-13.md`. Kitabla yenidən tutuşdurma skripti bu 4 hədisi «yeri fərqli» göstərəcək — gözləniləndir.

**Məlumat yükləməsi: 2026-11-13 (Oracle, sxem dəyişməyib)** — hədis bazası Muheyminin Word faylları ilə tutuşduruldu,
kitabda olub bazada olmayan hissə yükləndi: 89 sətir (59 ayə + 30 hədis), 31 bab/alt-bab (Ədəbin valideyn bölməsi,
Cənnətin 16 babı, Namazda «Davud namazı» alt-babı, Həccdə «Həcc və Ümrənin fəziləti»), 6 sətir köçdü, 5 sətrin mətni
düzəldi. `c6ed2` bablar +2, `c7ce4` 28+ bablar +16, `c2he3` 3+ bablar +1, `c1na4ge87` 6+ alt-bablar +1 sürüşdü; slug-lar
dəyişmədi. Həmin gün 14 təkrar/yetim sətir silindi (4017 → 4003) və 187 sətrin başındakı hədis nömrəsi kitaba uyğunlaşdırıldı;
Cənnət kitabında Əbu Bəkr/Ömər/Osman ortaq hədisləri bir alt-babda saxlanıb, digər ikisində yönləndirmə qeydi var. Sonra kiçik bəndlər:
2 təkrar silindi, 5 haşiyə/mənbə kitabdan bərpa olundu, İman kitabının 79 bab + 17 alt-bab ərəbcə adı `name_ar`-a keçdi və
`text_ar`-ın əvvəlindən çıxarıldı, `c7ce5` bab nömrələri ardıcıl oldu (3997 sətir).
Hesabat və açıq qalanlar: `docs/hadith/HADITH_AUDIT_2026-11-13.md`.

**Son dəyişiklik: 2026-12-31 (hədis–ayə bağları, Oracle + ehtiyat)** — `hadith_verse_link` cədvəli: hədisin hansı ayəyə və ya surəyə
aid olduğu. Dolğu 1394 sətir, 835 hədis, 756 ayə, 94 surə; bağ yalnız mətnin özündən çıxır (istinad, ayə sitatı, müəllifin babı).
Ehtiyata yalnız cədvəl tətbiq olundu, sətirləri gecəlik köçürmə aparır. Eyni gün `chapter-info` bucket-inə az, ru və tr mətnləri (342 fayl) yükləndi.
Skriptlər: `tools/hadith-links/`, `tools/chapter-info/`.

**2026-12-30 (İman bələdçisi, Oracle + ehtiyat)** — `iman_evidence` cədvəli, `fasting_evidence`-in eynisi.
Dolğu 157 sətir (81 hədis, 76 ayə parçası), 105 mövzu (`ImanTopic`): Muheymin 1-ci cild «İman kitabı», Səbilur-Rəşad «İman
kitabı», Muheyminin ayrıca «Tövhid kitabı»nın hədisləri (tətbiqdə yoxdur, dəlillər eyni hədisin cildlərdəki sətrinə bağlıdır)
və Quran. Ehtiyata yalnız cədvəl tətbiq olundu. Skriptlər və yoxlama: `tools/iman-content/`.

**2026-12-30 (Oruc bələdçisi, Oracle + ehtiyat)** — `fasting_evidence` cədvəli, `zakat_evidence`-in eynisi
(sütunlar, CHECK-lər, indekslər, trigger, grant-lar, iki siyasət). Dolğu 95 sətir, 61 mövzu (`FastingTopic`): Muheymin 2-ci
cild «Oruc kitabı» (№ 675–775), Səbilur-Rəşad «Oruc kitabı» (№ 709–810), başqa bablardakı oruc hədisləri və Quran. Ehtiyata
yalnız cədvəl tətbiq olundu. Skriptlər və yoxlama: `tools/fasting-content/`.

**2026-12-30 (Zəkat bələdçisi, Oracle + ehtiyat)** — `zakat_evidence` cədvəli. Forma `salah_evidence`-in
eynisidir (sütunlar, CHECK-lər, indekslər, `set_dua_updated_at()` trigger-i, grant-lar, iki siyasət); fərq yalnız
`kind`-dədir: `evidence` | `dhikr` («women» yoxdur). Dolğu 72 sətir, 42 mövzu (`ZakatTopic`): Muheymin 2-ci cild «Zəkat
kitabı» (№ 596–674), Səbilur-Rəşad «Zəkat kitabı» (№ 642–708) və Quran. Hədis çıxarışlarını server `substr` ilə özü kəsir,
ayələrin mətni seed-dədir (serverdə Quran ərəbcəsi yoxdur). Ehtiyata yalnız cədvəl tətbiq olundu, sətirləri gecəlik köçürmə
aparır. Skriptlər və yoxlama: `tools/zakat-content/`.

**Ondan əvvəl: 2026-12-15 (buraxılış tarixçəsi, Oracle + ehtiyat)** — `app_builds` + `app_update_policy`
(Lisany modeli). Hər build öz sətridir: `draft` → `published` (APK-da `rollout_percent`) → `halted`; məcburi
yeniləmə ayrıca siyasətdir (`min_supported_version_code`, dil → `message`, `store_url`). Tətbiq (2026.12.15+)
yalnız bu ikisini oxuyur (`AppUpdateChecker` → `decideUpdate`); admin onları tətbiqin içindən yazır
(Ayarlar → Admin → «Buraxılışlar»). APK sətrində fayl yolu (`anamuslim-<versionCode>.apk`, CHECK ilə sabit),
ölçü, SHA-256 və imza sertifikatının SHA-256-sı var — panel bunları **APK faylının özündən** oxuyur.
- **`app_releases` artıq əl ilə yazılmır:** `app_builds_sync_legacy` trigger-i hər dəyişiklikdən sonra onu yenidən
  hesablayır (`app_releases_sync(platform)`), çünki 2026.12.07 və əvvəlki build-lər onu oxuyur: `latest` = 100%-ə
  dərc olunmuş ən yeni build, `min` = siyasət **yalnız** həmin build həddə çatanda (yoxsa 0), `action_url` =
  `store_url`. `app_releases_admin_all` siyasəti silindi — köhnə build-lərdəki redaktor ora yaza bilmir.
- ⚠️ **2026.11.15 APK-sı `android` (Play) kanalını oxuyur** — APK kanalından əvvəlkidir. Onu yeniləməyə məcbur
  etmək üçün Play-də yeni buraxılışı dərc et, sonra `android` siyasətinin minimumunu qaldır.
- Admin yoxlaması `is_release_admin()`-dədir (e-poçt migrasiya zamanı köhnə siyasətdən oxundu, repoda yoxdur).
- **2026-12-17: APK paylanması bağlandı.** `android` və `android_apk`-da 202612154 dərc olundu, hər iki minimum
  202612154-dür. APK kanalındakı fayl son «keçid» APK-sıdır (`APK_RETIRED`, `RetiredApk.kt`): tətbiqin yerinə «yedək
  al → Google Play-dən qur» ekranını göstərir, çünki quraşdırılmış APK-ların düyməsi Play-i aça bilmir. Play imzası
  fərqlidir, ona görə istifadəçi APK-nı silməlidir. `apk` bucket-indəki `anamuslim-202612154.apk`-nı silmə.
  Eyni gün iOS-da 2026.12.15 (build 99) dərc olundu, minimum 99.
- ⚠️ **`android`-də yeni build dərc edəndə köhnə sətri geri qaytar (2026-12-31):** 2026.11.15 APK-sı endirəcəyi faylın
  adını `app_releases.android.latest_version`-dən qurur, bucket-dəki son APK isə 202612154-dür. Trigger sətri yeni Play
  nömrəsinə qaldırsa həmin istifadəçi 404 alır və məcburi ekranda qalır. Ona görə 202612301 dərc olunanda sətir eyni
  tranzaksiyada 202612154-də saxlanıldı. `android`-in build və ya siyasət sətrinə hər yazı (paneldən də) trigger-i yenidən
  işlədir — sonra yoxla. iOS-da belə bağ yoxdur.
- **2026-12-31:** 2026.12.30 dərc olundu (`android` 202612301, `ios` 102), beş dildə yeniliklər mətni ilə, **istəyə bağlı**:
  minimumlar dəyişmədi (202612154 / 99).
- Ehtiyata köçürmə `session_replication_role = replica` ilə gedir — trigger-lər orada işləmir, `app_releases`
  Oracle-dan hazır gəlir. `apk` bucket-indən `.sha256` sidecar və `text/plain` mime-i götürüldü (SHA sətirdədir).

**Ondan əvvəl: 2026-11-15 (APK yeniləmə kanalı, Oracle + ehtiyat)** — `app_releases.platform` CHECK-i
(`android`, `android_apk`, `ios`) oldu və boş `android_apk` sətri (0/0) yaradıldı. Bu sətri yalnız Play-dən kənar
paylanan **`direct` build** oxuyur (`BuildConfig.UPDATE_PLATFORM`), ona görə APK-nı məcbur yeniləmək Play-i məcbur
etmir. `android` **Play sətri olaraq qalır**: `direct`-dən əvvəlki bütün Android build-ləri (Play-dəkilər və əl ilə
qurulmuş köhnə APK-lar) onu oxuyur və dəyişdirilə bilməz. ⚠️ Tərsinə etmə (`android` → APK, Play üçün yeni sətir):
onda hər APK buraxılışı köhnə Play quraşdırmalarını da məcbur edər. Həmin gün `apk` bucket-i də açıldı (aşağıda).

**Ondan əvvəl: 2026-10-07 (layihə köçürməsi, Tokio → Frankfurt)** — region üçün baza yeni layihəyə köçürüldü:
`anamuslim` (`molyqwcaynvsdmixtcbc`, ap-northeast-1) → `cafarovceyxun` (`vyacxuwhtqqbythsovzt`, eu-central-1).
Eyni REST sorğusu Azərbaycandan Tokioda median 0.47 s, Frankfurtda 0.22 s. Sxem, data, 7 hesab (parol heşləri ilə),
Storage bucket-ləri + siyasətləri, Vault sirri və 2 Edge Function köçdü; iki baza **439 sətirlik barmaq izində
eynidir** (ACL, RLS, trigger, indeks, view, hesablar, hər cədvəlin md5-i). Yeganə yeni miqrasiya:
`rls_auto_enable_revoke_execute` (Supabase-in yeni layihədə özü yaratdığı funksiya anon-a açıq idi).
Skriptlər və tələlər: `tools/supabase/project-migration/README.md`. `supabase_migrations` tarixçəsi köçürülmədi —
miqrasiyaların qeydi bu sənəddir.
- **Keçid vəziyyəti (2026-10-07, gec):** plan dəyişdi — Supabase Oracle Always Free-də (Frankfurt) özü host
  olunacaq, tətbiq ünvanı öz domenə (`cafarovceyxun.com`) keçəcək ki, gələcək köçürmələr tətbiq yeniləməsi tələb
  etməsin. Ona görə kod **yenidən Tokio layihəsinə qaytarıldı** (`9d83ad4`-də Frankfurt ünvanı push olunmuşdu —
  həmin commit-dən çıxan build mağazaya göndərilməməlidir). Frankfurt layihəsi test/aralıq nüsxə kimi qalır;
  **mənbə Tokiodur**. Aşağıdakı «keçid günü» addımları Oracle serverinə də eynilə aiddir (`migrate.sh`).
- **Keçid günü:** (1) `migrate.sh resync` + `verify` (fərq 0); (2) mağazada yayımla; (3) köhnə layihədə
  `app_releases.min_version`-u yeni build-in nömrəsinə qaldır → köhnə build-lər məcburi yenilənir; yenidə də
  `latest_version`/`min_version`-u yenilə; (4) `~/.anamuslim-backup.env`-də `SUPABASE_URL`-i dəyiş; (5) köhnə
  layihəni bir-iki həftə açıq saxla (gələn təklif/bildirişləri sonra köçür), sonra bağla.
- ⚠️ Yeni layihədə **qeydiyyat bağlı olmalıdır** (`disable_signup: true`) — yayımdan əvvəl
  `GET /auth/v1/settings` ilə yoxla (2026-10-07: bağlıdır). `QIBLA_SAT_HD_KEY` Edge Function sirri qoyulub
  (2026-10-07; yoxdursa HD qatı 503 verir və tətbiq açıq peyk qatına keçir).

**Ondan əvvəl: 2026-10-07 (təhlükəsizlik auditi)** — `security_audit_hardening_2026_10_07`:
- Dua/Əsma/Həcc/Namaz (`dua`, `dua_category`, `dua_subcategory`, `asma_evidence`, `hajj_evidence`, `salah_evidence`):
  «sahibkarlıq» RLS-i götürüldü, yazma **yalnız admin** (`<cədvəl>_write_admin`, `for all`). Əvvəl istənilən daxil olmuş
  hesab öz sətrini **moderasiyasız** yayımlaya bilirdi (hədis/tərcümədən fərqli olaraq) — redaktor hesabı ələ keçsə saxta
  dua birbaşa tətbiqə düşərdi. Audit anında heç bir sətir başqa hesabdan gəlməmişdi (hamısı admin və ya SQL).
- `app_logs`: anonim INSERT siyasəti və grant-ı götürüldü — tətbiq bu cədvələ yazmır (repo tarixçəsinin başından,
  2026-08-10), açıq anon açarı ilə isə limitsiz (uzunluq CHECK-i yoxdur) doldurula bilirdi.
- `translations` view: `security_invoker = true` + `anon`-a `quran_edits` üzərində `SELECT` (səbəb aşağıda,
  «`translations` VIEW»).
- `verse_reports`: SELECT/UPDATE yalnız admin (əvvəl istənilən daxil olmuş hesab).
- Bütün `public` cədvəllərində `anon`/`authenticated`-dən `TRUNCATE`/`REFERENCES`/`TRIGGER` geri alındı (TRUNCATE RLS-i
  keçir); `lunar_announcement`-də `anon`-un INSERT/UPDATE/DELETE-i geri alındı.
- ⚠️ `db-backups` Storage bucket-i `db_backup_drop_storage_leg`-dən sonra da **qalmışdı** (25 fayl, 16 MB; gizli və
  siyasətsiz, yəni kənardan əlçatan deyil). SQL ilə silinmir (`protect_objects_delete` trigger-i) — fayllar eyni gün
  panel ilə silindi (yoxlama: `select count(*) from storage.objects where bucket_id = 'db-backups'` → 0). Boş bucket
  köhnə layihədə qalıb; Frankfurt layihəsinə köçürülməyib.

**Ondan əvvəl: 2026-10-07 (gec)** — `dua_qurandan_movzu_basliqlari`: «Qurandan dualar» içində **12 vəziyyət/mövzu alt
başlığı** (sort 16–27: minik vasitəsinə minəndə, «İnşəallah»ı unudanda, Quran oxuyanda, müsibətdə, nemətə baxanda,
düşmənlə qarşılaşanda, qırx yaşında, övlad, valideynlər, elm, tövbə, sıxıntı); cənnət əhli və «dua haqqında» 28–29-a
sürüşdü. Qayda (istifadəçi): Allahın istədiyi / salehlər qrupundan olan **15 dua köçdü** (update), peyğəmbər duası öz alt
başlığında qaldı və **15 nüsxə** yeni başlığa düşdü (`insert … select`, mətn ötürülmədi), nüsxənin `note`-u
«X əleyhissəlamın duası. <köhnə qeyd>». Başlıqda indi **120 sətir (119 dua), 29 alt başlıq**; cədvəldə 260 sətir.
**İndeks dəyişdi:** `dua_unique_excerpt`-ə `coalesce(subcategory_slug, '')` əlavə olundu — eyni çıxarış eyni başlığın
**fərqli alt başlıqlarında** ola bilər, eyni alt başlıqda yox. Xəritə: `tools/dua-content/quran/reorg_2026_10_07.sql`.

**Ondan əvvəl: 2026-10-07** — `dua_qurandan_dualar_seed_1..4`: **Qurandan dualar** başlığı (`qurandan-dualar`,
`sort_no = 0` — siyahının ən başı), altında **17 alt başlıq** (`quran-*`): Allahın etməyimizi istədiyi dualar, 12 nəbi
(hər biri ayrıca), salehlər, mələklər, Cənnət əhlinin həmdi, dua və zikr haqqında ayələr. **105 sətir = 104 dua**
(İmranın arvadının duası Ali-İmran 35 + 36-cı ayədən iki hissəlidir). Hamısı `source_type = 'quran'`, `hadith_id` null,
`transliteration` null (bazada Quranın latın oxunuşu yoxdur). Sxem dəyişmədi.
- Ərəbcə cihazdakı `quranapp.db`-dən (Osmani yazısı, `script_id = 1`), tərcümə `quran_translations_data` (`az`, Mürşüd
  Yusifoğlu) — ayə nömrəsi prefiksi və sözə yapışıq dipnot rəqəmləri təmizlənib. `note` = duanı kimin etdiyi, ayənin öz
  tərcüməsindən. `source` = «Surə ayə[-son]» (`AzerbaijaniSurahNames`).
- Serverdə Quranın ərəbcə mətni olmadığı üçün `substr` üsulu işləmir: mətnlər SQL-ə literal kimi getdi. Ərəbcə **base64**
  ilə (`convert_from(decode(…,'base64'),'UTF8')`), çünki Osmani mətni NFC-də sabit deyil (hərəkə sırası dəyişir) və alət
  çağırışında normallaşa bilər; azərbaycanca NFC-də sabitdir, adi literaldır.
- Yoxlama: yazmazdan əvvəl 170 mənbə ayənin server tərcüməsi yedəklə md5 ilə (170/170); sonra 17 alt başlığın hər biri
  üçün dörd sahə + ayə nömrələri üzrə tək hash (17/17), alt başlıq adları və hissə bağı. Generator: `tools/dua-content/quran/`.
- Cədvəldə indi **245 sətir, 26 başlıq**.

**Ondan əvvəl: 2026-10-06 (gec, ikinci dalğa)** — `dua_nebi_dualari_seed_2`: istifadəçinin baxış siyahısından geri
qaytardığı bəndlər + eyni sözlü ikinci rəvayətlər. 2 yeni başlıq (`evvelki-nebi-ve-ummetlerin-dualari`,
`zikr-ve-duanin-fezileti`, sort 24–25), **21 dua** (№ 208 imam Əbu Ubeydənin həmdi, № 833 İbn Ömərin istilam sözü,
əvvəlki nəbi və ümmətlərin 6 duası, «Mən orucluyam / Aldatmaq yoxdur / Va aleykum», 5 fəzilət/ədəb hədisi, 6 ikinci
rəvayət). Nəbinin sözü olmayanlarda kimin dediyi `note`-da hədisin öz mətnindən. 22 mənbə hədis md5 ilə (22/22), 21 sətir
dörd sahə üzrə (21/21) yoxlandı. Cədvəldə indi **142 sətir, 25 başlıq**. «99 ad» hədisi (id 3208, № 2815) bazaya
yazılmadı — Əsma ekranının başındakı kart onu yerli hədis bazasından oxuyur (`AsmaHadithHeader.kt`).

**Ondan əvvəl: 2026-10-06 (gec)** — `dua_nebi_dualari_seed` miqrasiyası: **Nəbinin (s.a.s.) dua və zikrləri** dua
bölməsinə. Muheymin 1–7-ci cildlər oxundu (əsas mənbə 7-ci cildin «Zikr və Dua kitabı», № 2807–2876). Sxem dəyişmədi:
- `dua_category`-yə **15 başlıq** (sort 9–23), `dua_subcategory`-yə Namaz altında **4 alt başlıq** (`namazda-edilen-dua`,
  `namazda-bir-sey-uz-verende`, `qunut`, `gece-namazinda-dua`); mövcud 8 başlıq və 27 duaya toxunulmadı.
- `dua`-ya **91 sətir = 89 dua** (yatarkən 34/33/33 zikri baş + 2 hissə). Ərəbcə, oxunuş (`transliteration`), tərcümə və qeyd
  `substr(hadith.text_ar/text_az/note, …)` ilə server tərəfdə kəsildi; yazmazdan əvvəl 88 mənbə hədisin md5-i yedəklə
  tutuşduruldu (88/88), sonra 91 sətir dörd sahə üzrə md5 ilə yoxlandı (91/91). Generator: `tools/dua-content/`.
- `dua.source` 300 simvol CHECK-i (`dua_source_len`) № 425-də (id 611, dörd isnad zənciri, 575 simvol) aşılırdı — həmin
  sətrə yalnız istifadə olunan rəvayətin (Humeydi) zəncir sətri yazıldı.
- Cədvəldə indi **124 sətir (116 dua), 23 başlıq, 13 alt başlıq**. Tərcüməsi kitabda olmayan 8 duanın `text_az`-ı boşdur
  (CHECK buna icazə verir).

**Ondan əvvəl: 2026-10-06** — **Həcc bələdçisinin tam yoxlaması** (Muheymin 2, «Həcc kitabı» № 776–929, 154 hədisin
hamısı oxundu). Sxem dəyişmədi; məlumat dəyişiklikləri (miqrasiya yox, birbaşa SQL — `tools/hajj-content/evidence_2026_10_06.py`):
- `hajj_evidence`-ə **76 sətir**, 6 yeni mövzu (`who`, `condition`, `haidh`, `makkah`, `say_single`, `zamzam`); əvvəl boş olan
  `hady`-yə 6 dəlil. Azərbaycanca da, ərəbcə də server tərəfdə `substr` ilə kəsildi, 76/76 md5 ilə yoxlandı. Cədvəldə indi
  **108 sətir, 23 mövzu**.
- İki mövcud sətrin düzəlişi: id 16 (№ 882 — ibn Ömərin «Nəbinin belə etdiyini gördüm» sözündən əvvəl kəsilmişdi) və id 32
  (Səfa zikri — ərəbcəsi «صدق عبده … وغلب الأحزاب» rəvayətindən idi, tərcümə və oxunuş isə «نصر عبده … وهزم الأحزاب وحده»
  rəvayətinin; ərəbcə və oxunuş tərcüməyə uyğun rəvayətə köçürüldü).
- `hadith` id 1069 (№ 858) tərcümə səhvi: «Həcdə yeddi gün, qayıdanda üç gün» → «Həcdə üç gün, qayıdanda yeddi gün»
  (ərəbcə `ثَلَاثَةَ أَيَّامٍ فِي الْحَجِّ وَسَبْعَةً إِذَا رَجَعَ`). Uzunluq eynidir — sonrakı mövqelər sürüşmür. MCP-dən yazıldığı üçün trigger
  admin qoluna düşmür, `updated_at` əl ilə qoyuldu.

**Ondan əvvəl: 2026-10-04 (axşam, gec)** — `salah_evidence_seed_phase4` miqrasiyası: Namaz bələdçisinin **Mərhələ 4**-ü
(Nafilə və cənazə) üçün **114 sətir, 78 yeni mövzu** (Muheymin 1-ci cild «Namaz Kitabı» № 511–595), o cümlədən üç gecə duası
`kind = dhikr` (ərəbcə, `transliteration` və tərcümə kitabdan). Sxem dəyişmədi, üsul Mərhələ 2–3 ilə eynidir
(`tools/salah-content/phase4/phase4_seed.py`). Əvvəl 76 mənbə hədisin md5-i yedəklə tutuşduruldu (76/76), sonra 114 sətir
md5 ilə yoxlandı (114/114). Cədvəldə indi 453 sətir var.

**Ondan əvvəl: 2026-10-04 (gecə)** — `salah_evidence_seed_phase3` miqrasiyası: Namaz bələdçisinin
**Mərhələ 3**-ü (Camaat və xüsusi namazlar) üçün **153 sətir, 97 yeni mövzu** (Muheymin 1-ci cild «Namaz Kitabı»
№ 371–510). Sxem dəyişmədi, üsul Mərhələ 2 ilə eynidir (`tools/salah-content/phase3/phase3_seed.py`). Tətbiqdən əvvəl
97 mənbə hədisin `text_ar`/`text_az`/`note` md5-i yedəklə tutuşduruldu (97/97), sonra 153 sətrin hamısı md5 ilə
yoxlandı (153/153). Cədvəldə indi 339 sətir var.

**Ondan əvvəl: 2026-10-04 (axşam)** — `salah_evidence_seed_phase2` miqrasiyası: Namaz bələdçisinin
**Mərhələ 2**-si (Əzan və namaz) üçün **106 sətir, 68 yeni mövzu** (Muheymin 1-ci cild «Namaz Kitabı» № 1–370 və
2-ci cild № 872). Sxem dəyişmədi. Ərəbcə və azərbaycanca çıxarışlar bu dəfə **server tərəfdə** kəsildi:
`substr(hadith.text_ar, başlanğıc, uzunluq)` — mövqelər yedəkdən hesablanıb (`tools/salah-content/phase2/phase2_seed.py`),
mətn ötürülmədiyi üçün NFC problemi yoxdur. Tətbiqdən sonra 106 sətrin hamısı md5 ilə yoxlandı (ərəbcə və
azərbaycanca — 106/106). Cədvəldə indi 186 sətir var.

**Ondan əvvəl: 2026-10-04** — **Namaz bələdçisi** üçün `salah_evidence` cədvəli
(`salah_evidence` + `salah_evidence_seed` miqrasiyaları). Forma `hajj_evidence`-in eynisidir; fərq yalnız
`kind`-dədir: `evidence` | `dhikr` | **`women`** (qadınlara aid qeyd). RLS və grant-lar eynidir. İlkin dolğu:
Muheymin 1-ci cild, Təharət kitabından **80 sətir, 66 mövzu** (`SalahTopic` açarları). Ərəbcə çıxarışlar
hədisin xam mətnindən kəsildi; ötürmədə hərəkə sırası NFC ilə dəyişdiyi üçün `position()` 65 sətirdə 0
qaytarır, amma tətbiqin vurğu qatlaması (hərəkəsiz müqayisə) 80-in hamısını tapır — yoxlama sorğusu
hərəkələri atmalıdır.

**Ondan əvvəl: 2026-10-03** — **Həcc və Ümrə bələdçisi** üçün `hajj_evidence` cədvəli
(`hajj_evidence` + `hajj_evidence_seed` miqrasiyaları). Forma `asma_evidence`-in eynisidir; ad nömrəsi
yerinə `topic` (tətbiqdəki `HajjTopic` açarı) və `kind` (`evidence` | `dhikr`) var. RLS eynidir (oxu
hamıya, yazma sahibə və adminə), amma defolt grant-lar **geri alındı** — `authenticated`-də yalnız
SELECT/INSERT/UPDATE/DELETE qaldı (TRUNCATE RLS-i keçir). İlkin dolğu: Muheymin 2, Həcc kitabından
28 dəlil + 4 zikr (Təlbiyə; Səfa–Mərvə: Bəqərə 158, «Allahın başladığı ilə başlayırıq», təpədəki zikr).
Çıxarışlar hədisin öz mətnindən kəsildi ki, `DuaSourceSheet`-dəki vurğu dəqiq düşsün.

**Ondan əvvəl: 2026-09-15 (beşinci dalğa)** — **iki düzəliş**:

1. Dublikat indeksləri **mənbəni də** nəzərə alır. Əvvəl yalnız `(qrup, md5(text_ar))` idi və bu,
   Əsmaül Hüsnədə normal halı bloklayırdı: eyni ilahi ad onlarla ayədə keçir, yəni ikinci dəlilin
   ərəbcəsi birincisi ilə **eynidir** — fərq hansı ayədən götürülməsindədir. Ada ikinci dəlil əlavə
   etmək `23505` verirdi, tətbiq isə bunu «icazə və ya bağlantı problemi» kimi göstərirdi.
2. `text_az` **boş qala bilər** (CHECK `<= 6000`, `>= 1` deyil): tək bir ilahi adın tərcüməsi
   mənasızdır, məcburi sahə isə uydurmağa məcbur edərdi. `asma_name.is_visible` isə yalnız
   **Həşr surəsindəki 13 ad** üçün açıq qaldı (59:22-24 → siyahının 1–13-ü).

**Ondan əvvəl (dördüncü dalğa)** — `dua_subcategory` (alt başlıq, **məcburi deyil**)
və `dua.subcategory_slug`; həmçinin `dua.transliteration` / `asma_evidence.transliteration`.
Oxunuş ayrı sütundur, çünki mənbədə də ayrı yerdədir: hədisin `text_az`-ı rəvayətdir və dua orada
`{…}` içində oxunuş kimi verilir, **tərcüməsi isə `note` sahəsindədir**
(«Hədisdəki duanın tərcüməsi belədir: …»).

**Ondan əvvəl (üçüncü dalğa)** — `asma_evidence_count` **view**-u əlavə olundu
(ad → dəlil sayı). Səbəb: PostgREST bir cavabda **1000 sətir** verir və limitə dəyən sorğu xəta yox,
qısa cavab qaytarır. Bir ada çox dəlil düşəcəyi üçün «hamısını bir sorğuda çək» yanaşması sonrakı
adların dəlillərini **səssizcə** itirərdi — indi dəlillər ada görə ayrıca (və səhifələnərək) oxunur,
say isə view-dan gəlir (ən çox 99 sətir).

**Ondan əvvəl (ikinci dalğa)** — `dua.repeat_count` (zikr sayı) və
`asma_name.is_visible` (adın siyahıda görünüşü) əlavə olundu. Görünüş bayrağı **silmənin əvəzidir**:
`asma_evidence.name_no` CASCADE olduğu üçün adı silmək ona bağlanmış bütün dəlilləri də aparardı.

**Eyni gün, birinci dalğa** — **Dualar + Əsmaül Hüsnə** bölmələri üçün dörd cədvəl əlavə olundu
(`dua_category`, `dua`, `asma_name`, `asma_evidence`). Oxu hamıya, yazma giriş etmiş istifadəçiyə və
**yalnız öz sətrinə** (admin hamısına) — bu, sxemdəki ilk «sahibkarlıq» RLS-idir, ondan əvvəlkilər ya
tamamilə admin-only, ya da trigger ilə moderasiyadan keçirdi. `asma_name` istisnadır: 99 ad sabit
siyahıdır, yalnız admin dəyişir. Təfərrüat aşağıda.

**Ondan əvvəl: 2026-08-31** — `daily_content` uyğunluq view-u həqiqətən yalnız-oxunan edildi
(`daily_content_view_readonly`): view avto-yenilənən olduğu üçün `anon` onun üzərindən baza cədvəlinin
RLS-ini keçib yaza bilirdi. Ondan əvvəl (2026-08-30) `daily_content` növbəyə çevrilmişdi
(`daily_content_item` + gündə 5 yuva) və `reschedule_daily_content()` RPC-si əlavə olunmuşdu.
Təfərrüat aşağıda, «Miqrasiyalar» və «`daily_content` VIEW» bölmələrində.

**Son tam sinxronlaşdırma: 2026-08-01** — canlı baza ilə tutuşdurulub (Supabase MCP, read-only).
Struktur tam uyğun çıxdı: 14 cədvəl + `translations` view, 14 PK, 6 FK, 8 CHECK, 22 indeks,
7 trigger, 40 RLS siyasəti, 8 funksiyanın hamısında `search_path` sabitlənib. RLS-i açıq olub
siyasətsiz cədvəl yoxdur, RLS-i bağlı cədvəl yoxdur, `anon`-un SELECT/INSERT-dən artıq icazəsi
yoxdur, köhnə `hadith_data` sxem qalığı yoxdur, `translations` view-da `security_invoker`
qoşulmayıb (aşağıdakı qeyd düzdür). Yenilənən: sətir sayları və funksiya siyahısı (aşağıda).

Aşağıda `admin` yazılan hər yerdə siyasətin gövdəsində konkret e-poçt ünvanı durur. **Ünvanın özü bu
repoda saxlanmır** (2026-08-11-də çıxarıldı) — yeni siyasət və ya trigger yazarkən lazım olsa bazadan
oxu:

```sql
select polname, pg_get_expr(polqual, polrelid) from pg_policy where polname like '%admin%';
```

## Miqrasiyalar

Hamısı 2026-07-27-də tətbiq olunub; skript faylları sonra silinib — bu sənəd yekun vəziyyətin
yeganə qeydidir.

| Miqrasiya | Nə etdi |
|---|---|
| `zakat_evidence` + `zakat_evidence_seed` (2026-12-30) | Zəkat bələdçisinin dəlil cədvəli: `salah_evidence` ilə eyni forma, CHECK, indeks, trigger, grant və iki RLS siyasəti (admin şərti `salah_evidence_write_admin`-dən `pg_get_expr` ilə); `kind` yalnız `evidence`/`dhikr`. Dolğu: 72 sətir, 42 mövzu. Cədvəl Oracle + Frankfurt, seed yalnız Oracle |
| `hadith_verse_link` + seed (2026-12-31) | hədis ↔ ayə/surə bağları (`tools/hadith-links/migration.sql`). `hadith(id)`-ə `on delete cascade`; forma CHECK-i `case` ilə (`surah`-da ayə boşdur, qalanında məcburidir); unikal indeks `(hadith_id, chapter_no, coalesce(verse_no,0), coalesce(verse_end,0))`; oxu hamıya, yazma admin (şərt `salah_evidence_write_admin`-dən). Dolğu 1394 sətir, `created_by is null`. Cədvəl Oracle + Frankfurt, seed yalnız Oracle |
| `iman_evidence` + seed (2026-12-30) | İman bələdçisinin dəlil cədvəli: `fasting_evidence` ilə eyni forma və hüquqlar. Dolğu: 157 sətir, 105 mövzu, md5 157/157. Cədvəl Oracle + Frankfurt, seed yalnız Oracle |
| `fasting_evidence` + seed (2026-12-30) | Oruc bələdçisinin dəlil cədvəli: `zakat_evidence` ilə eyni forma və hüquqlar. Dolğu: 95 sətir, 61 mövzu, md5 95/95. Cədvəl Oracle + Frankfurt, seed yalnız Oracle |
| `apk_bucket_sha256` (2026-12-15) | `apk` bucket-inin `allowed_mime_types`-ına `text/plain` əlavə olundu: hər APK-nın yanında `anamuslim-<versionCode>.apk.sha256` (64 hex) durur — `ApkStorage.upload` yazır, `SelfUpdater` endirmədən sonra yoxlayır, `deleteAllExcept` cütlükdə saxlayır/silir. Yalnız Oracle. **Eyni gün geri alındı** — SHA `app_builds.apk_sha256`-ya köçdü, sidecar silindi, mime yenə yalnız APK |
| `db_backup_paging` (2026-12-15) | `db-backup` Edge Function: `offset`/`limit` sonlu rəqəm deyilsə default-a düşür (`pageNumber`); əvvəl `"abc"`/`null` SQL-ə NaN/null kimi gedirdi, `limit null` isə bütün cədvəl deməkdir. Repo nüsxəsi `supabase/functions/db-backup/index.ts` serverdəki ilə eynidir. Yalnız Oracle |
| `inventory_bucket` (2026-12-14) | public `inventory` Storage bucket-i (siyasətsiz, 50 MB). Üçüncü tərəf yükləmələrinin güzgüsü: `alfaazplus/atlas/<skript>/6x.zip` + `alfaazplus/wbw_timings/wbw_a1.json.gz` (`AlfaazPlus/QuranAppInventory` GitHub reposundan, ≈5.5 MB) və `wbw_a1/v1/<NNN>.webm` (sözbəsöz surə səsləri, `dabatase/wbw_a1` release-indən, 114 fayl, ≈504 MB). Tətbiq əvvəl buradan oxuyur, alınmasa orijinala keçir (`InventoryMirror`). Tək söz klipləri (`audio.qurancdn.com`) güzgülənmir. Doldurmaq: `tools/inventory/mirror.py bucket|publish|verify`. Yalnız Oracle |
| `chapter_info_bucket` (2026-12-14) | public `chapter-info` Storage bucket-i (siyasətsiz, `wbw`/`tts` kimi; 1 MB, yalnız `application/json`). İçində `api.alfaazplus.com`-un surə məlumatının güzgüsü: `v1/<en|ar>/<1..114>.json` (228 fayl, upstream cavabı ilə eyni forma, `language_code` doldurulub) və öz tərcümələrimiz `v1/<az|ru|tr>/<1..114>.json` (342 fayl, 2026-12-31; mətnlər `tools/chapter-info/text/`, qurulması `translate.py`, yüklənməsi `mirror.py translations`). Səbəb: upstream Azərbaycandan TLS anında kəsilir. Tətbiq əvvəl buradan oxuyur, alınmasa upstream-ə düşür (`ChapterInfoApi`). Doldurmaq/yeniləmək: `tools/chapter-info/mirror.py bucket|publish|verify` (upstream serverdən çəkilir). Yalnız Oracle |
| `tts_bucket` (2026-11-13) | public `tts` Storage bucket-i (siyasətsiz — oxu public URL ilə hamıya, yazma yalnız service_role, `wbw` kimi), `insert into storage.buckets (id, name, public) values ('tts','tts',true)`. İçində hədisləri cihazda səsləndirən Piper modeli: `az-v1/` (11 fayl, ≈64 MB). Serverin `FILE_SIZE_LIMIT`-i 50 MB-dır, ona görə `model.onnx` 32 MiB-lıq hissələrlə (`az-v1.onnx.000/.001`) saxlanır, tətbiq birləşdirir (`OfflineVoiceModel`). Yükləmə: `tools/tts/voice/export_sherpa.py upload`. Yalnız Oracle — Frankfurt ehtiyatında yoxdur |
| `suggestion_images_story_second_admin` (2026-11-11) | `story_announcement` iki adminə açıqdır (şərt `lunar_announcement_write_admin`-dən kopyalanıb), mediasının getdiyi `suggestion-images` bucket-i isə yalnız birinə — ikinci admin hekayə sətrini yaza bilir, şəkil/videonu yox. `suggestion_images_insert/update/delete_admin` siyasətlərinə ikinci qol əlavə olundu: `name like 'story-%'` **və** `story_announcement_write_admin` şərti. Təklif şəkilləri (`feature-…`) əvvəlki kimi yalnız birinci adminindir. Şərtlər `pg_get_expr` ilə mövcud siyasətlərdən yığılır (e-poçt miqrasiyada yoxdur). Oracle-da psql ilə, Frankfurt ehtiyatında `apply_migration` ilə. Sınaq (`begin; … rollback;`): ikinci admin `story-…` yükləyir və silir, `feature-…` 42501 alır; birinci admin hər ikisini; yad hesab heç birini. ⚠️ Prefiks `StoryMediaStorage`-ın `namePrefix = "story"`-sinə bağlıdır — onu dəyişsən siyasəti də dəyiş |
| `prune_lunar_story_posters` (2027-01-02) | `prune_lunar_announcements()` videonun qapağını (`media[].poster`) da silir; əvvəl yalnız `url`-ə baxırdı və qapaq bucket-də sahibsiz qalardı. Gövdə mövcud funksiyadan oxunub bir sətri əvəz olunur (e-poçt miqrasiyada yoxdur). Sınaq (`begin; … rollback;`): 13 aylıq elanın videosu, qapağı və şəkli silinir, 11 aylığınkı qalır. Oracle-da psql ilə, Frankfurt ehtiyatında `apply_migration` ilə. |
| `prune_lunar_allow_storage_delete` (2026-11-11) | `prune_lunar_announcements()` self-host-da **hər çağırışda 403** verirdi: Storage-ın `protect_objects_delete` trigger-i SQL ilə `storage.objects` silməsini bloklayır (42501) və **statement səviyyəlidir** — silinəsi sətir olmasa da işə düşür, ona görə 12 aydan köhnə elan olmadığı halda da funksiya yıxılırdı (admin elan yayımlayanda 3 dəfədən 3-ü). İndi funksiya silmədən əvvəl `set_config('storage.allow_delete_query', 'true', true)` qoyur, sonra bağlayır. Admin siyahısı köhnə gövdədən oxunur (e-poçt miqrasiyada yoxdur). Oracle-da psql ilə, Frankfurt ehtiyatında `apply_migration` ilə. Sınaq: `begin; … rollback;` içində elan «köhnəldilib» admin kimi çağırıldı → 1 elan + 1 fayl sətri silindi, yad hesab `forbidden` aldı. ⚠️ SQL silməsi yalnız **metadata sətrini** götürür — fayl diskdə (`/opt/supabase/volumes/storage`) yetim qalır; ildə ~12 şəkil olduğu üçün qəbul edilib |
| `suggestion_reports` (2026-10-17) | ictimai təklifə anonim **şikayət** (App Review 1.2 — «təhqiramiz məzmunu bildirmə yolu»): `suggestion_reports` cədvəli (FK `suggestions.id` **`on delete cascade`**, `reason ∈ offensive/spam/other`, `status ∈ pending/dismissed`), admin-only RLS (şərt `suggestions_write_admin`-dən `pg_get_expr` ilə kopyalanır), aqreqat view `suggestion_report_summary` (`security_invoker`, yalnız `authenticated`) və `report_suggestion(p_suggestion_id, p_reason)` RPC-si (`SECURITY DEFINER`, anon+authenticated). Əvvəl `begin; … rollback;` içində anon/redaktor/admin rolları ilə sınandı. Oracle + Frankfurt (ehtiyatda SQL Editor ilə; grant, RLS şərti və RPC Oracle ilə tutuşduruldu) |
| `quran_wbw_az` (2026-10-15) | azərbaycanca sözbəsöz: `quran_wbw_az` (surə, ayə, `word_index` PK; `arabic`, `gloss`, `transliteration`, `status ∈ ok/stale`, `source_md5`), oxu hamıya, yeniləmə admin, insert/delete yalnız `postgres`; `mark_wbw_az_stale()` trigger-i (`SECURITY DEFINER`, execute geri alınıb) və public `wbw` bucket-i (paket + öz manifest). Yalnız Oracle — tətbiq paketi storage-dan endirir, cədvəli oxumur. Skript: `tools/wbw-az/migration.sql` |
| `story_likes` (2026-10-08) | hekayə bəyənmələri: `suggestions`, `lunar_announcement`, `story_announcement`-ə `like_count int NN = 0` (CHECK ≥0) + `like_story(p_kind, p_id, p_delta ±1)` RPC — `SECURITY DEFINER`, anon+authenticated, növ `feature`/`lunar`/`announcement`; vaxtı keçmiş elan bəyənilmir. «Bu cihaz bəyənib» cihazdadır (`story_liked`). Oracle + Frankfurt |
| `story_announcement` (2026-10-08) | müstəqil hekayə («Elanlar»): media + qeyd + `expires_at`, 2 RLS siyasəti (admin şərti `lunar_announcement_write_admin`-dən `pg_get_expr` ilə kopyalanır — e-poçt miqrasiyada yoxdur), `increment_story_announcement_view()` RPC. Oracle-da psql ilə, Frankfurt ehtiyatında `apply_migration` ilə — gecəlik data-only sinxron cədvəlin ehtiyatda da olmasını tələb edir |
| `rls_auto_enable_revoke_execute` (2026-10-07, **yalnız Frankfurt layihəsində**) | Supabase-in yeni layihədə yaratdığı `rls_auto_enable()` event trigger funksiyasından `public`/`anon`/`authenticated` `EXECUTE`-i geri alındı — köhnə layihə ilə eyni vəziyyət |
| `security_audit_hardening_2026_10_07` (2026-10-07) | dua/əsma/həcc/namaz yazması yalnız admin; `app_logs` anonim insert-i bağlandı; `translations` → `security_invoker` (+ `anon` `SELECT` `quran_edits`); `verse_reports` SELECT/UPDATE admin; `anon`/`authenticated`-dən `TRUNCATE`/`REFERENCES`/`TRIGGER`; `lunar_announcement`-də `anon` yazma grant-ları. Hamısı əvvəl `begin; … rollback;` içində anon/redaktor/admin rolları ilə sınandı |
| `dua_qurandan_movzu_basliqlari` (2026-10-07) | `dua_unique_excerpt` alt başlığı da daxil edir; 12 `dua_subcategory` (sort 16–27), 15 dua köçdü, 15 peyğəmbər duası nüsxələndi (`insert … select`); xəritə dəqiq bir baş sətrə düşmürsə `raise exception` |
| `dua_qurandan_dualar_seed_1..4` (2026-10-07) | «Qurandan dualar»: 1 `dua_category` (sort 0), 17 `dua_subcategory`, 105 `dua` sətri (`source_type = 'quran'`); ərəbcə base64 literal (serverdə Quran ərəbcəsi yoxdur), bir alət çağırışına sığsın deyə 4 hissə |
| `dua_nebi_dualari_seed_2` (2026-10-06) | İkinci dalğa: 2 `dua_category` (sort 24–25), 21 `dua` sətri; eyni `substr` üsulu, hissə yoxdur |
| `dua_nebi_dualari_seed` (2026-10-06) | Dua bölməsi: 15 `dua_category`, 4 `dua_subcategory` (Namaz), 91 `dua` sətri (89 dua, biri 3 hissəli); çıxarışlar server tərəfli `substr`, `heads` CTE-si hissələri `part_of_id` ilə baş sətrə bağlayır |
| `salah_evidence_seed_phase4` (2026-10-04) | Mərhələ 4 dolğusu: 114 sətir, 78 mövzu (№ 511–595), üç gecə duası `dhikr` kimi; eyni server tərəfli `substr` üsulu |
| `salah_evidence_seed_phase3` (2026-10-04) | Mərhələ 3 dolğusu: 153 sətir, 97 mövzu (№ 371–510); Mərhələ 2 ilə eyni server tərəfli `substr` üsulu |
| `salah_evidence_seed_phase2` (2026-10-04) | Mərhələ 2 dolğusu: 106 sətir, 68 mövzu; çıxarışlar `substr(hadith.text_ar/text_az/note, …)` ilə server tərəfdə kəsilir |
| `salah_evidence` + `salah_evidence_seed` (2026-10-04) | Namaz bələdçisinin dəlil cədvəli: `hajj_evidence` ilə eyni forma, CHECK, indeks, trigger, 4 RLS siyasəti və grant-lar; `kind` CHECK-ə `women` əlavə olunub. Dolğu: 80 sətir (Təharət) |
| `hajj_evidence` + `hajj_evidence_seed` (2026-10-03) | Həcc bələdçisinin dəlil/zikr cədvəli: `topic` (CHECK `^[a-z][a-z0-9_]{0,39}$`), `kind` (`evidence`/`dhikr`), mənbə forması `asma_evidence_source_shape` ilə eyni (`case` — null-da keçmir), `(topic, md5(text_ar), mənbə)` unikal, `set_dua_updated_at()` trigger-i, 4 RLS siyasəti; `revoke all` + yalnız lazımi grant-lar. Dolğu: 32 sətir |
| `db_backup_system` + `db_backup_cron_jobs` + `db_backup_pg_net_schema` (2026-09-18) | **avtomatik yedək**: `pg_cron` + `pg_net`, `backup_runs` jurnalı, `backup_table_list()` / `backup_table_json()` / `backup_secret_ok()`. `db_backup_drop_gdrive_leg` + `db_backup_drop_storage_leg` (eyni gün): Google Drive ayağı, sonra Storage bucket-i, cron və `pg_cron`/`pg_net` də götürüldü — serverdə **yalnız oxu qapısı** qaldı, yedəyi cihazlar alır (aşağıda `db-backup`) |
| `apk_bucket` (2026-11-15) | public `apk` bucket-i (hədd 250 MB, yalnız `application/vnd.android.package-archive`) — mağazadan kənar Android APK-sı, fayl `anamuslim-<versionCode>.apk`. Siyasətlər `suggestion_images_*`-dən köçürülüb: `apk_read` (hamı), `apk_insert_admin`/`apk_update_admin`/`apk_delete_admin`. Admin Ayarlar → «Buraxılış Bildirişi»ndən yükləyir, `direct` build oradan çəkir (`ApkStorage`, `SelfUpdater`). **Yalnız Oracle-da**: storage-ın ümumi `FILE_SIZE_LIMIT`-i `docker-compose.yml`-də 50 → 250 MB qaldırıldı (yedək `docker-compose.yml.bak-2026-11-15-apk`); Frankfurt ehtiyatında bucket yoxdur (pulsuz planın fayl həddi 50 MB) — ehtiyata keçiddə tətbiqdaxili yeniləmə 400/404 alır və «alınmadı» göstərir. **Envoy storage həddi:** `/opt/supabase/volumes/api/envoy/lds.template.yaml`-da `/storage/v1/` marşrutunun `timeout`-u 30s → **3600s** (yedək `….bak-2026-11-15-storage-timeout`); 30 saniyədə hər storage sorğusu kəsilirdi (`ABORTED REQ`, 131 MB 30–37 s-də qırılırdı). ⚠️ `update.sh`/Supabase yeniləməsi bu faylı yenidən yaza bilər — yeniləmədən sonra yoxla. Tətbiq tərəfi kəsilməyə onsuz da dözür (`SelfUpdater` Range ilə davam edir) |
| `lunar_announcement` + `lunar_media_bucket_and_prune` (2026-09-15) | adminin «ayı gördük» elanı: ayın 1-i, uzunluğu (29/30), görünmə anı, media; `lunar-media` bucket-i və 12 aylıq `prune_lunar_announcements()` |
| `suggestions_publish_rejected` (2026-09-15) | `suggestions.status`-a `rejected` əlavə olundu; trigger rədd edilmiş təklifi **silmək əvəzinə** `rejected` statusu ilə yayımlayır |
| `dua_parts` (2026-09-17) | çoxhissəli dua: `dua.part_of_id` (self-FK → `dua.id`, **`on delete cascade`**) + `dua.part_no` (`default 1`, CHECK 1..5), `(part_of_id, part_no)` unikal + adi indeks (partial), `dua_part_not_self` CHECK və `dua_part_head_only()` trigger-i (hissə **yalnız baş sətrə** bağlana bilər — zəncir olmasın). Hissə ayrı cədvəl deyil: hər hissə öz mənbəyi, öz oxunuşu və öz `repeat_count`-u ilə adi `dua` sətridir, ona görə `dua_unique_excerpt` toxunulmadı |
| `asma_auto_hidden` (2026-09-17) | avtomatik uyğunlaşdırılmış ayələrin admin filtri: cədvəl + RLS (oxu hamıya, yazma `asma_name`-dəki eyni admin predikatı ilə) + `anon`-un defolt yazma grant-larının geri alınması |
| `asma_name_add_sort_no` (2026-09-17) | `asma_name.sort_no` (admin sürükləyib düzür) + `(sort_no, no)` indeksi; ilk qurulumda `sort_no = no`. `no`-ya toxunulmur — o, PK və `asma_evidence.name_no`-nun hədəfidir. Ayrıca RLS lazım deyil: cədvəl onsuz da admin-only yazmadır |
| `asma_show_only_hashr_names_and_optional_translation` (2026-09-15) | `is_visible` yalnız 1–13 (Həşr 59:22-24) üçün açıq; `text_az` uzunluq CHECK-i sıfıra icazə verir |
| `dua_unique_per_source_not_per_text` (2026-09-15) | dublikat indeksləri `(hadith_id, chapter_no, verse_no)` ilə genişləndi — eyni parça **başqa mənbədən** qanunidir |
| `dua_subcategory_and_transliteration` (2026-09-15) | `dua_subcategory` cədvəli (+RLS, grant, trigger), `dua.subcategory_slug` (**`on delete set null`**), `dua.transliteration`, `asma_evidence.transliteration` |
| `asma_evidence_count_view` (2026-09-15) | ad → dəlil sayı view-u (`security_invoker`, yalnız SELECT); klient sayı sətirləri çəkərək yox, buradan alır |
| `dua_count_and_asma_visibility` (2026-09-15) | `dua.repeat_count` (1..100000 CHECK) və `asma_name.is_visible` + `(is_visible, no)` indeksi |
| `dua_and_asma_tables` (2026-09-15) | Dualar və Əsmaül Hüsnə: `dua_category`, `dua`, `asma_name`, `asma_evidence`; `set_dua_updated_at()` trigger funksiyası; `anon` yalnız SELECT |
| `asma_name_seed` (2026-09-15) | 99 adın ərəbcəsi, transliterasiyası və azərbaycanca mənası (`on conflict do update` — təkrar işlədilə bilər) |
| `app_builds_release_history` (2026-12-15, Oracle + ehtiyat) | `app_builds` (identity PK, `unique(platform, version_code)`, status/rollout/apk CHECK-ləri `case` ilə, `published_at` trigger-i, RLS: public yalnız `published`, admin hamısı, silmə yalnız `draft`) + `app_update_policy` (platforma PK, public read, admin update) + `is_release_admin()` + `app_releases_sync()` / `app_builds_sync_legacy` trigger-ləri; köhnə `app_releases`-dən seed (android 202611151, ios 74 published; siyasət min/store_url köçdü, `android_apk` 0-dan başladı); `app_releases_admin_all` silindi |
| `app_releases_apk_channel` (2026-11-15, Oracle + ehtiyat) | `app_releases.platform` CHECK (`android`, `android_apk`, `ios`) + boş `android_apk` sətri — `direct` build-in ayrıca yeniləmə kanalı; `android` Play-dir |
| `translation_review_2026_10_14` (2026-10-14, Oracle + ehtiyat) | tərcümə yoxlanışı: `quran_edits.reason`, oxu siyasəti `quran_edits_select_review` (giriş etmiş hər kəs `editor_email = 'translation-audit'` sətirlərini görür), kataloq CHECK-inə `text_review`, `translations` view-una sonda `text_review`/`note_review`, `az-review` kitabı (`is_public = false`). Ardınca 1068 gözləyən təklif yazıldı (`tools/quran-audit/`, md5 yoxlanıb) — **əsas cədvələ toxunulmayıb** |
| `hadith_turkish_columns` (2026-12-07, Oracle + ehtiyat) | Muheyminin **türkcə AI tərcüməsi**: `hadith.text_tr/source_tr/note_tr` və dörd struktur cədvəlinə `name_tr`. Doldurulub (`tools/muheymin-tr/publish_tr.py` → `out/publish_tr.sql`, id/slug üzrə update): hədis 3998, cild 7, kitab 41, bab 1293, alt-bab 530. «Müminlerin Yolu» (`my1`) əslən türkcədir — orada `*_tr` boşdur, tətbiq `text_az`-ı göstərir. Tətbiq türkcə sütunları **yalnız türkcə interfeys + türkcə rejimdə** endirir (`HadithSyncEngine` hədis sütunlarını adbaad seçir, `select *` yox); Room `HadithDatabase` v5 (`MIGRATION_4_5`). Təsdiq trigger-i `*_tr` sütunlarına toxunmur — AZ düzəlişi türkcə mətni yeniləmir |
| `hadith_edits_reason` (2026-12-07, Oracle + ehtiyat) | `hadith_edits.reason text` — təklifin səbəbi, təsdiq trigger-i onu köçürmür. Ardınca Muheymin AZ↔AR yoxlanışından **1635 gözləyən təklif** yazıldı (`editor_email = 'muheymin-audit'`, `tools/muheymin-tr/edits.py`): `text_az`/`source` yalnız dəyişəndə dolu, qalan sahələr null (trigger `coalesce` edir), `note` qəsdən null. Hər insert bazanın cari mətni dump ilə eyni olduqda keçir. Geri almaq: `delete from hadith_edits where editor_email = 'muheymin-audit' and status = 'pending'` |
| `restore_footnotes_2026_10_20` (2026-10-20, yalnız Oracle; ehtiyata gecəlik köçürmə ilə gedir) | **yalnız data**, sxem dəyişmir: haşiyə nömrələri qalır qərarı — gözləyən `translation-audit` təkliflərindən «yetim dipnot rəqəmi silindi» addımı geri alındı (`tools/quran-audit/restore_footnotes.py`): 42 təklifə nömrə qaytarıldı, yeganə dəyişikliyi nömrə silmək olan 160 təklif silindi (1072 → 912). Bir tranzaksiyada, md5 qoruyucusu + say yoxlaması ilə; ixrac nüsxəsi `tools/quran-audit/out/pending_backup_2026-10-20.json` (gitignore). Əl düzəlişinin içində nömrəsi silinmiş 7 təklif də `out/restore_footnotes_manual.sql` ilə düzəldildi — heç bir gözləyən təklifdə əsas mətndən az nömrə qalmayıb |
| `quran_alt_translation` (2026-09-05) | ikinci Azərbaycanca tərcümə: `quran_translations_data.text_alt`/`note_alt`, `translations` view-una həmin sütunlar, kataloq cədvəli `quran_translation_books`, toplu yazma RPC-si `import_translation_text` |
| `quran_translation_books_grant_hardening` (2026-09-05) | yeni kataloq cədvəlində `anon`-un defolt INSERT/UPDATE/DELETE/TRUNCATE grant-ları geri alındı (`rls_hardening` qaydasının davamı) |
| `rls_hardening` | anon-un yazma deşikləri bağlandı, artıq table-level grant-lar geri alındı |
| `hadith_name_ar` | hədis struktur cədvəllərinə `name_ar` sütunları |
| `verse_reports` | ayə bildirişləri cədvəli, CHECK-lər və indekslər |
| `hadith_edits_approval` | hədis moderasiyası: `hadith_edits` üçün RLS siyasətləri, sınıq `process_hadith_approval()` götürüldü, təsdiqdə bütün sahələr köçür, yeni hədis təklifi üçün insert yolu, `status` NOT NULL |
| `edits_hardening` | Quran moderasiyası (təkrar trigger, `coalesce`, admin-only təsdiq), `quran_edits.verse_no`, `hadith` DELETE admin-only, `quran_translations_data` yazma admin-only + unikal `id` indeksi, `translations` view grant-ları, idarəetmə cədvəlləri, 17 ölü funksiya silindi |
| funksiya gigiyenası | `reject_hadith_from_edits` silindi, 6 canlı funksiyada `search_path` sabitləndi, trigger funksiyalarından `EXECUTE` geri alındı (Supabase linter tapıntıları) |
| `app_releases` (2026-07-31) | tətbiq buraxılış bildirişi cədvəli: platforma başına bir sətir, public read / admin write, `updated_at` trigger-i |
| `suggestions_story_targeting` (2026-08-31) | `suggestions.platform` (`all`/`ios`/`android`, CHECK) + `min_app_version` (buraxılış **adı**) — hekayə yalnız funksiyanı almış platformada və sürümdə görünür |
| `daily_content_view_readonly` (2026-08-31) | `daily_content` VIEW-undan `anon`/`authenticated` üçün INSERT/UPDATE/DELETE/TRUNCATE geri alındı və `security_invoker = true` qoyuldu — view avto-yenilənən idi və sahibin hüququ ilə işlədiyi üçün `daily_content_item`-in admin-only RLS-ini **keçirdi** |
| `suggestions_feature_image` (2026-08-30) | `suggestions.image_url` + public `suggestion-images` bucket (oxu hamıya, yazma admin) — «əlavə olunan funksiya buradadır» ekran görüntüsü |
| `suggestions_note_and_views` (2026-08-30) | `suggestions.note` (hekayədə görünən admin qeydi, ≤300) + `view_count` və `mark_suggestion_viewed()` RPC-si |
| `suggestions_media_list` (2026-08-30) | tək `image_url` → `media jsonb` massivi (`[{"url","type"}]`, `type ∈ image|video`), mövcud şəkillər köçürüldü; bucket 50 MB + `video/mp4`, `video/quicktime` |
| `suggestions` (2026-08-30) | istifadəçi təklifləri: `suggestion_submissions` (növbə) + `suggestions` (təsdiqlənmiş, ictimai), təsdiq trigger-i, 3 anonim RPC. **Kimlik saxlanmır** — aşağıya bax |
| `daily_content_queue_slots` (2026-08-30) | günün ayəsi **növbəsi**: `daily_content` → `daily_content_item`, gündə 5 yuva (`slot_index`), ayə aralığı (`verse_end`), hədis çıxarışı (`excerpt_ar`/`excerpt_az`), `(date, slot_index)` **DEFERRABLE** unikal; köhnə ad slot 0-ı göstərən **view** kimi qaldı |
| `daily_content_reschedule_rpc` (2026-08-30) | `reschedule_daily_content(jsonb)` — növbənin yerdəyişməsi bir ifadə ilə (upsert `GENERATED ALWAYS` id-yə görə yaramır) |
| `daily_content_view_count` (2026-08-30) | `daily_content_item.view_count` + `increment_daily_content_view(bigint)` RPC — hekayənin baxış sayı (kimlik saxlanmır) |
| `publish_rejection_reason` (2026-09-17) | rədd səbəbi ictimai olur: `admin_note` → `suggestions.note` (trigger `after update of status, **admin_note**`), mövcud iki sətir backfill edildi; `suggestions_note_len` 300 → **1000** və `suggestion_submissions.admin_note`-a ilk dəfə eyni hədd qoyuldu. Həmçinin `lunar_announcement.view_count` + `increment_lunar_announcement_view(bigint)` RPC |

---

## Cədvəllər

| Cədvəl | Sətir | Qeyd |
|---|---|---|
| `app_logs` | 0 | çökmə/loq qeydləri; `anon` yalnız INSERT, oxu/silmə admin |
| `asma_evidence` | 980 | bir Əsmaül Hüsnə adına dəlil olan ayə/hədis çıxarışı; **bir ada çox dəlil**. 2026-11-13: Quranda keçən 71 adın (Allah xaric — onu avtomatik siyahı göstərir) **hər ayəsi** bir sətir kimi doldu: `text_ar` = adın mushaf sözü (`quranapp.db` `ayah_words`, `script_id = 1`, vəqf işarələri atılıb), `text_az` = tərcüməçinin həmin sözü + yanındakı mötərizəli izahı, `source` = «Sürə ayə». Seçim qaydası: tərcüməçinin adı **böyük hərflə** yazdığı yerlər + əl ilə yoxlanmış siyahılar (Şahid, Vəkil, Haqq, Vəli, Qadir kiçik hərflə gedir). Yedək: serverdə `~/asma-backup/asma_2026-11-13.sql` |
| `asma_evidence_count` | — | **VIEW** — `asma_evidence`-in ad üzrə sayı (siyahıdakı nişan) |
| `asma_name` | 99 | **Əsmaül Hüsnə** — sabit siyahı, yalnız admin yazır. 2026-11-13: yalnız Quranda keçən **72 ad** görünür (Allah 1, ər-Rahmən 2, ər-Rahim 3, sonra admin sırası); 27-si (Qabid, Xafid, Muizz… — Quranda bu formada yoxdur) gizlidir. `sort_no` 1..99 kimi yenidən nömrələndi (görünənlər əvvəl). 2026-11-14: **`no = 64` artıq əl-Vacid deyil, əl-Vitr-dir** (الْوِتْرُ, «Tək olan, təki sevən») — Vacid nə Quranda, nə Muheymin hədislərində keçmirdi, `no` CHECK-i (1..99) dəyişməsin deyə sətir yenidən işlədildi. Dəlili: hədis № 2815 (`hadith_id = 3208`, Muheymin 7). Eyni gün hədisdə keçən adlar da açıldı: əl-Muqaddim (71) və əl-Muəxxir (72) — № 2865 (`hadith_id = 3258`); **`no = 65` artıq əl-Macid deyil, əş-Şafi-dir** (الشَّافِي, «Şəfa verən») — № 2389 (`hadith_id = 2913`). Kitab bu duaları tərcümə etmir, `text_az` kitabın öz transliterasiyasıdır. İndi **76 ad** görünür (Vitr 73, Muqaddim 74, Muəxxir 75, Şafi 76). Yedəklər: `~/asma-backup/asma_2026-11-14_pre_vitr.sql`, `…_pre_hadith_names.sql`. 2026-11-15: əl-Muhsi (57) və əl-Bais (49) **silindi**, eyni nömrələrlə yeni sətir: **ər-Rəbb (57)** — 844 ayə (tərcüməçi «Rəbb/Rəb…» böyük hərflə yazır; insana «ağa» deyilən 15 ayə kənarda) və **əl-İlah (49)** — 62 ayə (Allaha aid; buzov, «həvasını ilah edən», Fironun «Musanın ilahı» və ritorik «Allahdan başqa hansı ilah» ayələri kənarda). Görünən **78 ad**; sıra: Allah 1, ər-Rahmən 2, **ər-Rəbb 3**, ər-Rahim 4 … əl-İlah 78. Qalan 21 gizli sətir **boşdur**: `name_ar = ''`, `meaning = ''`, `transliteration` = sıra nömrəsi (79–99) — dəlil tapılanda admin doldurur (redaktə dialoqu üç sahəni dolu tələb edir). Bunun üçün `asma_name_meaning_len` CHECK-i `char_length(meaning) <= 300`-ə yumşaldıldı (Oracle **və** Frankfurt ehtiyatı). ⚠️ Boş sətri doldurmadan «görünən» etmə — adi istifadəçi adsız sətir görər. Yedək: `…_2026-11-15_pre_rabb_ilah.sql` |
| `zakat_evidence` | 72 | **Zəkat bələdçisi** — mövzuya (`topic`, `ZakatTopic`) bağlı hədis/ayə çıxarışı; `kind`: `evidence` / `dhikr`. Oxu hamıya, yazma yalnız admin |
| `iman_evidence` | 157 | **İman bələdçisi** — mövzuya (`topic`, `ImanTopic`) bağlı hədis/ayə çıxarışı; `kind`: `evidence` / `dhikr`. Oxu hamıya, yazma yalnız admin |
| `fasting_evidence` | 95 | **Oruc bələdçisi** — mövzuya (`topic`, `FastingTopic`) bağlı hədis/ayə çıxarışı; `kind`: `evidence` / `dhikr`. Oxu hamıya, yazma yalnız admin |
| `salah_evidence` | 453 | **Namaz bələdçisi** — mövzuya (`topic`, `SalahTopic`) bağlı hədis/ayə çıxarışı; `kind`: `evidence` / `dhikr` / `women`. Oxu hamıya, yazma sahib + admin |
| `hajj_evidence` | 108 | **Həcc və Ümrə bələdçisi** — mövzuya (`topic`) bağlı hədis/ayə çıxarışı; `kind = dhikr` zikr kimi göstərilir. Oxu hamıya, yazma sahib + admin |
| `app_builds` | 3 | **buraxılış tarixçəsi** — hər build bir sətir (`draft`/`published`/`halted`, APK-da rollout %, fayl/SHA/imza); 2026.12.15+ tətbiq yeniləmə qərarını buradan verir |
| `app_update_policy` | 3 | kanal başına məcburi yeniləmə: `min_supported_version_code`, `message` (dil → mətn), `store_url` |
| `app_releases` | 3 | **köhnə build-lər üçün** (≤ 2026.12.07): trigger `app_builds` + siyasətdən doldurur, əl ilə yazılmır |
| `dua` | 0 | **dualar** — bir başlığa bağlanmış hədis/ayə çıxarışı |
| `dua_category` | 0 | dua başlıqları («Səhər duaları» …) |
| `dua_subcategory` | 0 | alt başlıqlar; **məcburi deyil** — dua birbaşa başlığın altında da dura bilər |
| `daily_content_item` | 22 | **günün ayəsi/hədisi növbəsi**; gündə 5 yuva, yazma admin, oxu hamıya |
| `daily_content` | — | **VIEW** — `daily_content_item`-in `slot_index = 0` sətirləri (köhnə tətbiq buraxılışları üçün) |
| `lunar_announcement` | 0 | **qəməri ay elanı** — ay başına bir sətir, yazma admin, oxu hamıya |
| `hadith` | 289 | **əsas hədis cədvəli** (əvvəllər `hadith_data` — PK və sequence hələ o adı daşıyır) |
| `hadith_book` | 3 | kitab |
| `hadith_chapter` | 99 | bab |
| `hadith_edits` | 1635 | redaktor təklifləri (moderasiya); 2026-12-07: hamısı `muheymin-audit` gözləyən təklifləri |
| `hadith_sub_chapter` | 61 | alt-bab |
| `hadith_verse_link` | 1394 | **hədis ↔ ayə/surə bağları**; `kind`: `revelation` (nazil olması) / `quote` (ayə keçir) / `chapter` (müəllifin babı) / `surah` (bütöv surə, `verse_no` boş). `is_repeat` = başqa yerdəki təkrar, siyahıda göstərilmir. `created_by is null` = generatorun sətri. Oxu hamıya, yazma yalnız admin |
| `hadith_volume` | 2 | cild; sıra sütunu yoxdur, tətbiq slug ilə düzür, Səbilur-Rəşad (`sr1`) həmişə birincidir (`HadithDao.VOLUMES_IN_ORDER`) |
| `quran_edits` | 0 | tərcümə təklifləri — **2026-08-01-də boşdur** (07-27-dəki 34 gözləyən təklifi admin özü emal edib) |
| `quran_translations_data` | 6236 | **əsas tərcümə cədvəli** — bir sətirdə iki tərcümə (`text` və `text_alt`) |
| `quran_translation_books` | 2 | **tərcümə kataloqu** — hansı kitab var, hansı sütundadır, hamıya açıqdırmı; oxu hamıya, yazma admin |
| `resource_updates` | 1 | klient üçün versiya sayğacı (public read) |
| `resource_updates_admin` | 1 | admin yazır, trigger `resource_updates`-ə köçürür |
| `suggestion_submissions` | 0 | **istifadəçi təklifləri, moderasiya növbəsi** — yalnız admin oxuyur; yazma yalnız `submit_suggestion()` RPC-si ilə |
| `suggestions` | 0 | təsdiqlənmiş təkliflər, hamıya görünür; `vote_count` sayğacı |
| `suggestion_reports` | 0 | ictimai təkliflərə anonim şikayətlər — yalnız admin oxuyur; yazma yalnız `report_suggestion()` RPC-si ilə |
| `verse_reports` | 0 | ayə səhv bildirişləri |
| `translations` | — | **VIEW** (`quran_translations_data` üzərində, aşağıda) |

RLS bütün 21 cədvəldə **aktivdir** və hamısının ən azı bir siyasəti var.

### Sütunlar

```
app_logs                id bigint NN · type text NN · stack_trace text NN · device_info text NN
                        app_version text NN · place text · created_at timestamptz NN = now()

app_builds              id bigint NN (identity) · platform text NN ∈ (android, android_apk, ios) · version_code bigint NN > 0
                        version_name text NN (1..32) · apk_path text (^anamuslim-[0-9]+\.apk$, = versionCode)
                        apk_size bigint · apk_sha256 text (64 hex) · signer_sha256 text (64 hex) · min_sdk int NN = 24
                        release_notes jsonb NN = '{}' · status text NN = 'draft' ∈ (draft, published, halted)
                        rollout_percent int NN = 100 (0..100; mağaza kanalında 100) · published_at timestamptz
                        created_at/updated_at timestamptz NN · created_by uuid → auth.users · unique(platform, version_code)
                        apk_* sahələri android_apk-da məcburi, mağaza kanallarında null (case CHECK)

app_update_policy       platform text NN (PK) · min_supported_version_code bigint NN = 0 · message jsonb NN = '{}'
                        store_url text (^https://) · updated_at timestamptz NN

app_releases            platform text NN (PK) ∈ (android, android_apk, ios) · latest_version bigint NN = 0
                        latest_version_name text · min_version bigint NN = 0 · action_url text
                        release_notes jsonb NN = '{}' · updated_at timestamptz NN = now()
                        release_notes formatı: {"az": ["sətir", …], "en": [...]} — dil kodu → sətirlər

daily_content_item      id bigint NN (identity, GENERATED ALWAYS) · content_type text NN
                        chapter_no int · verse_no int · verse_end int · hadith_id bigint
                        text_ar text NN · text_az text NN · excerpt_ar text · excerpt_az text
                        source text · date date NN = CURRENT_DATE · slot_index int NN = 0
                        view_count int NN = 0 · created_at timestamptz = now() · created_by uuid
                        ℹ️ `view_count` → hekayəyə baxış sayı; yalnız `increment_daily_content_view()`
                           artırır. **Səs cədvəli kimi baxış cədvəli yoxdur** — «bu cihaz saydımı»
                           sualının cavabı cihazdadır (`VersePreferences`), baza kimin baxdığını bilmir.
                        ℹ️ `verse_no`..`verse_end` → **çoxayəli** element (aralıq bir gündə bir yuva tutur)
                        ℹ️ `excerpt_*` → hədisin yalnız göstəriləcək hissəsi; null olanda tam mətn
                        ℹ️ `slot_index` 0..4 → günün beş bildiriş yuvası, saatlar tətbiqdədir
                           (`DailyContentSchedule.SLOT_TIMES`: 08:00 / 12:00 / 15:00 / 18:00 / 21:00)
                        ⚠️ `id` **GENERATED ALWAYS**-dır: açıq id ilə upsert mümkün deyil, ona görə
                           yerdəyişmə `reschedule_daily_content()` RPC-sindən keçir

hadith                  id bigint NN = nextval('hadith_data_id_seq') · chapter_slug text
                        sub_chapter_slug text · hadith_no int · text_ar text · text_az text
                        source text · note text · updated_at timestamptz = now() · chapter_no int
                        text_tr text · source_tr text · note_tr text

hadith_volume           slug text NN (PK) · name text NN · author text · updated_at timestamptz = now()
                        name_ar text · description text · name_tr text
hadith_book             slug text NN (PK) · volume_slug text · book_no int NN · name text NN
                        updated_at timestamptz = now() · name_ar text · name_tr text
hadith_chapter          slug text NN (PK) · book_slug text · chapter_no int NN · name text NN
                        updated_at timestamptz = now() · name_ar text · name_tr text
hadith_sub_chapter      slug text NN (PK) · chapter_slug text · sub_chapter_no int NN · name text NN
                        updated_at timestamptz = now() · name_ar text · name_tr text

hadith_verse_link       id bigint NN identity (PK) · hadith_id bigint NN (FK → hadith.id, CASCADE)
                        chapter_no int NN · verse_no int · verse_end int · kind text NN
                        is_repeat bool NN = false · created_by uuid = auth.uid() (FK → auth.users.id, SET NULL)
                        created_at timestamptz NN = now()

hadith_edits            id bigint NN = nextval('hadith_edits_id_seq') · hadith_id bigint
                        chapter_slug text · sub_chapter_slug text · hadith_no int
                        text_ar text · text_az text · source text · note text
                        editor_email text NN · status text NN = 'pending' · created_at timestamptz = now()
                        chapter_no int · user_id uuid · is_delete bool NN = false · reason text
                        ℹ️ `reason` — təklifin səbəbi (yoxlanış təklifləri); təsdiqdə `hadith`-ə köçmür.
                           `note`-dan fərqlidir: `note` hədisin öz haşiyəsidir və köçür.
                           `editor_email = 'muheymin-audit'` sətirləri Muheymin AZ↔AR yoxlanışının təklifləridir
                           (bax `tools/muheymin-tr/README.md`); ⚠️ ilə başlayan səbəb ayrıca baxılmalıdır
                        ℹ️ `updated_at` yoxdur (tətbiq də gözləmir)
                        ℹ️ `is_delete = true` → sətir düzəliş yox, **silmə tələbidir**; təsdiqdə
                           `hadith` sətri silinir, mətn sahələri yalnız paneldə göstərmək üçündür

quran_edits             id bigint NN · translation_id bigint · new_text text NN · editor_email text NN
                        is_approved bool = false · created_at timestamptz = now()
                        user_id uuid = auth.uid() · chapter_no bigint · note text · verse_no bigint
                        reason text
                        ℹ️ `reason` — təklifin səbəbi (tərcümə yoxlanışı); təsdiq trigger-i onu köçürmür.
                           `editor_email = 'translation-audit'`, `user_id = null` sətirləri yoxlanışın
                           təklifləridir — heç bir hesabın e-poçtu deyil, ona görə view-un `coalesce`-u
                           onları heç kimin əsas mətninə qarışdırmır (bax `tools/quran-audit/README.md`).

quran_translations_data id bigint NN · chapter_no bigint NN · verse_no bigint NN · slug text NN
                        text text NN · updated_at text NN = now() · note text
                        text_alt text · note_alt text
                        ℹ️ `text_alt`/`note_alt` **ikinci tərcümədir**, ayrı sətir deyil: sətirlər
                           eyni `slug = 'az'` sətirləridir, dəyişən sütundur. Ayə uyğunluğu birə-bir
                           olduğu üçün yeni tərcümə köhnəsinə toxunmadan doldurulur. Hansı sütunun
                           hansı kitab olduğunu `quran_translation_books.source_column` deyir.

quran_translation_books slug text NN (PK) · source_column text NN = 'text'
                        book_name text NN = '' · author_name text NN = ''
                        lang_code text NN = 'az' · lang_name text NN = 'Azərbaycan'
                        is_public bool NN = false · updated_at timestamptz NN = now()
                        ℹ️ `is_public = false` → kitab tərcümə siyahısında **yalnız giriş etmiş**
                           istifadəçiyə görünür (süzgəc klientdədir, `TranslationViewModel`).
                           Admin tərcüməni hazırlayarkən özü sınayır, hazır olanda bayrağı açır və
                           kitab hamıya çıxır — **yeni tətbiq buraxılışı lazım deyil**.
                           ⚠️ Bayrağı **geri bağlamaq** da işləyir, amma yalnız 2026-09-08-dən:
                           `TranslationVisibilitySync` bağlanmış kitabın cihazdakı nüsxəsini silir
                           və oxucu seçimindən çıxarır (açılışda + tərcümə ekranında). Ondan əvvəl
                           süzgəc yalnız siyahını qururdu, endirilmiş kitab isə «kataloqdan
                           çıxarılmış yerli kitab» qolundan geri qayıdırdı — yəni açar yalnız hələ
                           endirməmiş istifadəçiyə təsir edirdi.
                        ℹ️ CHECK: `source_column ∈ (text, text_alt, text_review)` — `text_review`
                           ayrıca tərcümə deyil, view-un yoxlanış təkliflərindən hesablanan sütunudur
                           (`az-review` kitabı); idxal ekranı onu siyahıdan çıxarır.

resource_updates        id int NN = 1 · version int = 0 · updated_at timestamptz = now()
resource_updates_admin  id int NN = 1 · version int = 0 · updated_at timestamptz = now()

suggestion_submissions  id bigint NN (identity) · ticket uuid NN = gen_random_uuid() (UNIQUE)
                        body text NN · category text NN = 'other' · app_version text · platform text
                        status text NN = 'pending' · admin_note text · suggestion_id bigint
                        created_at timestamptz NN = now() · updated_at timestamptz NN = now()
                        ℹ️ CHECK: `admin_note` ≤ **1000** (2026-09-17). Rədd ediləndə bu mətn
                           `suggestions.note`-a köçür, ona görə iki sütunun həddi **eyni olmalıdır** —
                           əks halda uzun cavabla «Rədd et» CHECK pozuntusu ilə dayanır (məhz belə
                           olmuşdu: hədsiz `admin_note` 323 simvola çatmışdı, `note` isə 300-lük idi).
                           Klientdəki qarşılığı `SuggestionsManagementScreen.ADMIN_NOTE_MAX`.
                        ⚠️ **Qəsdən `device_id`/`user_id` YOXDUR.** Göndərənin yeganə izi `ticket`-dir
                           və o yalnız cihazda saxlanılır (`SuggestionLocalStore`) — baza kimin nə
                           göndərdiyini bilmir. `id` ardıcıl olduğu üçün status sorğusu `ticket`
                           üzərindən gedir, `id` ilə növbəni açmaq mümkün deyil.

lunar_announcement      id bigint NN (identity) · hijri_year int NN · hijri_month int NN
                        start_date date NN · length_days int NN · sighted_at timestamptz
                        media jsonb NN = '[]' · note text · view_count int NN = 0 · like_count int NN = 0
                        created_at timestamptz NN = now() · updated_at timestamptz NN = now()
                        ℹ️ `view_count` (2026-09-17) — hekayənin təxmini baxış sayı; klient **ilk
                           baxışda** `increment_lunar_announcement_view()` çağırır («görüldü»
                           vəziyyəti cihazdadır). Funksiya hekayələri (`suggestions.view_count`) və
                           günün ayəsi ilə eyni naxış. Sayğac `updated_at`-ı tərpədir, amma qəməri
                           yolda `updated_at` heç yerdə oxunmur.
                        ℹ️ `start_date` — ayın **1-inin miladi günü**. Klient platformanın Ümmül-Qüra
                           təqvimində həmin qəməri ayın 1-ini tapıb aradakı **gün fərqini** çıxarır və
                           onu `hijriDate(millis + gün)` girişinə verir (`LunarCalendar.offsetDaysFor`).
                           Yəni `expect/actual` çevirməyə toxunulmur, hər iki platforma eyni nəticəni verir.
                        ℹ️ `length_days ∈ (29, 30)` — paylaşılan aylıq təqvim şəklinin sətir sayı da budur.
                           Sürüşdürmə ayın **uzunluğunu** dəyişmir, ona görə uzunluq ayrıca üst-yazma
                           kimi tətbiq olunur (`LunarMonth.Override`).
                        ℹ️ `sighted_at` klient tərəfindən **həmişə `+00:00` ilə** yazılır və oxunanda
                           qurşağa çevrilmir: bu, ölçülmüş an deyil, **elan olunmuş** vaxtdır — yerli
                           saata çevirsək eyni elan hər ölkədə başqa saat göstərərdi.
                        ℹ️ `media` = `suggestions.media` ilə **eyni forma** (`[{"url","type"}]`),
                           klientdə də eyni model oxuyur. Linklər `lunar-media` bucket-indəndir.
                        ℹ️ UNIQUE `(hijri_year, hijri_month)`. Klient `upsert` yox, **update → insert**
                           edir ki, `id` sabit qalsın: cihazlar «yeni elan gəldi» qərarını id ilə verir
                           və hər redaktədə yeni id görsəydilər istifadəçilərin −2/+2 seçimi hər dəfə
                           sıfırlanardı.

story_announcement      (2026-10-08, Oracle + Frankfurt ehtiyatı — ehtiyatda yalnız cədvəl, fayllar Oracle-da)
                        id bigint NN (identity) · note text (≤1000) · media jsonb NN = '[]'
                        expires_at timestamptz · view_count int NN = 0 (≥0) · like_count int NN = 0 (≥0)
                        created_at timestamptz NN = now() · updated_at timestamptz NN = now()
                        ℹ️ Müstəqil hekayə («Elanlar» qrupu) — təklifə/qəməri aya bağlı deyil.
                           `media` = `suggestions.media` forması; fayllar `suggestion-images`
                           bucket-ində `story-` prefiksi ilə (ayrı bucket yoxdur), hekayə silinəndə
                           klient onları özü silir. CHECK: media massivdir, və media, ya da qeyd
                           boş deyil (`coalesce` — CHECK null-da keçməsin).
                        ℹ️ `expires_at` null = admin silənə qədər. Vaxtı keçmiş sətri RLS adi
                           istifadəçidən gizlədir, admin görür — klient də `isActive` ilə süzür.
                        ℹ️ RLS: SELECT `expires_at is null or > now() or <admin>`; yazma yalnız
                           admin (şərt `lunar_announcement_write_admin`-dən kopyalanır — e-poçt
                           faylda yoxdur). `increment_story_announcement_view(bigint)` — SECURITY
                           DEFINER, anon+authenticated; vaxtı keçmiş hekayənin sayğacı artmır.
                        ℹ️ Məzmun yedəyi siyahısına salınmayıb — müvəqqəti elandır.

suggestions             id bigint NN (identity) · body text NN · category text NN = 'other'
                        status text NN = 'open' · vote_count int NN = 0 · view_count int NN = 0 · like_count int NN = 0
                        media jsonb NN = '[]' · note text · source_submission_id bigint
                        platform text NN = 'all' · min_app_version text
                        created_at timestamptz NN = now() · updated_at timestamptz NN = now()
                        ℹ️ `media` = `[{"url": "...", "type": "image"|"video"}]`, sıra hekayədəki sıradır.
                           Videoda əlavə olaraq `poster` (qapağın linki, eyni bucket) və `poster_auto`
                           (`false` = admin seçib) ola bilər (2027-01-02). Köhnə videolarda yoxdur, onda
                           kadrı cihaz özü çıxarır. Üç cədvəldə də eynidir. Klient slaydı siləndə
                           qapağı da silir, `prune_lunar_announcements()` da (2027-01-02).
                           Linklər `suggestion-images` bucket-indəndir. CHECK: massiv olmalıdır.
                           Yalnız admin yazır; istifadəçi təklifinə media qoşma yolu qəsdən yoxdur.
                        ℹ️ `note` hekayədə mətnin üstündə görünən **ictimai** admin qeydidir —
                           `suggestion_submissions.admin_note` isə göndərənə cavabdır, ictimai deyil.
                        ℹ️ `view_count` təxminidir: klient hekayəni **ilk dəfə** açanda
                           `mark_suggestion_viewed()` çağırır, baxılma vəziyyəti isə cihazdadır.
                        ℹ️ `vote_count`-u yalnız `vote_suggestion()` RPC-si dəyişir; **səs cədvəli
                           yoxdur** — «bu cihaz səs veribmi» sualının cavabı cihazdadır.
                        ℹ️ `platform` (`all`/`ios`/`android`) + `min_app_version` hekayənin **görünmə
                           şərtidir**: funksiya hansı platformada və hansı buraxılışda gəldi.
                           Süzgəc **klientdədir** (`Suggestion.isVisibleOn`) — sorğuda kimlik yoxdur,
                           ona görə server süzə bilmir. `min_app_version` **versionCode deyil**,
                           buraxılış **adıdır** (`2026.08.31`) və rəqəm qrupları ilə müqayisə olunur
                           (`AppVersionName`); `app_releases.min_version` isə tam ayrı say sahəsidir.
                           ⚠️ `suggestion_submissions.platform` bununla eyni şey deyil: o, təklifi
                           **göndərənin** cihazıdır. `publish_approved_suggestion()` açıq sütun
                           siyahısı ilə yazdığı üçün onu buraya köçürmür — hədəf platformanı admin
                           özü seçir (Ayarlar → Təkliflər → Görünmə).

suggestion_reports      (2026-10-17) id bigint NN (identity) · suggestion_id bigint NN → suggestions.id (cascade)
                        reason text NN = 'other' · status text NN = 'pending' · created_at timestamptz NN = now()
                        ℹ️ İctimai təklifin «Şikayət et» düyməsi (App Review 1.2). **Kimlik yoxdur** —
                           nə cihaz, nə hesab; «bu cihaz şikayət edib» cihazdadır
                           (`SuggestionLocalStore`, `suggestion_reported_ids`). Yazma yalnız
                           `report_suggestion()` ilə: təklif mövcud olmalıdır (`suggestion_not_found`),
                           cədvələ saatlıq tavan 200 (`suggestion_report_rate`), bir təklifdə 50
                           gözləyən şikayətdən sonra yenisi yazılmır (`false` qaytarır, xəta yox).
                           Tanınmayan `p_reason` → `other`.
                        ℹ️ Admin: Ayarlar → Təkliflər (moderasiya) → «Şikayət edilənlər». Sətri silmək
                           şikayətləri kaskadla aparır; «saxla» onları `dismissed` edir (silinmir —
                           yeni şikayət yenə panelə düşür).
                        ℹ️ VIEW `suggestion_report_summary` (`security_invoker = true`): `suggestion_id`,
                           `report_count`, `offensive_count`, `spam_count`, `other_count`,
                           `last_reported_at` — yalnız `pending`, təklif başına. Panel və AdminHub nişanı
                           sətirləri saymır, buradan oxuyur (PostgREST 1000 sətir həddi). `anon`-un
                           heç bir grant-ı yoxdur, `authenticated` → yalnız `SELECT`; RLS admin olmayana
                           0 sətir verir.

dua_category            slug text NN (PK) · name text NN · name_ar text · description text
                        sort_no int NN = 0 · created_by uuid = auth.uid() · created_at timestamptz NN = now()
                        updated_at timestamptz NN = now()
                        ℹ️ `slug` klientdə addan qurulur (`duaCategorySlug`, az hərfləri ASCII-yə düşür);
                           toqquşanda `-2`, `-3` … əlavə olunur.
                        ℹ️ CHECK: slug `^[a-z0-9][a-z0-9_-]{0,79}$`, ad 1–120, ərəbcə ad ≤120, izah ≤1000

dua_subcategory         slug text NN (PK) · category_slug text NN · name text NN · name_ar text
                        sort_no int NN = 0 · created_by uuid = auth.uid()
                        created_at timestamptz NN = now() · updated_at timestamptz NN = now()
                        ℹ️ Slug bütün alt başlıqlar arasında unikaldır (PK), başlıq daxilində yox.

dua                     id bigint NN (identity, GENERATED ALWAYS) · category_slug text NN
                        subcategory_slug text (alt başlıq; null = birbaşa başlığın altında)
                        source_type text NN ∈ (hadith, quran) · hadith_id bigint
                        chapter_no int · verse_no int · verse_end int
                        text_ar text NN · text_az text NN · note text · source text
                        transliteration text · repeat_count int · sort_no int NN = 0
                        part_of_id bigint (FK → dua.id, CASCADE) · part_no int NN = 1
                        created_by uuid = auth.uid()
                        created_at timestamptz NN = now() · updated_at timestamptz NN = now()
                        ℹ️ `repeat_count` → zikrin təkrar sayı («33 dəfə»); null = say göstərilmir.
                           CHECK: null ya da 1..100000.
                        ℹ️ `part_of_id` / `part_no` → **çoxhissəli dua** (1..5 hissə). Baş sətir:
                           `part_of_id = null`, `part_no = 1`; hissələr baş sətrin id-sini daşıyır.
                           Hər hissə öz mənbəyini (başqa hədis/ayə ola bilər), öz oxunuşunu və öz
                           `repeat_count`-unu saxlayır — ekranda isə **bir dua** kimi göstərilir
                           (`DuaFlatEntry.parts`). Baş sətir silinəndə hissələr də gedir (CASCADE).
                           ⚠️ Zəncir qadağandır: `dua_part_head_only()` trigger-i hissəni yalnız
                           baş sətrə bağlamağa icazə verir. Beş həddi CHECK (`part_no` 1..5) +
                           `(part_of_id, part_no)` unikal indeksi ilə **bazada** qapanır.
                           ⚠️ Klientdə `part_no` **nullable**-dır (`explicitNulls = false` onu
                           JSON-dan atır) — köhnə sxemli bazada insert sınmasın deyə.
                        ℹ️ `transliteration` → duanın latın hərfləri ilə oxunuşu. Ayrı sütundur, çünki
                           mənbədə də ayrıdır: hədisin `text_az`-ı rəvayətdir, dua orada `{…}` içində
                           **oxunuş** kimi verilir, **tərcüməsi** isə `note` sahəsindədir. Seçim
                           ekranı buna görə üç mənbə blokunu (ərəbcə · rəvayət · qeyd) göstərir və
                           hansının hara düşdüyünü seçən adam deyir.
                        ℹ️ `text_az` **boş ola bilər** (CHECK yalnız yuxarı həddi yoxlayır): tək bir
                           ilahi adın və ya qısa zikrin tərcüməsi mənbədə olmaya bilər.
                        ℹ️ `text_*` **çıxarışdır**, mənbənin tam mətni deyil: mənbə redaktə olunsa dua
                           öz mətni ilə qalır. Vurğu mətni mənbədə axtarmaqla qurulur
                           (`excerptMatchRange`) — tapılmasa sadəcə vurğusuz göstərilir.
                        ⚠️ `id` **GENERATED ALWAYS** — açıq `id` ilə insert mümkün deyil (klient
                           `id = null` göndərir, supabase-kt `explicitNulls = false` ilə sütunu atır).
                        ℹ️ `created_by` **modeldə yoxdur**: baza `default auth.uid()` ilə doldurur və
                           RLS elə həmin dəyərə baxır — sahibliyi klient yaza bilmir.

asma_name               no int NN (PK, 1..99) · name_ar text NN · transliteration text NN
                        meaning text NN · description text · is_visible bool NN = true
                        sort_no int NN = 0 · updated_at timestamptz NN = now()
                        ⚠️ `sort_no` siyahıdakı **sıradır**, `no` isə adın kanonik nömrəsidir.
                           İkisi ayrıdır, çünki `no` həm PK, həm də `asma_evidence.name_no`-nun
                           hədəfidir: sıra dəyişəndə `no` toxunulmaz qalır, yəni dəlillər qopmur.
                           Siyahıdakı dairəvi nişan elə `no`-nu göstərməyə davam edir. Oxu
                           `order(sort_no) → order(no)` ilə gedir — bərabər `sort_no`-lu adlar
                           (sıra hələ dəyişdirilməyib) ənənəvi nömrə sırasında qalsın deyə.
                        ℹ️ `description` uzun izah üçündür, hələ boşdur (UI onu şərti göstərir).
                        ⚠️ `is_visible = false` → ad **silinmir**, sadəcə oxucudan gizlənir. Silmək
                           olmaz: `asma_evidence.name_no` CASCADE-dir, ad gedəndə ona bağlanmış bütün
                           dəlillər də gedər. Süzgəc **klientdədir** (`AsmaScreen`): admin gizli adı
                           solğun və «Gizli» nişanı ilə görür, adi istifadəçi heç görmür — sətir
                           hamıya `SELECT`-ə açıq olduğu üçün bu, məxfilik deyil, **kurasiya** qapısıdır.

asma_evidence           id bigint NN (identity, GENERATED ALWAYS) · name_no int NN
                        source_type text NN ∈ (hadith, quran) · hadith_id bigint
                        chapter_no int · verse_no int · verse_end int
                        text_ar text NN · text_az text NN · note text · source text
                        sort_no int NN = 0 · created_by uuid = auth.uid()
                        created_at timestamptz NN = now() · updated_at timestamptz NN = now()
                        ℹ️ Forması `dua` ilə **eynidir** (eyni sütunlar, eyni CHECK-lər); fərq yalnız
                           hədəfdədir — başlıq yerinə ad nömrəsi.

asma_auto_hidden        name_no int NN (FK → asma_name.no, CASCADE) · chapter_no int NN
                        verse_no int NN · hidden_by uuid NN = auth.uid()
                        created_at timestamptz NN = now()
                        PK (name_no, chapter_no, verse_no)
                        CHECK chapter_no 1..114 · CHECK verse_no >= 1
                        ℹ️ Sətir = «bu ayəni bu adın **avtomatik** siyahısında göstərmə». Avtomatik
                           siyahı bazada deyil: klient onu lokal `quranapp.db` → `arabic_search`
                           FTS4 indeksindən hesablayır (mətn orada hərəkəsizdir), ona görə oflayn
                           da işləyir. Bu cədvəl yalnız **admin qərarlarını** daşıyır.
                        ⚠️ Niyə ayrı cədvəl, `asma_evidence`-də `is_hidden` deyil: (1) orada
                           `text_ar`/`text_az` NOT NULL-dur, avtomatik uyğunluğun isə seçilmiş
                           çıxarışı yoxdur; (2) `asma_evidence_count` view-u belə sətirləri sayıb
                           dəlil nişanını şişirdərdi; (3) semantika fərqlidir — «bu dəlildir» ≠
                           «bu maşın təxmini səhvdir»; (4) qərar uyğunlaşdırıcı alqoritmi
                           dəyişəndə də sağ qalmalıdır, ona görə təbii açar `asma_evidence.id`
                           deyil, `(name_no, chapter_no, verse_no)`-dur.

verse_reports           id bigint NN · chapter_no int NN · verse_no int NN · verse_key text
                        message text NN · slugs text · app_version text · status text NN = 'pending'
                        admin_note text · user_id uuid · created_at timestamptz NN · updated_at timestamptz NN
```

### Məhdudiyyətlər

- PK: `app_logs(id)`, `app_releases(platform)`, `daily_content_item(id)`, `hadith(id)` (`hadith_data_pkey`), `hadith_volume(slug)`,
  `hadith_book(slug)`, `hadith_chapter(slug)`, `hadith_sub_chapter(slug)`, `hadith_edits(id)`,
  `quran_edits(id)`, `verse_reports(id)`, `resource_updates(id)`, `resource_updates_admin(id)`,
  `quran_translations_data(id, chapter_no, verse_no, slug, text, updated_at)` ← qəribə geniş PK;
  `id`-nin unikallığını **ayrıca** `quran_translations_data_id_key` indeksi təmin edir
- FK: `hadith_book.volume_slug → hadith_volume.slug` (CASCADE), `hadith_chapter.book_slug → hadith_book.slug`
  (CASCADE), `hadith_sub_chapter.chapter_slug → hadith_chapter.slug` (CASCADE),
  `daily_content_item.created_by → auth.users.id`, `quran_edits.user_id → auth.users.id`,
  `verse_reports.user_id → auth.users.id` (SET NULL)
  ⚠️ **`hadith.chapter_slug` / `hadith.sub_chapter_slug` xarici açar DEYİL.** Struktur silinəndə baza
  heç nə etmir: hədislər mövcud olmayan slug-a işləyən yetim sətirlər kimi qalır — UI-də görünmür,
  cədvəldə və axtarışda qalır. Ona görə tətbiq struktur silməzdən əvvəl içindəkiləri sayır və boş
  deyilsə imtina edir (`HadithViewModel.deleteStructure` → `DeleteOutcome.NotEmpty`). Bunu bazada
  CASCADE ilə həll etməmişik: yanlış slug bir dəfə yazılsa CASCADE səssizcə məzmun uçurardı.
- CHECK: `hadith_edits.status ∈ (pending, approved, rejected)` **və NOT NULL**,
  `verse_reports.status ∈ (pending, reviewing, resolved, rejected)`,
  `verse_reports` mesaj uzunluğu 3–2000, `daily_content_item.content_type ∈ (verse, hadith)`,
  `daily_content_item.slot_index` 0..4, `daily_content_item.verse_end` null ya da `>= verse_no`,
  `daily_content_item.view_count >= 0`,
  `app_releases.platform ∈ (android, android_apk, ios)`, `app_releases.latest_version >= 0`,
  `app_releases.min_version >= 0`, `app_releases.release_notes` **jsonb obyekt** olmalıdır
- Dua/Əsma: `dua_category(slug)`, `dua_subcategory(slug)`, `dua(id)`, `asma_name(no)`,
  `asma_evidence(id)` PK.
  ⚠️ `dua.subcategory_slug → dua_subcategory.slug` **`on delete set null`**, CASCADE **yox**: alt
  başlıq silinəndə içindəki dualar itmir, başlığın birbaşa altına qalxır. `dua_subcategory.category_slug`
  isə CASCADE-dir (başlıq gedəndə alt başlıqları da gedir).
- `dua_subcategory` RLS-i `dua_category` ilə eynidir (oxu hamıya, yazma öz sətrinə + admin);
  `anon`-a yalnız `SELECT` verilib.
  FK: `dua.category_slug → dua_category.slug` (**CASCADE**, `on update cascade` də),
  `asma_evidence.name_no → asma_name.no` (CASCADE), hər iki cədvəldə `created_by → auth.users.id`
  (SET NULL). ⚠️ `hadith_id` **FK deyil** — hədis məzmunu Supabase-də olsa da dua onun **surətini**
  daşıyır; CASCADE silinən hədislə birlikdə duanı da aparardı, halbuki dua öz mətni ilə yaşaya bilir.
- Mənbə forması `case`-lə yazılmış CHECK-dir (`dua_source_shape`, `asma_evidence_source_shape`):
  `hadith` → `hadith_id` dolu, ayə sahələri **null**; `quran` → `chapter_no` 1..114, `verse_no ≥ 1`,
  `verse_end` null ya da `≥ verse_no`, `hadith_id` **null**; başqa növ → `false`.
  ⚠️ `case` qəsdəndir: adi `or` zəncirində null müqayisə **null** verir, NULL CHECK isə **keçir** —
  yəni `source_type = 'quran'` sətri heç bir ayə nömrəsi olmadan yazıla bilərdi.
- Dublikat qoruması **mənbə ilə birlikdə** unikaldır:
  `dua(category_slug, coalesce(subcategory_slug,''), md5(text_ar), coalesce(hadith_id,-1), coalesce(chapter_no,-1), coalesce(verse_no,-1))`
  (alt başlıq 2026-10-07-də əlavə olundu: peyğəmbər duası həm öz alt başlığında, həm mövzu alt başlığında durur)
  və `asma_evidence`-də eyni forma (`name_no` ilə).
  ⚠️ Mənbə açarları olmadan yazmaq **səhv idi**: eyni ilahi ad onlarla ayədə keçir, yəni ikinci
  dəlilin `text_ar`-ı birincisi ilə eyni olur — indeks normal halı bloklayırdı. İndi yalnız
  **eyni mənbədən eyni parça** təkrar sayılır.
- Şərti unikal indekslər (bir redaktora bir gözləyən təklif):
  `only_one_pending_per_editor` on `hadith_edits(hadith_id, editor_email) where status='pending'`
  `quran_only_one_pending_per_editor` on `quran_edits(translation_id, editor_email) where is_approved=false`
- Qəməri elan: `hijri_month ∈ 1..12`, `hijri_year ∈ 1300..1700`, `length_days ∈ (29, 30)`,
  `jsonb_typeof(media) = 'array'`, qeyd ≤300; UNIQUE `(hijri_year, hijri_month)` və
  `lunar_announcement_start_date_idx (start_date desc)`.
- Təkliflər: `suggestion_submissions.status ∈ (pending, approved, rejected)`,
  `suggestions.status ∈ (open, planned, done, rejected)`, hər iki cədvəldə `category ∈ (feature, bug, content, other)`
  və gövdə uzunluğu 5–1000, `suggestion_submissions.platform ∈ (android, ios)` və ya null,
  `suggestions.vote_count >= 0`. FK-lar **qarşılıqlıdır** və hər ikisi `on delete set null`:
  `suggestion_submissions.suggestion_id → suggestions.id`, `suggestions.source_submission_id →
  suggestion_submissions.id` — yəni birini silmək o birini uçurmur, sadəcə bağı qırır.
- Təkliflərin indeksləri: `suggestion_submissions(ticket)` **unikal** (status sorğusunun yeganə açarı),
  `suggestion_submissions(status)`, `suggestion_submissions(created_at desc)`,
  `suggestions(vote_count desc, created_at desc)`, `suggestion_reports(suggestion_id) where status =
  'pending'` (partial), `suggestion_reports(created_at desc)`. Şikayət CHECK-ləri: `reason ∈ (offensive,
  spam, other)`, `status ∈ (pending, dismissed)` — hər iki sütun NOT NULL, CHECK null-da keçmir
- Digər indekslər: `quran_translations_data(id)` **unikal**, `hadith_edits(status)`,
  `hadith_edits(created_at desc)`, `verse_reports(created_at desc)`, `verse_reports(status)`
- ⚠️ `daily_content_item_date_slot_key` — `(date, slot_index)` **UNIQUE DEFERRABLE INITIALLY
  DEFERRED**. Təxirə salınmadan növbədə iki elementin yerini dəyişmək mümkün olmazdı (aralıq
  vəziyyətdə hər iki sətir eyni yuvada olur). Əvəzi: **təxirə salınmış məhdudiyyət `on conflict`
  arbitri ola bilmir** — buna görə də yerdəyişmə upsert ilə yox, `reschedule_daily_content()` ilə
  edilir. Köhnə `idx_daily_content_date` (gündə bir sətir) silinib.

---

## `translations` VIEW

`quran_translations_data` üzərində view — redaktora **öz təsdiqlənməmiş** düzəlişini göstərir:

```sql
select id,
       coalesce((select qe.new_text from quran_edits qe
                  where qe.translation_id = qt.id
                    and qe.editor_email = auth.jwt() ->> 'email'
                    and qe.is_approved = false
                  order by qe.created_at desc limit 1), text) as text,
       chapter_no, verse_no, slug,
       coalesce((... eyni məntiqlə qe.note ...), note) as note,
       updated_at,
       text_alt,       -- coalesce YOXDUR: bu kitab moderasiyadan keçmir
       note_alt,
       (select qe.new_text from quran_edits qe          -- 2026-10-14: yoxlanış təklifi
         where qe.translation_id = qt.id and qe.editor_email = 'translation-audit'
           and qe.is_approved = false order by qe.created_at desc limit 1) as text_review,
       (… eyni, qe.reason …) as note_review
  from quran_translations_data qt;
```

Tətbiq tərcüməni bu view üzərindən yazır; `instead of` trigger düzəlişi `quran_edits`-ə salır.
2026-10-07-dən `security_invoker = true` (linter-in `security_definer_view` ERROR-u bağlandı).

⚠️ **`anon`-un `quran_edits` üzərində `SELECT`-i bu view üçündür, silmə.** Invoker view-da alt sorğu
çağıranın hüququ ilə gedir; grant olmasa **hər istifadəçinin tərcümə yükləməsi**
(`SharedTranslationDownloader`, `TranslationDownloadWorker` — anon) `permission denied for table
quran_edits` ilə sınır. RLS-də `anon` üçün siyasət yoxdur, ona görə o, `quran_edits`-dən 0 sətir görür
və `coalesce` əsas mətnə düşür. Tələ: `select count(*)` bu xətanı **göstərmir** (planner istifadə
olunmayan alt sorğunu atır) — yoxlamanı `text` sütunu ilə et.

⚠️ **View-a sütun əlavə edəndə `create or replace` işlət, `drop`+`create` yox.** Moderasiya divarı
məhz bu view-un üzərindəki `instead of` trigger-idir (`check_quran_before_update`); `drop` onu da
aparır və hər redaktor düzəlişi birbaşa əsas cədvələ düşür. Sütunlar yalnız **sonda** əlavə oluna
bilər. (2026-09-05-də `text_alt`/`note_alt` belə əlavə olundu; trigger yoxlandı, yerindədir.)

Klient tərəfi kitabın sütununu PostgREST ləqəbi ilə oxuyur (`text:text_alt`), ona görə DTO
(`SupabaseTranslation`) hər iki kitab üçün eynidir — bax `SharedTranslationDownloader`.

---

## `daily_content` VIEW (uyğunluq)

```sql
select id, content_type, chapter_no, verse_no, hadith_id,
       coalesce(excerpt_ar, text_ar) as text_ar,
       coalesce(excerpt_az, text_az) as text_az,
       source, date, created_at, created_by
  from public.daily_content_item
 where slot_index = 0;
```

**Niyə var:** mağazadakı **yenilənməmiş** Android/iOS buraxılışları `daily_content`-i
`decodeSingleOrNull` ilə oxuyur — gündə bir sətir gözləyir. Növbə gündə beş yuvaya keçəndə cədvəlin
özü bu vədi poza bilməzdi, ona görə cədvəl `daily_content_item` adına keçdi və köhnə ad slot 0-ı
göstərən view kimi qaldı. `coalesce` sayəsində köhnə build hədisin **çıxarışını** da alır.

⚠️ **Yalnız oxunur — 2026-08-31-dən etibarən həqiqətən.** Bu bölmə əvvəl view-u «yalnız oxunan»
sayırdı, çünki köhnə admin buraxılışının `upsert ... on_conflict=date` çağırışı view üzərində işləmir.
**Bu, yazmanın qarşısını almırdı:** view avto-yenilənəndir (`is_updatable = YES`), `anon` roluna
INSERT/UPDATE/DELETE/TRUNCATE verilmişdi, `security_invoker` isə qoyulmamışdı — yəni yazma **sahibin
(postgres) hüququ ilə** icra olunub `daily_content_item`-in admin-only RLS-ini tamamilə keçirdi.
Anon açarı hər APK/IPA-nın içindədir, deməli növbəni istənilən adam dəyişə və ya silə bilərdi.
`daily_content_view_readonly` miqrasiyası yazma hüquqlarını geri aldı və `security_invoker = true`
qoydu; `SELECT` qaldığı üçün köhnə buraxılışlar oxumağa davam edir (24 sətir yoxlanıldı).

📌 **Qayda:** uyğunluq view-u yaradanda **hər ikisini** et — lazımsız hüquqları geri al və
`security_invoker = true` qoy. «Tətbiq bu view-a yazmır» arqumenti hüquq deyil; bunu yalnız
`GRANT`-lar həll edir. Yeganə qəsdən `security_definer` qalan view `translations`-dır (moderasiya
trigger-i məhz onun üzərindədir).

Yeni kod bu view-a **toxunmur**; hər şey `daily_content_item` üzərindəndir
(`DailyContentRepository`).

---

## `asma_evidence_count` VIEW

```sql
create view public.asma_evidence_count
with (security_invoker = true) as
  select name_no, count(*)::int as evidence_count
    from public.asma_evidence
   group by name_no;
```

**Niyə var:** siyahıda hər adın yanında dəlil sayı göstərilir. Sayı sətirləri çəkib saymaqla almaq
olmur — PostgREST bir cavabda **1000 sətir** verir (yoxlanıldı) və limitə dəyən sorğu xəta yox,
**qısa cavab** qaytarır. 99 ad × çox dəlil bu həddi keçəcək, yəni sonrakı adların sayı sıfır kimi
görünərdi. View ən çox 99 sətir verir.

`security_invoker = true` və yalnız `SELECT` grant-ı (`anon`, `authenticated`) — CLAUDE.md-dəki
«view yaradanda hər ikisini et» qaydası. Aqreqat view onsuz da avto-yenilənən deyil, amma qayda
grant-lara söykənir, strukturun təsadüfünə yox.

---

## Trigger-lər (canlı — hamısı yoxlanılıb)

| Cədvəl | Trigger | Funksiya | Rolu |
|---|---|---|---|
| `hadith` | `trg_intercept_hadith` | `intercept_hadith_before_upsert()` | admin → birbaşa yazır; redaktor → `hadith_edits`-ə yönəldilir (`source`, `hadith_no`, slug-lar daxil) |
| `hadith` | `trg_intercept_hadith_delete` | `intercept_hadith_before_delete()` | **silmənin eyni məntiqi:** admin → sətir silinir; redaktor → `hadith_edits`-ə `is_delete = true` düşür, `return null` ilə silmə ləğv olunur |
| `hadith_edits` | `on_hadith_edit_approved` | `apply_hadith_approved_edit()` | `status` → `approved` olanda bütün sahələri `hadith`-ə köçürür; `hadith_id is null`-dursa yeni hədis yaradıb təklifi ona bağlayır |
| `hadith_edits` | `zz_on_hadith_delete_approved` | `apply_hadith_approved_delete()` | `when (status = 'approved' and is_delete)` → `hadith` sətrini silir. Adı `zz_` ilə başlayır ki, AFTER trigger-lərin əlifba sırasında yuxarıdakı köçürmədən **sonra** işləsin |
| `quran_edits` | `on_quran_edit_approved` | `apply_quran_approved_edit()` | `is_approved` → true olanda mətn/qeyd/`chapter_no`-nu (coalesce ilə) əsas cədvələ köçürür |
| `quran_translations_data` | `on_quran_translation_changed_wbw` | `mark_wbw_az_stale()` | `after update of text`, yalnız `slug = 'az'` və mətn həqiqətən dəyişəndə: həmin ayənin `quran_wbw_az` sözləri `stale` olur (təsdiqlənmiş `quran_edits` də, birbaşa admin redaktəsi də buradan keçir). Sözləri yeniləmək + paketi yenidən yaymaq `tools/wbw-az/README.md`-dədir |
| `translations` (view) | `check_quran_before_update` | `intercept_quran_update()` | düzəlişi `quran_edits`-ə salır (`verse_no` daxil), giriş yoxdursa aydın xəta verir |
| `resource_updates_admin` | `trigger_sync_resource_updates` | `sync_resource_updates_func()` | admin versiyasını public sayğaca köçürür |
| `verse_reports` | `verse_reports_set_updated_at` | `set_verse_reports_updated_at()` | `updated_at` |
| `suggestion_submissions` | `on_suggestion_approved` | `publish_approved_suggestion()` | `approved` → sətri `suggestions`-a `open` kimi köçürür və `suggestion_id`-ni geri yazır. **`rejected` → eyni cür yayımlanır, amma `rejected` statusu ilə** (2026-09-15-dən; əvvəl yayımlanan sətir silinirdi) **və `admin_note` → `suggestions.note`** (2026-09-17: səbəbsiz «Rədd edilənlər» bölməsi işini görmürdü — eyni təklif yenə təkrar gəlirdi). `pending`-ə qaytarılanda sətir silinir — növbəyə qayıdan təklif ictimai deyil. Artıq yayımlanmış sətrin statusu id saxlanaraq dəyişdiyi üçün rədd → təsdiq geri dönüşü səsləri itirmir; təsdiqdə `note` təmizlənir, çünki orada o, «funksiya haradadır» izahıdır. ⚠️ Trigger `after update of status, **admin_note**`-dur: səbəb rəddən sonra yazılanda da ictimai sətir yenilənsin |
| `suggestions` / `suggestion_submissions` | `*_set_updated_at` | `set_suggestions_updated_at()` | `updated_at` (INVOKER, iki cədvəl bir funksiyanı bölüşür) |
| `lunar_announcement` | `lunar_announcement_set_updated_at` | `set_lunar_announcement_updated_at()` | `updated_at` |
| `app_releases` | `app_releases_set_updated_at` | `set_app_releases_updated_at()` | `updated_at` — klient sətri açıq `null` ilə göndərir, BEFORE trigger NOT NULL yoxlamasından əvvəl doldurur |
| `dua` | `dua_part_head_only_check` | `dua_part_head_only()` | `before insert or update of part_of_id` — hissə yalnız **baş** sətrə (`part_of_id is null`) bağlana bilər; əks halda `raise exception`. CHECK ilə yazmaq olmur: şərt **başqa sətrə** baxır |
| `dua_category` / `dua` / `asma_name` / `asma_evidence` | `*_set_updated_at` | `set_dua_updated_at()` | `updated_at` (INVOKER, dörd cədvəl bir funksiyanı bölüşür) |
| `quran_translation_books` | `quran_translation_books_set_updated_at` | `set_quran_translation_books_updated_at()` | `updated_at` |

Trigger-lər `status` / `is_approved` sütunlarına bağlanıb (`after update of ...`), ona görə təsdiq
daxilindəki köməkçi yeniləmələr onları yenidən işə salmır — rekursiya riski yoxdur.

### Moderasiya axını

1. Redaktor tətbiqdə hədisi/tərcüməni yadda saxlayır → `hadith` cədvəlinə, tərcümə isə `translations`
   view-una yazılır.
2. Trigger işə düşür — **iki yol fərqlidir:**
   - **Hədis** (`intercept_hadith_before_upsert()`): e-poçta baxır. **admin** → birbaşa `hadith`
     cədvəlinə yazır; **redaktor** → sətir `hadith_edits`-ə `pending` kimi düşür.
   - **Quran** (`intercept_quran_update()`): **admin qolu YOXDUR.** Girişi olan hər kəsin düzəlişi —
     admin-inki də daxil — `quran_edits`-ə `is_approved=false` kimi düşür və funksiya `return old`
     etdiyi üçün `quran_translations_data`-ya **heç vaxt birbaşa yazılmır** (girişsizə aydın xəta).
     Yəni admin hesabı ilə tərcümə redaktəsi produksiya məzmununu dəyişmir — hədis redaktəsi dəyişir
     (2026-08-01, 64-cü dalğada runtime-da təsdiqləndi).
3. Admin paneldə (Ayarlar → Düzəlişləri İdarə Et) `status`-u `approved` / `is_approved`-i true edir.
4. Təsdiq trigger-i mətni əsas cədvələ köçürür (yeni hədis təklifi olarsa sətri yaradır).

---

## Funksiyalar

**Canlı (7 funksiya, hamısı yuxarıdakı trigger-lərə bağlıdır):**

| Funksiya | `SECURITY DEFINER`? |
|---|---|
| `apply_hadith_approved_edit` | ✅ |
| `apply_hadith_approved_delete` | ✅ |
| `intercept_hadith_before_delete` | ✅ |
| `apply_quran_approved_edit` | ✅ |
| `intercept_hadith_before_upsert` | ✅ |
| `intercept_quran_update` | ✅ |
| `sync_resource_updates_func` | ✅ |
| `publish_approved_suggestion` | ✅ |
| `submit_suggestion` | ✅ (RPC) |
| `get_suggestion_tickets` | ✅ (RPC) |
| `vote_suggestion` | ✅ (RPC) |
| `mark_suggestion_viewed` | ✅ (RPC) |
| `report_suggestion` | ✅ (RPC, `anon`+`authenticated`) — ictimai təklifə anonim şikayət, `boolean` qaytarır |
| `prune_lunar_announcements` | ✅ (RPC, `authenticated`) — 12 aydan köhnə elanları **və `lunar-media`-dakı fayllarını** silir; admin yoxlaması funksiyanın **içindədir**. `storage.objects`-dən SQL ilə silmək üçün `storage.allow_delete_query` bayrağını tranzaksiya daxilində açıb-bağlayır (2026-11-11, bax «Miqrasiyalar») |
| `reschedule_daily_content` | ❌ `INVOKER` (RPC, `authenticated`) |
| `increment_daily_content_view` | ✅ (RPC, `anon`+`authenticated`) |
| `increment_lunar_announcement_view` | ✅ (RPC, `anon`+`authenticated`) — `lunar_announcement.view_count` +1 |
| `set_suggestions_updated_at` | ❌ `INVOKER` |
| `set_lunar_announcement_updated_at` | ❌ `INVOKER` (trigger; `EXECUTE` `public`/`anon`/`authenticated`-dən geri alınıb) |
| `set_verse_reports_updated_at` | ❌ `INVOKER` |
| `set_app_releases_updated_at` | ❌ `INVOKER` |
| `import_translation_text` | ❌ `INVOKER` (RPC, `authenticated`) |
| `backup_table_list` | ✅ **yalnız `service_role`** — yedəklənəcək cədvəllər + sıralama sütunları (dinamik) |
| `backup_table_json` | ✅ **yalnız `service_role`** — bir cədvəlin JSON dumpı (`p_table` ağ siyahıdan keçir) |
| `backup_secret_ok` | ✅ **yalnız `service_role`** — `x-backup-secret` başlığını Vault-dakı dəyərlə tutuşdurur |
| `set_quran_translation_books_updated_at` | ❌ `INVOKER` |
| `set_dua_updated_at` | ❌ `INVOKER` (dörd dua/əsma cədvəlinin trigger-i; `EXECUTE` geri alınıb) |

`reschedule_daily_content(items jsonb)` növbənin `(date, slot_index)` yerlərini **bir** `update`
ifadəsi ilə yazır və dəyişən sətir sayını qaytarır. `SECURITY INVOKER`-dir: RLS qüvvədədir, yəni
admin olmayan çağırış xəta yox, **0** alır — klient bu sayı yoxlayır. Bir ifadə olması vacibdir:
`(date, slot_index)` unikallığı təxirə salınıb, aralıq toqquşma yalnız eyni tranzaksiyada bağışlanır.

`increment_daily_content_view(p_id)` və `increment_lunar_announcement_view(p_id)`
`SECURITY DEFINER`-dir, çünki sayğacı artırmaq cədvələ yazmaq deməkdir, yazma isə admin-onlydır.
Funksiya bir çağırışda yalnız **+1** edir və başqa heç nəyə toxunmur; qalan risk `vote_suggestion`
ilə eyni sinifdəndir (spam/xərc, məlumat sızması yox). `get_advisors(type: security)` hər ikisini
«anon `SECURITY DEFINER` çağıra bilir» kimi WARN sayır — bu, **qəbul edilmiş** siyahıdır, aşağıdakı
təhlükəsizlik cədvəlindəki eyni sətir onları əhatə edir.

`SECURITY DEFINER` olanlar RLS-i keçib əsas cədvələ yaza bilsin deyə belədir. İki `updated_at`
trigger-i **qəsdən `INVOKER`-dir** — onlar yalnız yazılmaqda olan sətrin öz sütununu doldurur,
RLS-i keçməyə ehtiyacları yoxdur. Yeni `updated_at` trigger-i yazanda bu nümunəni təkrarla:
lazımsız `SECURITY DEFINER` vermə.

**`rls_auto_enable`** — Supabase-in **event trigger**-i (yeni cədvəldə RLS-i avtomatik açır). Ona toxunmayın.

### Funksiya gigiyenası (yeni funksiya yazanda təkrarla)

- **`search_path` sabitlənir:** `alter function public.f() set search_path = public, pg_temp;`
  (`pg_temp` sonda). `SECURITY DEFINER` funksiyada bunsuz obyekt-kölgələmə riski qalır.
- **Trigger funksiyalarında `EXECUTE` geri alınır:**
  `revoke execute on function public.f() from public, anon, authenticated;`
  Əks halda PostgREST onları `/rest/v1/rpc/f` kimi açır. Trigger-in işləməsinə təsir etmir —
  `EXECUTE` icazəsi yalnız `create trigger` anında yoxlanılır, trigger atəşlənəndə yox.

**Silinib** (köhnə `hadith_data` / `new_text_ar` / `editor_id` / shadow-id sxeminə istinad edirdilər):
`approve_hadith_edit`, `approve_hadith_from_edits`, **`reject_hadith_from_edits`**,
`check_editor_shadow_exists`, `handle_hadith_after_insert_to_edits`, `handle_hadith_upsert_to_edits`,
`handle_hadith_view_upsert`, `handle_quran_translations_upsert`, `intercept_hadith_update`,
`intercept_hadith_upsert`, `process_hadith_real_upsert`, `secure_hadith_real_table_upsert`,
`secure_hadith_upsert_process`, `is_admin`, `log_activity` (×2), `process_hadith_approval`,
`process_quran_approval`, `process_quran_real_upsert`.

> `reject_hadith_from_edits` digərlərindən sonra tapıldı (Supabase linter-i ilə): `SECURITY DEFINER`
> idi, `anon`-a RPC kimi açıq idi və gövdəsində `delete from hadith` var idi. `hadith.status` sütunu
> olmadığı üçün çağırılanda çökürdü, yəni istismar olunmurdu — amma o sütun gələcəkdə əlavə edilsəydi
> anonim silmə yoluna çevrilirdi.

---

## RLS siyasətləri

```
hadith                  SELECT anon,authenticated: true
                        INSERT authenticated: true          ← trigger admini ayırd edir
                        UPDATE authenticated: true          ← eyni trigger
                        DELETE authenticated: true          ← `hadith_delete_via_trigger`, eyni məntiq
                        ⚠️ köhnə admin-only DELETE siyasəti də qalıb (siyasətlər OR-lanır, ona görə
                           təsirsizdir) — adını tapıb silmək olar
hadith_volume/book/     SELECT anon,authenticated: true
chapter/sub_chapter     INSERT/UPDATE authenticated: email = admin
                        DELETE authenticated: email = admin  ← `hadith_*_delete_admin`, növbə yoxdur
hadith_edits            SELECT authenticated: admin OR editor_email = jwt email
                        INSERT authenticated: admin OR editor_email = jwt email
                        UPDATE authenticated: email = admin          ← təsdiq/rədd
                        DELETE authenticated: email = admin
quran_edits             SELECT authenticated: admin OR user_id = auth.uid()
                        SELECT authenticated: editor_email = 'translation-audit'  ← yoxlanış təklifləri
                        INSERT authenticated: admin OR (editor_email = jwt email AND user_id = auth.uid())
                        UPDATE authenticated: email = admin          ← təsdiq
                        DELETE authenticated: admin OR (user_id = auth.uid() AND is_approved = false)
quran_translations_data SELECT anon,authenticated: true
                        INSERT/UPDATE authenticated: email = admin   (DELETE siyasəti yoxdur)
daily_content           SELECT public: true · ALL authenticated: email = admin
app_logs                SELECT/DELETE authenticated: email = admin   (INSERT yoxdur — 2026-10-07)
app_releases            SELECT public: true   (yazma yalnız trigger — 2026-12-15)
app_builds              SELECT anon,authenticated: status = 'published' · SELECT/INSERT/UPDATE authenticated: is_release_admin()
                        DELETE authenticated: is_release_admin() and status = 'draft'
app_update_policy       SELECT anon,authenticated: true · UPDATE authenticated: is_release_admin()
verse_reports           INSERT anon,authenticated: status='pending' and admin_note is null
                        SELECT/UPDATE/DELETE authenticated: email = admin   (2026-10-07-yə qədər SELECT/UPDATE hamıya idi)
resource_updates        SELECT public: true
resource_updates_admin  ALL authenticated: email = admin
lunar_announcement      SELECT anon,authenticated: true
                        ALL authenticated: email = admin        ← yazma yalnız admin
suggestions             SELECT anon,authenticated: true
                        ALL authenticated: email = admin        ← yazma yalnız admin
dua_category,           SELECT anon,authenticated: true
dua_subcategory, dua,   ALL authenticated: email = admin     ← `<cədvəl>_write_admin` (hamısında eyni)
asma_evidence,          ⚠️ 2026-10-07-yə qədər burada «sahibkarlıq» modeli idi (`created_by = auth.uid()
hajj_evidence,             OR admin`): istənilən daxil olmuş hesab öz sətrini moderasiyasız yayımlaya
salah_evidence,            bilirdi. Dini məzmun üçün bu, hədis/tərcümə moderasiyasını yan keçən yol idi —
zakat_evidence,            yazma admin-only edildi. `created_by` sütunu qalır (`default auth.uid()`).
fasting_evidence,
iman_evidence,
hadith_verse_link
asma_auto_hidden        SELECT anon,authenticated: true
                        ALL authenticated: admin (asma_name ilə eyni predikat)
asma_name               SELECT anon,authenticated: true
                        ALL authenticated: email = admin     ← 99 ad sabitdir
suggestion_submissions  SELECT/UPDATE/DELETE authenticated: email = admin
                        ⚠️ INSERT siyasəti **yoxdur** və olmamalıdır: anon-un cədvəl üzərində heç bir
                           icazəsi yoxdur, yazmanın yeganə yolu `submit_suggestion()` RPC-sidir
suggestion_reports      ALL authenticated: email = admin   (`suggestion_reports_admin`)
                        ⚠️ INSERT yolu yalnız `report_suggestion()` RPC-sidir — `anon`-un cədvəldə
                           grant-ı yoxdur, `authenticated`-in INSERT grant-ı da yoxdur
```

## İcazələr (`grant`)

- `anon`: məzmun cədvəllərində (`hadith`, `hadith_*`, `quran_translations_data`, `daily_content_item`,
  `daily_content` view-u,
  `resource_updates`, `app_releases`) yalnız `SELECT`; `verse_reports` üzərində yalnız `INSERT`.
  `app_logs`-a heç bir icazəsi yoxdur (2026-10-07).
- `anon`-un `hadith_edits` / `resource_updates_admin`-ə heç bir icazəsi yoxdur. `quran_edits`-də
  yalnız `SELECT` var və bu, **`translations` view-u üçündür** (RLS-də anon siyasəti yoxdur → 0 sətir);
  bax «`translations` VIEW».
- `TRUNCATE`/`REFERENCES`/`TRIGGER` `anon`/`authenticated`-də heç bir `public` cədvəlində yoxdur
  (2026-10-07). ⚠️ Yeni cədvəl yaradılanda Supabase-in defolt grant-ları bunları **yenidən verir** —
  təkrarla: `revoke truncate, references, trigger on public.<cədvəl> from anon, authenticated;`
- Storage `suggestion-images` bucket: `public = true` (oxu hamıya), `storage.objects` üzərində
  INSERT/UPDATE/DELETE **yalnız admin**. Limit **25 MB** (2026-10-08, Oracle; əvvəl 15 MB, 2026-09-18-ə
  qədər 50 MB); `image/png|jpeg|webp` + `video/mp4|quicktime`.
  ⚠️ Bucket limiti klientin sərt həddindən (`MediaPickLimits.MAX_UPLOAD_BYTES`, 22 MB) **böyük**
  qalmalıdır: 15 MB olanda sıxışdırılmış hekayə videosu Storage-dan `413 EntityTooLarge` alırdı
  (2026-10-08, telefonda). Frankfurt ehtiyatında storage yoxdur — limit yalnız Oracle-dadır.
  ⚠️ **Hekayə videosu egress-in ən böyük mənbəyidir:** public fayl olduğu üçün hər baxışda **tam**
  endirilir və CDN-dən gəldiyi üçün «Cached Egress» kvotasına yazılır. 30-31 avqustda yüklənmiş üç
  **xam** ekran yazısı (27.9 / 21.2 / 19.6 MB) gündə **1.65 GB** yaradıb və pulsuz plandakı 5 GB
  bir neçə günə dolub (2026-09-18-də 160%). Ona görə klient videonu yükləməzdən əvvəl sıxışdırır
  və bucket limiti də 15 MB-a endirilib. 2026-10-08-dən: video əvvəl redaktordan keçir (kəsmə ≤ 3
  dəqiqə, kadr, səs — `VideoEditorDialog`), sonra HEVC/720p/30 fps-ə kodlanır (Android media3
  `Transformer`, iOS `IosVideoTranscoder`); hədəf ~18 MB, sərt klient həddi 22 MB (əvvəl 8/12 MB,
  405×720-də mətn oxunmurdu). Storage artıq Oracle-dadır (ayda 10 TB pulsuz trafik), sıxışdırma
  baxanın mobil trafikinə görə qalır; pleyerlər videonu diskdə keşləyir. Supabase-də olarkən
  trafiki yalnız hesabat və `edge_logs` göstərirdi — kompilyator, test və tətbiq susur:
  `select log_attributes['request.path'], count(), sum(toUInt64OrZero(log_attributes['response.headers.content_length'])) from logs where source = 'edge_logs' group by 1 order by 3 desc`
  ⚠️ Ad artıq dəqiq deyil (video da saxlayır), amma **dəyişdirilmir**: içindəki faylların public
  linkləri sətirlərdə yazılıdır, bucket adı dəyişsə o linklər qırılar. Tətbiq faylı Storage REST API-si ilə göndərir
  (`SuggestionMediaStorage`) — `storage-kt` plugin-i qəsdən quraşdırılmayıb, bax həmin fayl.
- Storage `lunar-media` bucket: `suggestion-images` ilə **eyni qayda** (public oxu, admin yazma,
  25 MB, şəkil + mp4/quicktime, eyni sıxışdırma yolu), amma **ayrı** bucket-dir: `prune_lunar_announcements()` 12 aydan
  köhnə elanların fayllarını silir və bir bucket-i bölüşsəydilər funksiya hekayələrinin şəkillərini
  də aparardı. Klient tərəfi `LunarMediaStorage` (`MediaStorage` sinfinin ikinci nüsxəsi).
- Qəməri elan: `anon` → `SELECT` (yazma grant-ları 2026-10-07-də geri alındı); `authenticated` →
  `SELECT/INSERT/UPDATE/DELETE`, RLS isə yazmanı adminə bağlayır.
- Təkliflər: `anon`/`authenticated` → `suggestions` üzərində yalnız `SELECT`;
  `suggestion_submissions` və `suggestion_reports` üzərində **heç nə** (`authenticated` →
  `suggestion_reports`-da SELECT/UPDATE/DELETE, qapı RLS-dədir). Dörd RPC-yə (`submit_suggestion`,
  `get_suggestion_tickets`, `vote_suggestion`, `report_suggestion`) `EXECUTE` verilib.
- `reschedule_daily_content`: `public`/`anon`-dan `EXECUTE` geri alınıb, yalnız `authenticated`-ə
  verilib (qapı funksiyanın içində yox, cədvəlin RLS-indədir).
- `increment_daily_content_view` və `increment_lunar_announcement_view`: `public`-dən geri alınıb,
  `anon` və `authenticated`-ə verilib — hekayəyə giriş etmədən baxılır.
- `translations` view: `anon` → `SELECT`, `authenticated` → `SELECT, UPDATE` (başqa heç nə).
- `quran_translation_books`: `anon` → yalnız `SELECT`; `authenticated` tam icazəlidir, qapı RLS-dədir
  (yazma admin-only). ⚠️ Yeni public cədvəl yaradılanda Supabase `anon`-a da INSERT/UPDATE/DELETE
  verir — `quran_translation_books_grant_hardening` onları geri aldı. Yeni cədvəldə bunu təkrarla.
- `import_translation_text`: `public`/`anon`-dan `EXECUTE` geri alınıb, yalnız `authenticated`-ə
  verilib. Funksiya `SECURITY INVOKER`-dir, ona görə admin yoxlaması funksiyanın içində **yoxdur** —
  qapı `quran_translations_data`-nın admin-only UPDATE siyasətidir; admin olmayan çağırış xəta yox,
  **0** alır və klient həmin sayı yoxlayır (`TranslationImportRepository`).
- Dua/Əsma: `anon` → yalnız `SELECT` (defolt gələn INSERT/UPDATE/DELETE/TRUNCATE geri alındı —
  `quran_translation_books_grant_hardening` qaydasının davamı); `authenticated` → dördündə də
  SELECT/INSERT/UPDATE/DELETE, qapı RLS-dədir (2026-10-07-dən yazma yalnız admin). 2026-09-15-də canlı açarla yoxlanıldı: anon oxuyur,
  hər üç yazma cəhdi `42501` (HTTP 401) alır.
- `authenticated` və `service_role` qalan cədvəllərdə tam icazəlidir — məhdudlaşdırma RLS-dədir.

---

## Edge Functions

### `qibla-tiles` — qiblə xəritəsinin tayl proxy-si *(2026-09-16)*

Mənbə: `supabase/functions/qibla-tiles/` (repoda saxlanılır — bazadan fərqli olaraq funksiya
kodu versiya nəzarətindədir).

Yol: `GET /functions/v1/qibla-tiles/{layer}/{z}/{x}/{y}` — `layer` ∈ `street` | `sat` | `sat_hd`.

**Niyə tətbiq birbaşa xəritə provayderinə getmir:**

1. **Məxfilik** — istifadəçinin IP-si provayderə çatmır, sorğu Supabase-dən gedir.
2. **Açar** — HD peyk qatının API açarı serverdədir, GPLv3 repoda görünmür.
3. **Keçid** — provayder tətbiq yeniləməsi olmadan dəyişdirilə bilir.

**Env dəyişənləri:**

| Dəyişən | İzah |
|---|---|
| `QIBLA_SAT_HD_KEY` | HD qatının açarı. Yoxdursa funksiya `503` verir |
| `QIBLA_HD_ENABLED` | `"false"` → HD qatı söndürülür (xərc açarı) |
| `QIBLA_STREET_URL` / `QIBLA_SAT_URL` / `QIBLA_SAT_HD_URL` | Yuxarı axın şablonları |

⚠️ **`503`/uğursuz cavab tətbiqdə davranış dəyişdirir:** `QiblaTileStore.highResAvailable` düşür,
UI HD qatını **təklif etməyi dayandırır** və açıq peyk qatına qayıdır. Yəni kvota bitəndə xəritə
ağarmır. Bu, `AppStoreReviewProvider.isAvailable` naxışının serverdən idarə olunan variantıdır.

⚠️ **Zoom hədləri iki yerdə yazılıb** — funksiyadakı `LAYERS[...].maxZoom` və tətbiqdəki
`QiblaMapLayer.maxZoom`. **Eyni olmalıdırlar**: fərqlənsə tətbiq mövcud olmayan tayl istəyir,
funksiya `400` qaytarır və xəritə səssizcə boş qalır. Nə kompilyator, nə test bunu tutur.

**Loglama:** funksiya heç nə loglamır. Sürət limiti IP-nin qısaldılmış SHA-256 hash-ini bir
dəqiqəlik yaddaşda saxlayır, sonra atır — `PRIVACY.md` bunu açıq yazır.

### `db-backup` — yedəyin oxu qapısı *(2026-09-18)*

Mənbə: `supabase/functions/db-backup/` (öz README-si ilə).

⚠️ **Yedək Supabase-də saxlanmır** — nə bucket, nə cron, nə jurnal. Səbəb: pulsuz plandakı yer və
egress məhduddur (eyni gün hekayə videoları «Cached Egress»-i 160%-ə çıxarmışdı), ona görə server
yalnız **oxu qapısıdır**, nüsxə isə cihazlarda durur. (2026-10-07 auditində köhnə `db-backups`
bucket-inin 25 faylla qaldığı aşkarlandı — yuxarıdakı «Son dəyişiklik» qeydinə bax.)

| Rejim | Nə qaytarır |
|---|---|
| `{"mode":"tables"}` | `backup_table_list()`-dən cədvəl siyahısı + hər birinin dəqiq sətir sayı |
| `{"mode":"table","table":"hadith","offset":0,"limit":5000}` | həmin səhifənin JSON massivi (RPC-nin mətni **parse edilmədən** ötürülür — CPU limiti 2 s/sorğu) |

Kimlik: `verify_jwt = false`, `x-backup-secret` başlığı Vault-dakı `backup_trigger_secret` ilə
tutuşdurulur (`backup_secret_ok`). Baza açarı `SUPABASE_SECRET_KEYS.default ??
SUPABASE_SERVICE_ROLE_KEY` kimi oxunur (köhnə JWT açarları 2026-nın sonunda dayanır).

**Yedəyi kim alır — iki düymə, cədvəl yoxdur:**

| Yer | Nə edir | Hara yazır |
|---|---|---|
| **Mac** — iCloud qovluğundakı `Yedək al.command` (ikiqat klik; `tools/mac/install-backup-button.sh` qurur) | **bütün** cədvəllər (siyahı dinamikdir), hər cədvəl ayrı fayl + `manifest.json` | `~/Library/Mobile Documents/com~apple~CloudDocs/AnaMuslim-Yedekler/<tarix>/` |
| **Telefon** — ana ekrandakı xatırlatma və Ayarlar → Admin → «Məzmun yedəyi» | **məzmun** cədvəlləri (dua, əsma, hədis, tərcümə), **tək fayl** | sistem «hara saxlayım?» seçicisi (iCloud, Drive, Files) |

⚠️ Telefon yolu Edge Function-a **girmir**: `x-backup-secret` tətbiqə qoyula bilməz (GPLv3 repo),
ona görə sorğular adminin öz Supabase sessiyası ilə gedir (`ContentBackupRepository`). Cədvəl
siyahısı orada **sabitdir** — yeni məzmun cədvəli əlavə edəndə həmin siyahıya da yaz.

⚠️ Ana ekrandakı xatırlatma son yedəkdən **3 gün** keçəndə çıxır və yalnız admin girişi olanda
görünür (`ContentBackupBanner`). Tarix cihazda saxlanılır (`content_backup_at`,
`DEVICE_LOCAL_KEYS`-dədir) — yəni hər cihaz öz yedəyini xatırladır.

Saxlama: Mac skripti son **30** tarix qovluğunu saxlayır, köhnəsini silir.

---

## Ehtiyat server (Supabase Frankfurt) *(2026-10-07)*

Əsas — öz serverimiz (Oracle, `anamuslim.cafarovceyxun.com`). Ehtiyat — Supabase layihəsi `vyacxuwhtqqbythsovzt`
(eu-central-1), ünvanı `backup.cafarovceyxun.com` (Cloudflare Worker, `tools/cloudflare/backup-proxy/worker.js`;
yalnız `/rest/v1`, `/auth/v1`, `/functions/v1` ötürülür, `/storage` 404). Ehtiyatda **cədvəllər və Edge
Function-lar** var, storage faylları köçürülmür (çox yer tutur).

- **Gecəlik köçürmə:** Oracle-da `anamuslim-backup-sync.timer` (03:15 UTC, gecəlik yedəkdən sonra) → son yedəyin
  `public` datası + `auth.users/identities` ehtiyata **bir tranzaksiyada** yazılır. Sxemə toxunmur: Oracle-da sxem
  dəyişəndə eyni dəyişikliyi **ehtiyata da** tətbiq et, yoxsa köçürmə dayanır (`uptime.yml` 26 saatdan sonra tutur).
  Edge Function kodu dəyişəndə ehtiyata da deploy et.
- **Yalnız ehtiyatda olan iki cədvəl** (köçürmə onlara toxunmur):
  - `backend_switch` — tək sətir, `mode` = `primary` | `backup`. Anon oxuyur, yalnız admin e-poçtu `mode`-u
    yeniləyir; `backend_switch_touch` trigger-i `updated_at`/`updated_by`-ı yazır. İdarəetmə paneli → Server.
  - `backup_sync_status` — tək sətir, `synced_at` (köçürmə yazır, anon oxuyur; `uptime.yml` təzəliyi yoxlayır).
- **Tətbiq:** `SupabaseFailover` — `/rest/v1` GET/HEAD və qiblə taylları əsas cavab verməyəndə (xəta, vaxt aşımı,
  502/503/504) ehtiyatdan təkrarlanır, cihaz 5 dəq ehtiyatda qalır; `mode = backup` olanda hamı ehtiyatdan oxuyur.
  Yazma və auth həmişə əsasdadır (ehtiyata yazılan sətir gecəlik köçürmədə silinərdi).

## Yoxlama

Sxemə toxunan dəyişiklikdən sonra ən azı bunlara baxın (sorğuları Supabase SQL Editor-də işlədin):

```sql
-- Trigger-lər: yuxarıdakı 7 sətir olmalıdır, artığı yox
select c.relname, t.tgname from pg_trigger t join pg_class c on c.oid = t.tgrelid
 where not t.tgisinternal and c.relnamespace = 'public'::regnamespace order by 1, 2;

-- Siyasətlər: RLS açıq olub siyasəti olmayan cədvəl QALMAMALIDIR
select c.relname from pg_class c
 where c.relnamespace = 'public'::regnamespace and c.relkind = 'r' and c.relrowsecurity
   and not exists (select 1 from pg_policy p where p.polrelid = c.oid);
select tablename, policyname, cmd, roles, qual, with_check from pg_policies
 where schemaname = 'public' order by tablename, policyname;

-- anon icazələri: yalnız SELECT/INSERT çıxmalıdır
select table_name, privilege_type from information_schema.role_table_grants
 where table_schema = 'public' and grantee = 'anon' and privilege_type not in ('SELECT','INSERT');

-- Köhnə sxem qalığı: nəticə boş olmalıdır
select proname from pg_proc where pronamespace = 'public'::regnamespace
   and replace(prosrc, 'hadith_data_id_seq', '') like '%hadith_data%';

-- Qeyd hədləri: `admin_note` və `note` EYNİ rəqəmdə olmalıdır (rədd cavabı birindən o birinə köçür)
select conname, pg_get_constraintdef(oid) from pg_constraint
 where conname in ('suggestions_note_len', 'suggestion_submissions_admin_note_len');

-- Rədd edilmiş sətirdə səbəb boş qalmamalıdır (admin cavab yazıbsa)
select s.id, s.note is null as note_missing from public.suggestions s
  join public.suggestion_submissions q on q.suggestion_id = s.id
 where s.status = 'rejected' and q.admin_note is not null;

-- Yedək: cədvəl siyahısı + sətir sayları (yedək faylları ilə tutuşdurmaq üçün)
select t.table_name,
       (xpath('/row/cnt/text()',
              query_to_xml(format('select count(*) as cnt from public.%I', t.table_name),
                           false, true, '')))[1]::text::bigint as db_rows
  from public.backup_table_list() t order by 1;
```

Moderasiya axınını canlı sınamaq lazım gəlsə: `hadith_edits`-ə süni `pending` sətir salıb `status`-u
`approved` edin və `hadith`-də sətrin yeniləndiyini yoxlayın — bunu `begin; … rollback;` içində edin
ki, bazada iz qalmasın.

## Supabase linter — bilərəkdən qalan xəbərdarlıqlar

Database Linter bunları `WARN` kimi göstərir; hamısı qərardır, nasazlıq deyil:

| Xəbərdarlıq | Niyə belədir |
|---|---|
| `hadith · insert/update (true)` | Bu cədvəldə qapı RLS deyil, **`trg_intercept_hadith`** trigger-idir: admin olmayanın yazısını `hadith_edits`-ə yönləndirib `return null` ilə ləğv edir. Linter trigger-i görmür. ⚠️ Trigger silinsə divar da yox olur — ona toxunanda bunu nəzərə al. |
| `hadith · delete (true)` | Eyni quruluş, silmə üçün: **`trg_intercept_hadith_delete`**. Admin sətri silir, redaktorun silməsi `hadith_edits`-ə `is_delete = true` kimi düşür və `return null` ilə ləğv olunur. Eyni xəbərdarlıq: trigger gedərsə divar da gedir. |
| `submit_suggestion`, `get_suggestion_tickets`, `vote_suggestion`, `report_suggestion` · anon `SECURITY DEFINER` RPC | Təkliflər axını **qəsdən girişsizdir** — tətbiqdə self-service qeydiyyat yoxdur, ona görə təklif göndərən hər kəs `anon`-dur. Cədvəllərin özü bağlıdır, bu dörd funksiya yeganə qapıdır və hər biri dar işlə məhdudlaşır: göndəriş (saatlıq tavan 100 sətir), qəbz üzrə status oxuma, `±1` səs, şikayət (saatlıq tavan 200, təklif başına 50 gözləyən). Qalan risk **spam/xərc**dir, məlumat sızması yox. ⚠️ `vote_suggestion` kimlik saxlamadığı üçün bir adam limitsiz səs verə bilər, `increment_*_view`/`mark_suggestion_viewed` sayğacları da şişirdilə bilər — təsiri yalnız rəqəmlərdir; həqiqi bağlamaq cihaz kimliyi tələb edir (2026-10-07 auditində qəsdən saxlanıldı). |

⚠️ **Bu sətirlərin hamısı bir fərziyyəyə söykənir:** `authenticated` = etibarlı redaktor, çünki
self-service qeydiyyat yoxdur (hesabları yalnız layihə sahibi yaradır). Supabase panelində
Authentication → Sign In / Providers → «Allow new users to sign up» **bağlı qalmalıdır** — açılsa
yuxarıdakı `true`-ların hamısı «internetdəki hər kəs» mənasına gəlir.

2026-10-07-də canlı yoxlandı (`GET /auth/v1/settings`): `disable_signup: true`,
`mailer_autoconfirm: false`, anonim giriş bağlı, yalnız e-poçt provayderi; 7 hesab, MFA faktoru 0.

Auth tərəfdə **Leaked Password Protection** linter-də `WARN` kimi qalır: Supabase sənədinə görə bu
funksiya **yalnız Pro planda** var, layihə isə pulsuz plandadır. Əvəzi: admin hesabında başqa yerdə
işlədilməyən güclü parol. MFA (TOTP) pulsuzdur, amma təsirli olması üçün admin siyasətləri
`auth.jwt() ->> 'aal' = 'aal2'` yoxlamalı və tətbiq MFA addımını göstərməlidir — hələ edilməyib.

## Bilərəkdən saxlanılan qəribəliklər

- `hadith` cədvəlinin PK-sı və sequence-i hələ də `hadith_data_*` adlanır (cədvəl adı dəyişəndə
  qalıb). Funksional problem deyil, adlandırma borcu.
- `quran_translations_data`-nın geniş PK-sı (`id, chapter_no, verse_no, slug, text, updated_at`)
  saxlanılıb; `id`-nin unikallığı ayrıca indekslə təmin olunur.
- Admin e-poçtu siyasətlərdə hardcoded-dur (rol cədvəli yoxdur). İkinci admin lazım olsa siyasətlər
  yenidən yazılmalıdır.
- Admin öz Quran düzəlişini də `quran_edits`-dən keçirir (hədisdə isə birbaşa yazır). Bu qəsdəndir:
  tərcümə dəyişikliyi həmişə paneldə iz qoyur.

## Tətbiq tərəfi

### Qəməri təqvim elanı (2026-09-15)

| | |
|---|---|
| Admin girişi | İdarəetmə paneli → «Qəməri ay elanı» (`LunarAnnouncementManagementScreen`) |
| İstifadəçi girişi | Ana ekran hekayə zolağı → «Qəməri təqvim» (günün ayəsinin yanında, son 12 ay) |
| Şəbəkə | `LunarAnnouncementRepository`, media `LunarMediaStorage` |
| Tarix riyaziyyatı | `LunarCalendar` (gün fərqi) + `LunarMonth.Override` (29/30) |
| Cihaz vəziyyəti | `prayer.lunar_announced_offset`, `prayer.lunar_announcement_id`, `prayer.lunar_announcements`, `prayer.lunar_story_seen` — hamısı `DEVICE_LOCAL_KEYS`-dədir |

⚠️ **İki ayrı sürüşdürmə var və onlar toplanır:** serverin elanı (`announcedLunarOffsetDays`) və
istifadəçinin öz −2/+2 seçimi (`lunarOffsetDays`). Qəməri tarix göstərən hər yer **cəmi** oxumalıdır
(`PrayerSettings.effectiveLunarOffsetDays`); yalnız birini götürmək tətbiqin bir yerində bir tarix,
başqa yerində başqa tarix deməkdir və nə kompilyator, nə test bunu tutur.

⚠️ **Yeni elan istifadəçinin düzəlişini sıfırlayır** — qəsdən, «yeni ay göründüyü tarixdən etibarən
hamıda eyni tarix». Sıfırlama elanın **id-si dəyişəndə** olur, ona görə `upsert` yox, `update → insert`
işlədilir (bax sütun qeydləri).

### Dualar / Əsmaül Hüsnə (2026-09-15)

| | |
|---|---|
| Giriş | Namaz vaxtları ekranı → «Dua və zikr» kartları (`DuaEntryCards`) |
| Ekranlar | `compose/screens/dua/` — `DuaScreen`, `AsmaScreen`, `DuaSourceSheet`, `ExcerptPicker` |
| Şəbəkə | `DuaRepository`, `AsmaRepository` (+ `DuaPreferences` oflayn keşi) |
| ViewModel | `DuaViewModel`, `AsmaViewModel` |

Bilməli olduğun üç şey:

1. **Çıxarış seçimi `readOnly` mətn sahəsindən keçir.** `SelectionContainer` seçimi çağırana vermir,
   ona görə `ExcerptField` `FormTextField(value: TextFieldValue, readOnly = true)` işlədir və seçimi
   `TextFieldValue.selection`-dan oxuyur. Klaviatura açılmır, mətn dəyişmir. `TextRange` **tərs** də
   ola bilər (sağdan sola sürükləmə), ona görə `min`/`max` ilə kəsilir.

2. **Vurğu axtarışdakı ilə eyni deyil.** `withSearchHighlight` sorğunu söz-söz bölür; dua çıxarışı
   bütöv cümlədir və eyni məntiqlə hədisin yarısı sarıya düşərdi. `withExcerptHighlight` /
   `excerptMatchRange` **bitişik** bir aralıq tapır (yastılanmış mətn üzərində, yəni hərəkə fərqi
   pozmur) və tapmasa **heç nə** boyamır — mənbə redaktə olunandan sonra səpələnmiş sarı yanlış
   təəssürat yaradardı.

3. **Dəlillər Quran ardıcıllığı ilə düzülür** (`inQuranOrder`, `AsmaRepository.kt`): əvvəl ayələr
   (surə, sonra ayə nömrəsi), sonra hədislər. Sıralama **klientdədir**, çünki qarışıq mənbəli
   siyahını SQL-də düzmək üçün üç sütun üzrə null-aware `order by` lazım olardı və keşdən gələn
   siyahı onsuz da eyni sıraya salınmalıdır. `sort_no`/`id` yalnız bərabərlikdə həll edicidir —
   əl ilə sıralama hələ yoxdur.

4. **Dəlillər ada görə yüklənir, hamısı birdən yox.** `AsmaViewModel.ensureEvidence(nameNo)` —
   vərəqləyicinin hər səhifəsi açılanda çağırılır, artıq yüklənibsə heç nə etmir. Siyahıdakı say
   `asma_evidence_count` view-undan gəlir. Səbəb yuxarıdakı 1000 sətir həddidir; ikinci səbəb isə
   trafikdir — istifadəçi bir anda bir ada baxır. Dəlil siyahısı `LazyColumn`-dur (üfüqi pager-in
   içində şaquli lazy siyahı sərbəstdir), keş isə son **20** adı saxlayır.

5. **Yazma iki ayrı ViewModel instansiyasından gedir.** Duanı oxucudakı seçim ekranı yazır, siyahını
   isə dua ekranının öz instansiyası göstərir — iOS-da hər ikisi proses boyu yaşayır. Ona görə
   `DuaViewModel`/`AsmaViewModel`-in yanında **instansiyadan kənar** `revision` sayğacı var və ekranlar
   onu `LaunchedEffect` açarı kimi işlədir (`HadithViewModel.hadithContentRevision` ilə eyni tələ).

6. **Hissələr əlavə edilərkən yaranır (2026-10-01).** Seçim ekranı (`ExcerptPicker.kt` +
   `ExcerptPickerParts.kt`) bir duaya 1..5 hissə yazır (33 + 33 + 33 + 1), hər birinin öz
   `repeat_count`-u ilə; dua ekranındakı «növbətini birləşdir» yalnız **başqa mənbədən** hissə üçün
   qalır. Yazma `DuaRepository.addDuaWithParts` ilə **iki addımlıdır** (PostgREST-də tranzaksiya
   yoxdur): baş sətir, sonra hissələr bir toplu insert-lə; hissə yazısı alınmasa baş sətir silinir
   (CASCADE). Sayğaclar yalnız baş sətirləri sayır (`Dua.isPartHead`) — təsbih bazada dörd sətir,
   siyahıda bir duadır. Bir hədisdəki bir neçə zikr (`{…}` blokları, qeyddəki «…belədir: "…"»
   tərcümələri) `utils/dua/DhikrSegments.kt`-də cütlənir və çip kimi təklif olunur; «Saxla və davam
   et» ekranı bağlamadan növbəti zikrə keçir, hədəf isə **həll olunmuş slug** ilə qalır
   (`DuaSaveResult`) ki, yeni başlıq ikinci dəfə (`x-2`) yaradılmasın. Sxem dəyişmədi.
   Oxucuda çoxhissəli dua **ardıcıllıq xətti + sayğacdır** (`DhikrTimeline.kt`): mətnlər tam,
   mənbə bir dəfə, hissəyə aid əməliyyatlar ⋮ menyusunda. Say bazaya yazılmır — vərəqləyici
   ekranı ilə yaşayır və ekrandan çıxanda sıfırlanır.

Mənbəyi açan «Hədisi aç» / «Oxucuda aç» düymələri `LocalDuaActions` seam-indəndir və seam **`null`
defolt** daşıyır: qoşulmamış hostda düymə görünmür (basılıb heç nə etmir yerinə). Android tərəfi
`ActivityPrayerTimes`, paylaşılan host `rememberNavDuaActions`.


Təkliflər: istifadəçi ekranı `SuggestionsScreen.kt`, göndərmə vərəqi `SuggestionSubmitSheet.kt`,
panel `SuggestionsManagementScreen.kt`, şəbəkə `SuggestionRepository.kt`. **Kimlik saxlanmadığı
üçün** iki şey yalnız cihazdadır (`SuggestionLocalStore`): göndəriş qəbzləri və hansı təkliflərə səs
verildiyi. Nəticələr: (1) tətbiq silinəndə «mənim təkliflərim» və səs vəziyyəti itir — sətirlər
bazada qalır; (2) eyni təklifə başqa cihazdan yenidən səs vermək mümkündür, yəni sayğac dəqiq
«unikal insan» sayı deyil. Bu, qeydiyyatsız və izsiz axının qəbul edilmiş qiymətidir — dəyişmək
istəsən əvvəlcə hansı kimliyin toplanacağına qərar vermək lazımdır.

İdarəetmə paneli: [`EditsManagementScreen.kt`](../../shared/src/commonMain/kotlin/com/cafarovceyxun/anamuslim/compose/screens/settings/EditsManagementScreen.kt),
[`EditsViewModel.kt`](../../shared/src/commonMain/kotlin/com/cafarovceyxun/anamuslim/viewModels/EditsViewModel.kt).
Modellər (`QuranEdit`, `HadithEdit`) sxemlə sütun-sütun uyğundur.

Panelin bilməli olduğu davranış: **RLS bir əməliyyatı bloklayanda PostgREST xəta yox, boş nəticə
qaytarır.** Ona görə təsdiq/rədd/silmə sorğuları `select()` ilə gedir və təsirlənən sətir sayı
sıfırdırsa istifadəçiyə bildiriş göstərilir (`strMsgEditActionBlocked`) — əks halda əməliyyat
"uğurlu" görünür, amma heç nə dəyişmir.

### Həcc və Ümrə bələdçisi (2026-10-03)

| | |
|---|---|
| Giriş | Ana ekran → Dua/Əsma kartlarının altındakı «Həcc və Ümrə» kartı (`HomeSectionDua`) |
| Ekranlar | `compose/screens/hajj/` — `HajjGuideScreen`, `HajjStepPager`, `HajjIhramPage`, `HajjCounterPage` |
| Şəbəkə | `HajjRepository` (+ `DuaPreferences.hajj_evidence_cache` — `DEVICE_LOCAL_KEYS`-dədir) |
| ViewModel | `HajjViewModel` (instansiyadan kənar `revision` sayğacı) |
| Əlavə yolu | hədis/ayə oxucusunun menyusu → «Həcc bələdçisinə əlavə et» → `HajjExcerptPicker` |

- **Addımlar kodda, dəlillər bazada.** `HajjGuideContent` addımları, günləri və növləri saxlayır; hər addım
  bir və ya bir neçə `HajjTopic`-ə bağlıdır və dəlillər `hajj_evidence.topic` ilə gəlir. ⚠️ Açar
  bazada saxlanır — `HajjTopic.key`-i dəyişmək həmin mövzunun dəlillərini qoparır.
- **Telefondakı məzmun yedəyi** `hajj_evidence`-i də daşıyır (`ContentBackupRepository.TABLES`).

### Zəkat bələdçisi (2026-12-30)

| | |
|---|---|
| Giriş | Ana ekranın bələdçi bölməsi (`HomeSectionGuides`) |
| Ekranlar | `compose/screens/zakat/` — `ZakatGuideScreen`, `ZakatCalculatorScreens`, `ZakatComponents` |
| Hesablama | `utils/zakat/ZakatCalculator` (hədlər, № ilə), `MetalRates` + `MetalRatesRepository` (Azərbaycan Mərkəzi Bankının gündəlik bülleteni) |
| Şəbəkə | `ZakatRepository` (+ `ZakatPreferences`-də `zakat_evidence_cache` — `DEVICE_LOCAL_KEYS`-dədir) |
| ViewModel | `ZakatViewModel` |
| Əlavə yolu | hədis/ayə oxucusunun menyusu → «Zəkat bələdçisinə əlavə et» → `ZakatExcerptPicker` |

- **İzahlar kodda (`ZakatGuideContent`), dəlillər bazada** — `ZakatTopic.key` dəyişsə dəlillər qopar.
- Dəlillərin yüklənməsi, qaynaq vərəqi və admin əməliyyatları beş bələdçidə ortaqdır: `GuideEvidenceHost`.

### Oruc bələdçisi (2026-12-30)

| | |
|---|---|
| Giriş | Ana ekranın bələdçi bölməsi (`HomeSectionGuides`) |
| Ekranlar | `compose/screens/fasting/` — `FastingGuideScreen`, `FastingToday` |
| Hesablama | `utils/fasting/FastingDay` — günün hökmü (qəməri tarix adminin hilal elanından, yoxsa platformadan) və axşamdan axşama aralıq |
| Şəbəkə | `FastingRepository` (+ `FastingPreferences`-də `fasting_evidence_cache` — `DEVICE_LOCAL_KEYS`-dədir) |
| ViewModel | `FastingViewModel` |
| Əlavə yolu | hədis/ayə oxucusunun menyusu → «Oruc bələdçisinə əlavə et» → `FastingExcerptPicker` |

- **İzahlar kodda (`FastingGuideContent`), dəlillər bazada** — `FastingTopic.key` dəyişsə dəlillər qopar.
- Qəza sayğacı (`fasting.qada_days`) yalnız cihazdadır, serverə getmir; ehtiyat nüsxə faylına düşür.
- Fitrə ayrıca yazılmayıb: sətir Zəkat bələdçisinin fitrə səhifəsini açır.

### Hədis–ayə bağları (2026-12-31)

| | |
|---|---|
| Yüklənməsi | hədis kitabxanası ilə birlikdə (`HadithSyncEngine`); hədislər var, bağlar yoxdursa bir dəfə ayrıca (`HadithVerseLinks.ensureLoaded`) |
| Yaddaş | `HadithDatabase` v6 → `hadith_verse_links`; yalnız cihazda olan hədislərin bağları oxunur (JOIN) |
| Ayədə | tərcümənin altındakı «Hədislər: N» çipi (`VerseHadithsChip`, kart və kitab görünüşündə eyni) və ayə menyusu → `LinkedHadithsSheet` |
| Surədə | surə kartındakı say, «Surə haqqında» səhifəsinin aşağı zolağı |
| Hədisdə | hədisin altındakı ayə çipləri (`LinkedVerseChips`, kart və kitab görünüşündə) |

- **Bağ bazada əl ilə düzəldilmir** — generatorun siyahısında düzəlir (`tools/hadith-links/README.md`), yoxsa növbəti seed onu geri
  qaytarar. Adminin öz sətri `created_by` ilə fərqlənir və seed ona toxunmur.
- Resurs versiyası artırılmayanda köhnə istifadəçidə bağlar ilk açılışda ayrıca yüklənir, hədislərin özü yenidən endirilmir.

### İman bələdçisi (2026-12-30)

| | |
|---|---|
| Giriş | Ana ekranın bələdçi bölməsi (`HomeSectionGuides`) |
| Ekran | `compose/screens/iman/ImanGuideScreen` |
| Şəbəkə | `ImanRepository` (+ `DuaPreferences`-də `iman_evidence_cache` — `DEVICE_LOCAL_KEYS`-dədir) |
| ViewModel | `ImanViewModel` |
| Əlavə yolu | hədis/ayə oxucusunun menyusu → «İman bələdçisinə əlavə et» → `ImanExcerptPicker` |

- **İzahlar kodda (`ImanGuideContent`), dəlillər bazada** — `ImanTopic.key` dəyişsə dəlillər qopar.

