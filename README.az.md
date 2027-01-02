<p align="center">
  <img src="docs/brand/anamuslim_playstore.png" alt="AnaMuslim loqosu" width="120">
</p>

<h1 align="center">AnaMuslim</h1>

<p align="center">
  Quran və hədis, azərbaycan dilində. Reklam yoxdur, izləmə yoxdur, internetsiz də işləyir.
</p>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.cafarovceyxun.anamuslim"><img alt="Google Play-dən yüklə" src="docs/assets/google-play-badge.png" height="40"></a>
  <a href="https://apps.apple.com/az/app/id6799231138"><img alt="App Store-dan yüklə" src="https://developer.apple.com/assets/elements/badges/download-on-the-app-store.svg" height="40"></a>
</p>

<p align="center">
  <a href="https://github.com/cafarovceyxun/AnaMuslim/actions/workflows/android.yml"><img alt="CI" src="https://github.com/cafarovceyxun/AnaMuslim/actions/workflows/android.yml/badge.svg"></a>
  <a href="LICENSE"><img alt="Lisenziya: GPL v3" src="https://img.shields.io/badge/license-GPLv3-blue.svg"></a>
</p>

<p align="center">
  <a href="https://cafarovceyxun.com/anamuslim/">Sayt</a> · <a href="README.md">English</a> · <b>Azərbaycanca</b>
</p>

<p align="center">
  <img src="docs/screenshots/01-home.png" alt="Ana ekran: namaz vaxtları və bələdçilər" width="190">
  <img src="docs/screenshots/02-reader.png" alt="Oxucu: təcvid rəngləri və azərbaycanca tərcümə" width="190">
  <img src="docs/screenshots/03-mushaf.png" alt="Müshəf rejimi" width="190">
  <img src="docs/screenshots/05-hadith.png" alt="Hədis oxucusu" width="190">
</p>

<p align="center">
  <img src="docs/screenshots/06-search.png" alt="Quran və hədis üzrə axtarış" width="190">
  <img src="docs/screenshots/07-salah.png" alt="Namaz bələdçisi" width="190">
  <img src="docs/screenshots/08-hajj.png" alt="Həcc və Ümrə bələdçisi" width="190">
  <img src="docs/screenshots/10-asma.png" alt="Əsmaül Hüsnə" width="190">
</p>

---

AnaMuslim azərbaycanca oxuyanlar üçün Quran və hədis tətbiqidir. İçində Quranın
qeydləri ilə birlikdə tam azərbaycanca tərcüməsi, sözbəsöz məna, təcvid rəngləri
və 16 qari var; yanında isə ərəbcə və azərbaycanca hədis kitabxanası. Məzmun bir
dəfə yükləndikdən sonra internet lazım olmur.

Hesab açmaq tələb olunmur, satın alınacaq heç nə yoxdur. Tətbiqdə nə analitika,
nə də reklam SDK-sı var.

Mətni onu oxuyanlar saxlayır. Ayədə, tərcümədə və ya hədisdə səhv görsəniz,
oxucunun içindən bildirə bilərsiniz. Yoxlayan şəxs baxır, təsdiqlənən düzəliş
mağaza yeniləməsini gözləmədən bütün istifadəçilərə çatır.

AnaMuslim [AlfaazPlus-un QuranApp](https://github.com/AlfaazPlus/QuranApp)
layihəsindən ayrılıb, sonra eyni kodun Android və iOS-da işləməsi üçün Kotlin
Multiplatform üzərində yenidən qurulub. Müəllif qeydləri [NOTICE](NOTICE)
faylındadır.

## Nələr var

- **Quran oxucusu** — dörd düzülüş (ayə-ayə, mushaf səhifəsi, tərcümə, şaquli),
  KFQPC təcvid mushafı daxil beş ərəb xətti, ərəbcə və tərcümə üçün ayrıca mətn
  ölçüsü. İki barmaqla böyüdüb-kiçiltmək olur.
- **Sözbəsöz** — azərbaycanca, ingiliscə, rusca və türkcə, hər sözün səsi ilə.
- **Hədis kitabxanası** — cild, kitab və bablar üzrə; davamlı oxumaq üçün kitab
  rejimi. Hədisləri azərbaycanca dinləmək də olur: səs telefonun özündə qurulur,
  internet lazım deyil.
- **Qiraət** — 16 qari və tərcümə üçün azərbaycanca səs. Təkrar, sürət, ayə
  izləmə və oflayn yükləmə.
- **Axtarış** — ərəbcə mətndə, tərcümədə, surə adlarında və hədislərdə.
  Mushafdan birbaşa kopyalanan ərəbcə də tapılır.
- **Dualar və Əsmaül Hüsnə** — mənbələri, qeydləri, əlfəcinləri, səhər və axşam
  zikri xatırlatmaları ilə.
- **Namaz vaxtları və qiblə** — hesablama cihazda gedir, yeriniz telefondan
  çıxmır. Qiblə ekranında həm xəritə, həm kompas var.
- **İman, Namaz, Həcc, Zəkat və Oruc bələdçiləri** — imanın altı əsası, dəstəmaz, namazın addımları, Cümə,
  bayram və cənazə namazları, Həcc və Ümrə gün-gün, zəkat hesablayıcısı, bu günün
  orucu və qəza sayğacı; hər addım öz hədisi ilə.
- Əlfəcinlər, tarixçə, günün ayəsi, ana ekran vidcetləri, mətn və ya şəkil kimi
  paylaşma, beş interfeys dili (azərbaycanca, ingiliscə, rusca, türkcə və sağdan
  sola düzülüşlə ərəbcə).

Bütün siyahı bölmə-bölmə [FEATURES.az.md](FEATURES.az.md) faylındadır.

## Qurmaq

Android SDK və JDK 17 və ya daha yenisi lazımdır.

```bash
git clone https://github.com/cafarovceyxun/AnaMuslim.git
cd AnaMuslim
echo "sdk.dir=$HOME/Library/Android/sdk" > local.properties   # öz SDK yolunuzu yazın
./gradlew :app:assembleDebug
```

APK `app/build/outputs/apk/debug/` qovluğuna düşür. Debug build
`com.cafarovceyxun.anamuslim.test` id-si ilə qurulur, yəni mağazadakı tətbiqi
əvəz etmir, yanında qurulur.

iOS üçün bir dəfə Gradle sync edin, sonra `iosApp/iosApp.xcodeproj`-u Xcode-da açın.

Release imzası `keystore.properties`-dən oxunur; başlamaq üçün
[keystore.properties.example](keystore.properties.example)-ı kopyalayın. Nə bu
fayl, nə də `local.properties` commit olunmamalıdır.

Kodu dəyişmək fikrindəsinizsə, əvvəlcə [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md)-ni
oxuyun. Orada hansı yoxlamaların işlədiləcəyi və artıq düşdüyümüz tələlər yazılıb —
onların çoxunu nə kompilyator, nə də testlər xəbər verir.

## Kodun düzülüşü

```
shared/    Kotlin Multiplatform modulu: ekranlar, view model-lər, baza, sinxron
app/       Android tətbiqi: activity-lər, vidcetlər, media servisi, Android Auto
iosApp/    Ortaq Compose UI-ni saxlayan Xcode layihəsi və WidgetKit uzantısı
inventory/ Qiraət, xətt, tərcümə və sözbəsöz məlumatlarının manifestləri
tools/     Məzmun hazırlamaq üçün oflayn skriptlər (təcvid, səs, yoxlamalar)
docs/      Tərtibatçı qeydləri, baza sxemi, mağaza mətnləri, brend faylları
fastlane/  Mağaza metadatası, buraxılış qeydləri və ekran görüntüləri
```

İnterfeys Compose Multiplatform və Material 3 ilə yazılıb. Məlumatlar Room
(paketlənmiş SQLite) və DataStore-da saxlanılır; şəbəkə Ktor və
kotlinx.serialization ilə gedir. Tərcümə, hədis və günün ayəsi kimi məzmun öz
serverimizdəki Supabase-dən gəlir. Android-də səsi Media3 oxudur.

## Töhfə vermək

Xəta bildirişləri, tərcümə düzəlişləri və pull request-lər — hamısı xoşdur.

- Quran tərcüməsində və ya hədisdə bir sözü düzəltməyin ən qısa yolu tətbiqin
  içindəki bildiriş düyməsidir.
- Qalan hər şey üçün [issue](https://github.com/cafarovceyxun/AnaMuslim/issues)
  açın, pull request göndərməzdən əvvəl isə [CONTRIBUTING.md](CONTRIBUTING.md)-yə
  baxın.
- Təhlükəsizlik problemlərini gizli bildirin — [SECURITY.md](SECURITY.md).

Hər buraxılışda nəyin dəyişdiyi [CHANGELOG.az.md](CHANGELOG.az.md)-dədir. Tətbiqin
nəyi saxladığı və hansı serverlərlə danışdığı [PRIVACY.md](PRIVACY.md)-də yazılıb.

## Lisenziya

AnaMuslim [GNU General Public License v3.0](LICENSE) altında azad proqramdır.
GPLv3 proqramından törədiyi üçün yaydığınız hər versiya, binar fayllar da daxil,
GPLv3 altında qalmalı və mənbə kodu ilə birlikdə verilməlidir. Şriftlər, qiraətlər,
tərcümələr və digər paketlənmiş fayllar öz lisenziyalarını saxlayır — siyahı
[CREDITS.md](CREDITS.md)-dədir.
