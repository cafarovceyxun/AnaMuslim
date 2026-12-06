# Dəyişikliklər

[English](CHANGELOG.md) · **Azərbaycanca**

İstifadəçiyə görünən dəyişikliklər burada toplanır. Mağaza buraxılışlarının qısa
«Yeniliklər» mətnləri `fastlane/metadata/` altındadır; tam özəllik istinadı isə
[FEATURES.az.md](FEATURES.az.md) faylındadır.

---

## 2026.11.15 — 2026-11-15

Android və iOS. 2026.10.29 versiyası heç vaxt yayımlanmayıb; onun dəyişiklikləri də buradadır.

### Yeni

- **Hədisləri dinləyin.** Hədislər azərbaycanca səslə oxunur; səs telefonun özündə
  qurulur, yəni internet lazım deyil. Səs modeli bir dəfə endirilir.
- **Yeni loqo və ikon.**
- **İlk açılışda tərcümə addımı** — tərcümə, hədis kitabxanası və sözbəsöz bir
  düymə ilə yüklənir.
- Qiblə xəritəsində telefonun baxdığı istiqamət görünür.

### Dəyişdi

- Axtarış yapışdırılan uzun mətni və kiçik yazı fərqlərini də tapır.
- Ayə və hədis paylaşmaq bir addımdır: mətn, şəkil və ya pano.
- Yeni hədis və tərcümə düzəlişləri daha tez gəlir, tətbiq uzun müddət arxa fonda
  qalandan sonra da (yoxlama artıq gündə bir dəfə yox, saatda bir dəfədir).

### Düzəldildi

- Bəzi qarilərin səsi yüklənmirdi.

---

## 2026.10.17 — 2026-10-17

iOS. Android-də eyni dəyişikliklər 2026.11.15 ilə gəldi.

### Yeni

- Ana ekran üçün **qiraət pleyeri vidceti**: oxut, dayandır, ayə və surələr
  arasında keç.
- **Azərbaycanca sözbəsöz.**
- Hekayələri bəyənmək olur — ortaya iki dəfə toxunaraq və ya ürəyə basaraq.
- Həcc bələdçisinə «Həcc kimə vacibdir» bölməsi əlavə olundu.

### Dəyişdi

- Hekayə videoları daha aydındır, artıq baxılmış video dərhal başlayır.
- «Allahın doxsan doqquz adı var» hədisi Əsmaül Hüsnə siyahısını açır.
- Backend layihənin öz serverinə köçdü — bağlantı daha sürətli və etibarlıdır.
- Həcc və namaz bələdçilərində düzəlişlər.

---

## 2026.10.05 — 2026-10-05

### Yeni

- **Namaz bələdçisi** — dəstəmaz, qüsl və təyəmmüm şəkillərlə; əzan və namazın
  addımları; camaat, Cümə və bayram namazları; nafilə və cənazə. Hər addım hədis
  dəlili ilə.
- **Həcc və Ümrə bələdçisi** — Həcc günləri üzrə addımlar, ihram, miqatlar, təvaf
  və səy sayğacı.
- Çoxhissəli dualarda sayğac, namaz vidcetinə yeni ikonlar.

### Dəyişdi

- Hədis ekranlarında axtarış artıq bütün hədislərdə gedir.
- Ayə və hədis vərəqini yana sürüşdürüb növbəti axtarış nəticəsinə keçmək olur.

---

## 2026.09.19 — 2026-09-19

### Yeni

- **Dualar və Əsmaül Hüsnə** — axtarış, əlfəcin, qeyd, paylaşma və şəkil kimi
  eksportla iki yeni bölmə.
- Səhər və axşam zikrləri üçün bildiriş.
- Oxumağa davam et, ✓ oxundu nişanı, mövzu naviqatoru və çoxhissəli dualar.
- Axtarışa əhatə filtri, oxucuya «səhifədə tap» zolağı. Sarı axtarış vurğusu
  artıq Quranda da işləyir.

### Düzəldildi

- Mağaza versiyasında namaz bildirişlərinin səsi çalınmırdı.
- Yeniləmədən sonra ana ekran vidcetləri bir-birinin məzmununu göstərə bilirdi.
- Oxucudan başqa surə açanda bəzən ekranda köhnə surə qalırdı.

---

## 2026.09.09 — 2026-09-09

Android-də 2026.08.13-dən, iOS-da isə 2026.09.01-dən bəri toplanan hər şey.

### Yeni

- **Namaz vaxtları.** Günün altı vaxtı — Fəcr, Günəş, Zöhr, Əsr, Axşam və İşa —
  ana ekranda, öz ekranında (gün-gün baxışla) və Android ana ekran vidcetində.
  Bildirişlər hər vaxt üçün ayrıca açılır. Hər şey **cihazda** hesablanır:
  şəbəkə sorğusu yoxdur, hesab lazım deyil, koordinat telefondan çıxmır.
  - **Yer** GPS-dən gəlir (yalnız təxmini dəqiqlik) və adını əməliyyat sisteminin
    öz geocoder-i verir. GPS olmayanda tətbiqin içindəki **3 500 şəhərlik oflayn
    siyahı** var; axtarış diakritikaya baxmır — `seki` yazanda *Şəki*, `moskva`
    yazanda *Moscow* tapılır. Koordinatı əl ilə də yazmaq olar. İlk açılışda
    tətbiq səssizcə **69 691 məntəqəlik** genişləndirilmiş kataloqu endirir —
    kiçik şəhər və qəsəbələr oradadır. Hər ikisi endirildikdən sonra tam oflayndır.
  - **Hesablama tək metoddur:** Fəcr və İşa üçün 12° (Fransa / UOIF). Bucaqlar
    və hər vaxta ±30 dəqiqəlik düzəliş Ayarlardadır.
  - **Hündürlük** dənizdən xeyli yüksək yerlər üçün açıla bilər (460 m-də təxminən
    dörd dəqiqə). Default sönülüdür, çünki çap təqvimləri və geniş yayılmış namaz
    kitabxanaları dəniz səviyyəsində hesablayır.
  - 54.5° şimaldan yuxarıda yayda günəş 12°-ə enmir, ona görə Fəcr və İşa gecənin
    bölünməsi ilə təxmin edilir; belə vaxtlar `≈` ilə işarələnir.
  - **İşlətdiyin yerlər yadda qalır.** Təyin etdiyin hər yer — GPS-dən və ya
    siyahıdan — saxlanılır, səyahətdən sonra geri keçmək bir toxunuşdur.
  - Funksiyanın ehtiyac duyduğu icazələr verilənə qədər **ekranda xəbərdarlıq
    qalır** və hansının çatışmadığını adı ilə deyir — səssiz uğursuzluq yoxdur.
  - **Bildiriş səsləri.** Beş səs — iki dəfə deyilən «Hadi namaza» çağırışı, qısa
    ərəbcə səsli xəbərdarlıq, melodik zəng ahəngi, klassik telefon zəngi və alçaq
    vızıltı — cihazın öz səsi və səssiz variantla yanaşı. Hər birini seçməzdən
    əvvəl dinləmək, seçimi isə bir toxunuşla **bütün vaxtlara** tətbiq etmək olar.
  - **Cümə** cümə gününün Zöhründən ayrıdır — həm siyahıda, həm də bildirişində.
  - **Əvvəlcədən və sonradan xatırlatma.** Namazdan təyin etdiyin qədər dəqiqə
    əvvəl bildiriş gəlir, vaxt girəndən sonra isə ardınca xatırladıcı.
  - **iOS-da da ana ekran vidcetləri** — canlı geri sayımla növbəti namaz və günün
    bütün vaxtları. Android vidcetinə tətbiq loqolu variant və divar kağızının
    üstündə nə qədər qatı görünəcəyini təyin edən sürüşdürücü əlavə olundu.

- **Azərbaycanca tərcümə səsi.** Quran tərcüməsi tam səsləndirildi (114 surə) və
  tətbiqdən yüklənir. Pleyerdə səs mənbəyi düyməsi (yalnız ərəbcə · yalnız
  tərcümə · hər ikisi), qari vərəqində «Tərcümə səsi» bölməsi, yükləmə ekranında
  ayrıca bölmə. Tərcümə oxunarkən də ayə vurğulanması ayəni izləyir; iOS-da
  oxutma ayə-ayə klip növbəsi ilə işləyir.
- **Ərəbcə interfeys.** Beşinci tətbiq dili; seçiləndə bütün düzülüş sağdan-sola
  keçir, azərbaycanca hədis və tərcümə mətnləri isə öz yazı istiqamətini saxlayır.
- **Hədisdə kitab rejimi.** Hədislər kartsız, davamlı kitab mətni kimi axır —
  indeksdəki düymə ilə açılıb-bağlanır.
- **Cild icmalı vərəqi.** Kitab, bab və alt-babların bütöv ağacı; «hamısını aç»,
  «hamısını yığ» və müqəddimə bəndi ilə.
- **Barmaqla mətn ölçüsü.** Oxuyucuda iki barmaq tərcüməni, üç barmaq ərəbcə
  mətni böyüdüb-kiçildir.
- **Oxuyucunun öz ayarlar vərəqi**, üstəlik **açılış rejimi** seçimi — oxuyucu
  indeksdən, əlfəcinlərdən və tarixçədən hansı düzülüşdə açılsın («sonuncu
  istifadə olunan» daxil).
- **Tətbiq mətninin ölçüsü.** İnterfeys mətnlərini böyüdüb kiçildən sürgü; Quran
  və hədis mətnləri öz ayarlarında qalır.
- **Tab-lar arasında sürüşdürmə** — alt paneldəki bölmələr arasında keçid
  jestlə də mümkündür, keçid animasiyaları ilə.
- **Günün ayəsi kartını** ana səhifədə göstər/gizlət ayarı.
- **Təkliflər lövhəsi.** Ayarlardan təklif göndər və ya problem bildir, başqalarının
  yazdığına səs ver, hər birini «açıq», «planlaşdırılıb» və «tamamlandı»
  mərhələləri boyunca izlə. Göndərilən mətn başqalarına görünməzdən əvvəl
  yoxlanılır və **heç bir kimlik saxlanmır**; öz təklifini izləməyə imkan verən
  qəbz yalnız cihazında qalır.
- **Ana səhifədə hekayələr.** Günün ayəsi/hədisi və yeni əlavə olunan funksiyalar
  toxunula bilən dairələr kimi görünür və tam ekranda oynayır — şəkil və video
  varsa, onlarla birlikdə.
- **Ana səhifə düzülüşü.** Ana səhifədə hansı bölmələrin, hansı sırada görünəcəyi
  artıq ayrıca ayardır.
- **Quran oxuyucusunda kitab rejimi.** Ayə-ayə oxuyucu müshəf səhifələri kimi
  düzülüb səhifə-səhifə vərəqlənə bilir və durduğun ayəni saxlayır.
- **Səhifə çevirmə animasiyaları.** Altı üslub — adi, solğunlaşma, yaxınlaşma,
  dərinlik, kitab və kub — hər iki oxuyucu üçün; hədis babları da əsl səhifə kimi
  çevrilir və bab qurtaranda səhifə düymələri növbəti baba keçir.
- **Hədis üçün rəvayət seçici** — bir neçə rəvayəti olan hədislərdə.
- **Qiymətləndirmə təklifi**: tətbiq bir müddət istifadə olunandan sonra bir dəfə
  soruşulur, üstəlik ayarlarda «Tətbiqi qiymətləndir» sətri. Konkret ulduz sayı
  heç vaxt istənmir.

- **Hər şeyi daşıyan ehtiyat nüsxə.** Eksport faylı əvvəllər yalnız Quran
  əlfəcinlərini və əl ilə sadalanmış bir dəstə ayarı saxlayırdı — yeni telefonda
  hədis əlfəcinləri, hər iki oxuma tarixçəsi, mövzu rəngi və ana ekranın düzülüşü
  səssizcə itirdi. İndi ayarların hamısını daşıyır, kənarda yalnız köhnə cihaza
  aid olanlar qalır. Eyni faylı iki dəfə import etmək əlfəcinləri artıq ikiləmir,
  köhnə buraxılışın yazdığı fayl isə açılmağa davam edir.
- **Paylaşma şəklinə əlavələr.** Yazı rəngini əl ilə vermək olar — çalar və tündlük
  xətkeşi, ağ və qara qısayolları — ya da «Avto»-da saxlamaq: o, şəklin parlaqlığını
  ölçüb açıq və ya tünd yazı seçir. Önizləmə iki barmaqla yaxınlaşır, amma yazılan
  fayl dəyişmir; redaktor açıqkən kart portretdə qalır; format, qaraltma və tərcümə
  üslubu (sans, serif, mono) da ayrıca seçilir.
- **Hədis oxumaq üçün köməkçilər.** Sürüşdürərkən cari babın adı ekranın yuxarısında
  üzür, aşağı kənardakı incə xətt babın nə qədərinin qaldığını göstərir, rəvayətləri
  isə cütləşdirmək olar — hər tərcümə öz ərəbcəsinin altında dayanır.
- **Mətn və ya şəkil kimi paylaşma** eyni vərəqdən, mətni kopyalayan sətirlə
  birlikdə.

### Dəyişdi

- **Günün ayəsi/hədisi kartı** yenidən düzüldü: tərcümə öndə, ərəbcə altda; hədis
  oxuyucusunun şrift və ölçü ayarlarına hörmət edir.
- **Ayarlar ekranı** yenidən qruplaşdırıldı — «Oxuma», «Hər iki oxucu» və «Bütün
  ayarlar» bölmələri.
- **Hədis redaktoru** (moderator): panodan `1§ 2§ 3§ 4§` formatı ilə bir neçə
  hədis eyni anda doldurulur, əl ilə əlavə edilib çıxarılır və toplu saxlanılır.
- **Günün ayəsi** növbəyə çevrildi: bir günə bir neçə yuva düşür, yəni eyni tarixə
  birdən çox ayə və ya hədis yayımlana bilir; xatırlatmalar da növbəni izləyir
  (iOS-da yaxın bildirişlər sistemə əvvəlcədən verilir).
- Paylaşılan kartlarda **mağaza QR-i artıq standart açıqdır**; «Məzmun» alətindən
  söndürülür.
- **İlk açılış ekranlarına** bildiriş addımı əlavə olundu; sistem bir daha
  soruşmayacaqsa, bunu açıq deyir.

### Düzəldildi

- **Ərəbcə axtarış**: mushafdan birbaşa kopyalanan mətn — vəqf işarələri və kiçik
  hərflərlə birlikdə — artıq nəticə qaytarır (əvvəl boş çıxırdı).
- **Səhifə çevirmə düymələri**: klaviaturanın PAGE UP / PAGE DOWN düymələri və
  S Pen düyməsi oxuyucuda etibarlı işləyir.
- **Günün ayəsi kartı internetsiz itmir** — son alınan məzmun göstərilir (köhnə
  gündən qalan məzmun göstərilmir).
- Ərəbcə interfeysdə azərbaycanca mətnlərin güzgülənməsi (nömrə və durğu
  işarələrinin yer dəyişməsi) aradan qaldırıldı.
- **Ekran sönəndə oxuma dayanmır** (Android). Pleyer prosesi canlı saxlayırdı,
  amma CPU və radionu yox — növbəti şəbəkə oxunuşu bitmirdi və səs səssizcə
  kəsilirdi.
- **Mini pleyer və oxutma düyməsi tətbiq bağlanıb açılandan sonra qalır** — son
  surə və ayə itmir, bərpa olunur.
- **Paylaşma və mağaza sətri iOS-da da işləyir**; App Store siyahısı yayımlanana
  qədər hər iki sətir gizli idi.
- **Hədis babı bəzən birincidən yox, axırıncı hədisdən açılırdı:** mətn hələ
  yüklənərkən siyahı lövbərini sondakı naviqasiya düymələrinə salırdı.
- **Yeni əlavə olunmuş hədis yalnız tətbiq bağlanıb açılandan sonra görünürdü**
  (iOS).
- **Yarımçıq qalan qiraət endirməsi artıq bunu bildirir** — qarini yenidən açanda
  çatışmayan surələr endirilir.

---

## Əvvəlki buraxılışlar

Bu fayldan əvvəlki buraxılışların qeydləri mağaza siyahılarındadır:
[Google Play](https://play.google.com/store/apps/details?id=com.cafarovceyxun.anamuslim)
və [App Store](https://apps.apple.com/az/app/id6799231138) (iOS ilk buraxılışı —
2026-08-15). Play üçün göndərilən «Yeniliklər» mətnləri
`fastlane/metadata/android/<dil>/changelogs/` altında saxlanılır.
