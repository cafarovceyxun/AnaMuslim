# Tərtibatçı qeydləri

Bu fayl AnaMuslim üzərində işləyərkən yığılmış qaydalar və tələlərdir. Əksəriyyəti elə
xətalardır ki, **nə kompilyator, nə testlər, nə də sürətli əl sınağı** onları tutur — biz
onları istifadəçi şikayətindən, mağaza rəddindən və ya cihazda saatlarla axtarışdan sonra
tapmışıq. Tarixlər problemin tapıldığı günü göstərir.

Kodda «bax docs/DEVELOPMENT.md» yazılan şərhlər bu sənədin uyğun bəndinə işarə edir.

## Qurma və yoxlama

- **JDK 17+** lazımdır. Sistemdə köhnə JDK varsa Android Studio-nun öz JBR-ini işlət:
  `JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew ...`
- **Dörd yoxlama hədəfi:** `:app:compileDebugKotlin`, `:shared:compileDebugKotlinAndroid`,
  `:shared:compileKotlinIosSimulatorArm64`, **`:shared:compileCommonMainKotlinMetadata`**.
  Sonuncusu vacibdir: üç platforma hədəfi keçsə də, common-only stdlib xətalarını yalnız metadata
  analizi tutur — IDE-də görünüb CLI-də görünməyən xətaların səbəbi budur.
- ⚠️ **Bu dörd hədəf test mənbələrini qurmur.** Test dəsti aylarla sınıq qala bilər — 2026-08-09-da
  məlum oldu ki, `commonTest`/`iosTest` **2026-07-27-dən bəri** kompilyasiya olunmur (bir DAO
  imzası dəyişib test yenilənməyib; bir test isə okio `Closeable` üzərində stdlib `use`-u
  çağırırdı — okio-nun `Closeable`-ı `kotlin.AutoCloseable` deyil, ona görə yalnız JVM-də həll
  olunur). Kotlin dəyişikliyindən sonra testləri də işlət:
  `./gradlew :shared:testDebugUnitTest :shared:iosSimulatorArm64Test`.
  Test yalnız JVM-də keçirsə, bu, iOS-da olmayan API deməkdir.
- **Debug paket `com.cafarovceyxun.anamuslim.test`-dir** (`applicationIdSuffix = ".test"`), yəni
  Play Store-dakı tətbiqin yanında qurulur. Sınaq edəndə suffikssiz paketi açıb nəticə çıxarma.
- İş bitəndə `./gradlew --stop` — Gradle/Kotlin/KSP daemon-ları bir neçə GB yaddaş tutur.

## Kod konvensiyaları və tələlər

- **commonMain-də həmişə `viewModel { T() }`** — `viewModel<T>()` (factory-siz) Kotlin/Native-də
  refleksiya olmadığı üçün iOS-da runtime çökməsi verir. Kod kompilyasiya olunur, testlər keçir,
  xəta yalnız ekran render olunanda çıxır.
- **Tab kökünü heç vaxt başqa ekranın üstünə push etmə (iOS naviqasiyası):** `AppDestination`-da
  bottom-bar tab kökləri (`Home`/`ReaderIndex`/`HadithIndex`/`Search`/`Settings`) **yalnız bar
  vasitəsilə** açılmalıdır. Bir ekranın üstünə açmaq lazımdırsa detal route-unu işlət
  (`SettingsDetail`/`SearchDetail`). Səbəb: `BottomTabBar` tab dəyişəndə `popUpTo(start)
  { saveState = true }` ilə cari yığını saxlayır — push olunmuş tab kökü həmin yığına düşür və
  `restoreState` sonra **yanlış tab-ı yanlış ekranla** bərpa edir (Quran tab-ına basanda Ayarlar
  açılırdı). Kompilyator da, testlər də tutmur; Android bu tələyə düşmür, çünki orada eyni düymələr
  ayrıca Activity açır.
- **Provider/DI seam qaydası:** hər platformada tətbiqi olan seam → `?: error(...)` (unset = wiring
  səhvi); hansısa platformada hələ tətbiq olunmayan seam → **inert default** (əks halda bir qeydiyyatsız
  provider bütün ekranı yıxır). ⚠️ **İnert default UI-ni azad etmir:** o, çökməni əvəz edir, davranışı
  yox. Seam-in qeydiyyatdan keçib-keçmədiyini bildirən `isAvailable` bayrağı ver və **UI həmin
  əməliyyatı ancaq o zaman təklif etsin** (`WbwAudioDownloadProvider` nümunədir) — yoxsa düymə basılır,
  vərəq açılır və heç nə olmur.
- **Paylaşılan ekrana default-lu davranış callback-i vermə:** `onExport: (…) -> Unit = {}` kimi
  opsional parametr Android host-dan verilir, `AppNavHost`-dan verilmir → iOS-da düymə **səssizcə
  heç nə etmir** (Eksport/İmport aylarla belə qaldı). Davranış platformadan asılıdırsa öz seam-inə
  çıxar (məs. `TextDocumentSaver`/`TextDocumentOpener`), ekran isə öz-özünə yetərli olsun. Parametr
  həqiqətən lazımdırsa **default vermə** — kompilyator onda hər çağırış yerini göstərir.
- **Yarımçıq `initReader` oxucunu kilidləyir (2026-09-15):** `ReaderViewModel` app-scoped-dur və
  `initReaderIfNeeded` təkrar açılışları **imza** ilə süzür. İmza `initReader`-in ən başında yazılırdı,
  ona görə açılış yarıda kəsiləndə (naviqator modal vərəqdədir və seçimdən sonra `onClose()` vərəqi
  bağlayır → `rememberCoroutineScope()` ləğv olunur; fırlanma da eyni şeyi edir) ekranda **köhnə surə**
  qalır, ViewModel isə «yeni surə artıq açılıb» sanırdı. Ondan sonra həmin surəni istəmək heç nə etmirdi
  və yalnız tətbiqi **tam bağlamaq** (ViewModel ölür) düzəldirdi — istifadəçinin «başqa surəyə keçəndə
  həmən surəni açır» şikayəti budur. İki qayda: (1) imza yalnız açılış **sona çatanda** qalır, ləğv/xəta
  onu geri alır; (2) naviqasiya `ReaderViewModel.navigateTo()` ilə **viewModelScope**-da gedir, vərəq isə
  dərhal bağlanır. Oxucudan yeni naviqasiya yolu əlavə edəndə `initReader`-i kompozisiyanın scope-unda
  çağırma.
- **`rememberCoroutineScope()` çox addımlı iş üçün etibarlı deyil:** `applyAppLanguage`
  (→ `AppCompatDelegate`) və Android-də Activity-ni yenidən yaradan hər şey kompozisiyanı dispose
  edir və həmin scope-u **ləğv edir** — qalan addımlar səssizcə düşür (import zamanı dil tətbiq
  olunurdu, ondan sonrakı mövzu/ayarlar isə yox). Belə axını proses-ömürlü scope-da işlət və
  platformanı yenidən yaradan addımı **sonuncu** qoy. Toast/etiket mətnlərini də `getString`
  (suspend) ilə sonradan yox, `stringResource` ilə əvvəlcədən oxu.
- **Ekranın içindəki səhifə dəyişəndə `remember` itir (2027-01-02):** bələdçilər səhifələrini `when (state.page)` ilə dəyişir.
  Bölmə açılanda siyahı kompozisiyadan çıxır, onun `rememberScrollState()`-i də silinir: istifadəçi geri qayıdanda siyahının
  başına düşürdü. Eyni şey bir pillə yuxarıda da var: bələdçi ana ekranın üstündəki dialoqdur, oxucu isə eyni `NavHost`-un
  route-udur, ona görə mənbəni açanda ana ekranın bütün `remember`-ləri gedir və geri qayıdan bələdçini yox, ana ekranı
  görürdü. Kompilyator və testlər susur. Bələdçi səhifəsində `rememberGuideScroll()`/`rememberGuideListState()` işlət
  (`GuidePlaces.kt`), açıq bələdçi və onun vəziyyəti isə `HomeGuidesViewModel`-də qalsın; başqa ekrana keçəndə bələdçini
  `onBack` yox, `onLeave` ilə bağla.
- **Jest kadrında DataStore-a yazma (2026-10-18):** hər yazı **bütün** ayarlar faylını yenidən
  serializasiya edir, fayl isə məzmun keşləri ucbatından ~1 MB-dır (dua, namaz/həcc dəlilləri). Qiblə
  xəritəsi sancağı hər sürüşdürmə kadrında 3 yazı ilə saxlayırdı → yazılar `DataStoreImpl` növbəsində
  yığılır, hər mesaj ayarların tam nüsxəsini saxlayır və yarım dəqiqəlik sürüşdürmə 256 MB heap-i
  doldururdu (`OutOfMemoryError` çəkilişdə, DataStore-da, crash handler-də — iz hər dəfə başqa yerdə).
  Kompilyator, testlər və qısa sınaq susur. Davamlı dəyəri (jest, slayder) **sakitləşəndən sonra**
  yaz (`QiblaPreferences.savePin` → `debounce`), bir-biri ilə bağlı açarları bir `edit`-də yaz.
  Heap dump-da əlamət: eyni böyük sətir onlarla nüsxədə, `Message$Update.lastState` altında.
- **`remember(key)` ilə yaradılan state açarsız effektdə köhnəlir (2026-10-18):** `var x by
  remember(a, b) { mutableStateOf(…) }` açar dəyişəndə **yeni** state obyekti verir, amma
  `LaunchedEffect`/`pointerInput` bloku açarı dəyişməyibsə köhnə obyekti izləməyə və ona yazmağa davam
  edir. Qiblə xəritəsində «yerimi təyin et»dən sonra tayllar yüklənmirdi. Belə state-i oxuyan hər
  effekt/jest blokuna **eyni açarları** ver (`QiblaMapCanvas`).
- **Sistem seçicisinin nəticəsi formanın HAZIRKI dəyərini oxumasın (2026-12-15):** fayl seçici ayrıca
  Activity-dir; qayıdanda ekran yenidən qurula bilər və `remember` ilə saxlanan forma serverdəki köhnə
  sətrə qayıdır. Admin APK yükləməsi buna görə yeni APK-nı **köhnə versionCode adı ilə** yüklədi (köhnə
  buraxılışın faylının üstünə), istifadəçi isə ekranda yazdığı nömrəni görürdü. Qayda: nəticədən asılı
  olan dəyəri **düyməyə basılan anda** ViewModel-də yadda saxla, yazılıb saxlanmamış forma sahələrini
  `rememberSaveable` et və nəticə mesajında faktiki adı göstər. Daha yaxşısı — dəyəri faylın özündən oxu:
  «Buraxılışlar» paneli indi versionCode/paket/imzanı APK-dan alır (`ApkInspector`), formdan yox.

- **Tam ekran səth `Dialog` olmalıdır, inline yox:** `ReaderProvider`-in altındakı vərəqlərdən açılan
  tam-ekran ekranları (məs. `QuranImageEditorScreen`) birbaşa emit etmə — `Dialog(properties =
  DialogProperties(usePlatformDefaultWidth = false))` içinə sal. Səbəb: provider həm tam ekranlı
  reader-dən, həm də `QuickReference` kimi **modal vərəqdən** çağırılır; inline emit ikinci halda
  vərəqin popup pəncərəsinin altında qalır və düymə **səssizcə heç nə etmir**. Kompilyator tutmur,
  Android-də də eyni struktur var.
- **Tam ekran `Dialog`-un alt paneli klaviaturanın altında itir (2026-12-30):** Compose dialoqu öz pəncərəsidir və
  Android-də ona Activity-nin `adjustResize`-ı keçmir. Klaviatura açılanda pəncərə yuxarı **sürüşür**, altda sabit
  duran panel (zəkatın nəticəsi) isə görünmür. Məzmuna `dialogKeyboardPadding()` ver: pəncərəni `ADJUST_RESIZE`-a
  keçirir və `imePadding()` əlavə edir. iOS-da heç nə etmir — orada dialoq klaviaturanın üstündə özü bitir.
- **Dialoq bağlanarkən göstərilən toast iOS-da itir (2026-10-08):** `IosToast` açar pəncərəyə
  qoşulur, `Dialog` isə öz pəncərəsidir — `onFinished` içində dərhal göstərilən toast dialoqla
  birlikdə sökülür (video redaktorunun «Alınmadı/Çox böyükdür» xətaları görünmürdü). Nəticəni
  dialoq kompozisiyadan çıxandan sonra ver (`rememberMediaPicker` → `pendingResult`). Android
  susur, çünki orada toast Activity-yə bağlıdır.
- **Compose Resources-da `%%` yazma:** `Res.string` formatlaması Android `getString`-dən fərqli olaraq
  `%%`-i escape kimi açmır — ekranda hərfi `%%` görünür (`similarVerseRowMeta` buna düşmüşdü). Faiz
  işarəsi lazımdırsa `composeResources/values*/strings.xml`-də tək `%` yaz. Bu fayllar Android
  `R.string` tərəfindən oxunmur, ona görə təhlükəsizdir.
  Eyni səbəbdən apostrofu da qoruma: `\'` ekranda tərs xətlə çıxır («Couldn\'t», 2027-01-01-də 12 sətir belə idi), sadəcə `'` yaz.
- **Əskik lokalizə sətri səssizcə ingiliscəyə düşür:** Compose Resources açar `values-xx`-də yoxdursa
  `values`-a fallback edir — nə kompilyator, nə test, nə də ekran görüntüsü bunu xəbər verir, sadəcə
  həmin sətir ingiliscə görünür. 2026-08-08-də `values-ru` **169**, `values-tr` **10** sətir geridə
  qalmışdı (plan «üç sətir» sanırdı). Dil qovluqları **beşdir** — `values` (ingiliscə), `values-az`,
  `values-ar`, `values-ru`, `values-tr` — yeni sətir əlavə edəndə hamısını doldur, sonra yoxla:
  `grep -o 'name="[^"]*"' values/strings.xml | sort -u` çıxışlarını `comm -23` ilə müqayisə et.
  ⚠️ Türkcə App Store-un **əsas lokallaşdırma dilidir** (azərbaycanca dəstəklənmir) — tr boşluğu
  mağaza səviyyəsində görünür.
- **Ərəbcə interfeys bütün düzülüşü RTL edir (2026-08-20):** `QuranAppTheme` `LocalLayoutDirection`-ı
  tətbiq dilindən verir, ona görə istiqamətini özü təyin etməyən **hər** mətn ərəbcədə çevrilir.
  Latın hərfli abzas sağa dayanır, sətrin əvvəlindəki nömrə ilə sonundakı durğu işarəsi yer dəyişir
  («596. Bizə…» → «:Bizə… .596») — mətn güzgülənmiş görünür, kompilyator və testlər susur. Hədis
  məzmunu və tərcümə adları həmişə azərbaycancadır: onları `TextStyle.withScriptDirection(arabic =
  …)` ilə öz yazısına bağla (`HadithDisplayNames.kt`). Quran tərcümələri artıq `TranslationText`-də
  dil üzrə istiqamət alır. Eyni səbəbdən yeni `LocalLayoutDirection provides LayoutDirection.Ltr`
  yazanda soruş: bu, məzmunun yazısına görədirmi, yoxsa sadəcə LTR interfeys güman edir?
- **UIKit interop toxunuşu udur (iOS, 2026-08-31):** `UIKitViewController`/`UIKitView` ilə qoyulan
  görünüş altındakı Compose jestlərini **almır** — hekayənin video slaydında pauza, sağ/sol keçid və
  aşağı sürüşdürmə ölü qalırdı, şəkil slaydında isə hamısı işləyirdi. Uşaq görünüşdə
  `userInteractionEnabled = false` **bəs etmir**: toxunuşu interop konteyneri tutur. Həlli
  `properties = UIKitInteropProperties(interactionMode = null)` (bax `StoryVideo.ios.kt`).
  Kompilyator, testlər və Android susur.
- **Interop görünüşü url dəyişəndə yenilənmir:** `AndroidView`/`UIKitViewController` factory-si düyün
  ömründə **bir dəfə** işləyir — `remember(url)` yeni pleyer versə də ekranda köhnəsi qalır: ikinci
  video açılmır, zolaq isə yeni pleyerin mövqeyi ilə irəliləyir. `key(url) { ... }` ilə sar.
- **WidgetKit-də `.fixedSize()` vidceti TAM QARA edir (iOS, 2026-09-08):** `Text(timerInterval:)`-ın
  daxili ölçüsü qeyri-müəyyəndir (mətn saniyədə dəyişir); `.fixedSize()` onu ideal ölçüyə sıxanda
  vidcetin **bütün** məzmunu çəkilmir — kart boş qara qalır, nə çökmə, nə log, nə xəbərdarlıq
  (`iosApp/PrayerWidget/PrayerWidgetViews.swift` → `Countdown`). Sərbəst buraxılanda isə mətn
  acgözdür və yanındakı sözü kartın o biri ucuna itələyir, ona görə eni şrift ölçüsünə **nisbətlə**
  məhdudlaşdırılır. ⚠️ Belə bir şeyi araşdırarkən yadda saxla: **render prosesi arxivi keşləyir** —
  yeni build ekrana çatmaya bilər. Keşi sil, sonra tətbiqi işə sal (o, `reloadAllTimelines()` çağırır):
  `rm -rf ~/Library/Developer/CoreSimulator/Devices/<UDID>/data/Containers/Data/PluginKitPlugin/*/SystemData/com.apple.chrono/timelines`
- **iOS vidceti şəffaf/şüşə OLA BİLMİR (2026-09-08):** ana ekranda vidcetin altında divar kağızı yox,
  sistemin öz **qeyri-şəffaf lövhəsi** durur (qaranlıq rejimdə qara, işıqlı rejimdə ağ), ona görə fon
  rəngindəki alfa divar kağızı ilə deyil, həmin lövhə ilə qarışır. Simulyatorda (iOS 26.5) dörd yol da
  ayrıca build-lə sınandı, hamısı qeyri-şəffaf çıxdı: `.ultraThinMaterial` (düz boz), `.fill.tertiary`
  (tünd boz), `Color.clear` (tam qara), iOS 26-nın `glassEffect()`-i (tam qara). Şüşəni yalnız sistem,
  «Clear» ana ekran görünüşündə verir — tətbiqin açarı yoxdur, amma **öz qara qatın onu bloklayır**.
  Ona görə `PrayerCardBackground` fonu bütövlükdə sistemə buraxır (`Color.clear`, üstündə heç nə):
  vidcet sistemin öz vidcetləri kimi davranır və «Clear» görünüşündə həqiqətən şüşə olur. Şərti budur
  ki, mətn `.primary`/`.secondary` olsun və `colorScheme` **məcbur edilməsin** — sabit ağ mətn işıqlı
  rejimin ağ lövhəsində itir (accent yaşılı da `UIColor { traits in … }` ilə iki tonludur).
  ⚠️ Fon qatılığı sürüşdürücüsü **yalnız Android-dədir**: iOS-da alfa sistem lövhəsi ilə qarışdığı
  üçün heç nə etmirdi, ona görə `IosHomeWidgetPinner` silindi (`isAvailable` yenidən Android-ə xasdır).
- **iOS vidceti App Group-dakı snapshot-dan yaşayır:** uzantı ayrı prosesdir — nə DataStore-u, nə
  paylaşılan Kotlin qatını görür. Tətbiq hazır məzmunu (tərcümə olunmuş sətirlər daxil) JSON kimi
  yazır (`PrayerWidgetSnapshot` + `IosPrayerWidgetBridge`), uzantı yalnız oxuyur. Yeni sətir lazım
  olsa **snapshot-a əlavə et**, uzantıya `Localizable.strings` yazma — orada yalnız qalereya adları
  var, çünki WidgetKit onları build vaxtı oxuyur. ⚠️ App Group entitlement-i yoxdursa
  `NSUserDefaults(suiteName:)` **xəta vermir**: yazı tətbiqin öz sandbox-ına düşür və vidcet boş
  qalır — ona görə körpü yazıdan sonra geri oxuyub yoxlayır. Cihaz/TestFlight üçün qrup Apple
  Developer portalında qeydiyyatdan keçməlidir; simulyator bunu tələb etmir.
- **Vidcet uzantısının versiyası app-la eyni olmalıdır (2026-09-16):** `CFBundleShortVersionString`
  fərqlənsə App Store Connect yükləməni qəbul edir, sonra **ITMS-90473** e-poçtu göndərir — nə Xcode,
  nə build, nə də yoxlama hədəfləri xəbərdarlıq edir. Xcode-un General tab-ında «Version» sahəsini
  redaktə etmə: həmin hədəf üçün pbxproj-də yerli yazı yaranır və ortaq faylı üstələyir.
  `ci_pre_xcodebuild.sh` pbxproj-də `MARKETING_VERSION` görsə build-i başlamazdan əvvəl dayandırır.
- **Versiya bir yerdə yazılır (2026-12-31):** repo kökündəki `version.xcconfig`. iOS onu layihə
  səviyyəsindəki konfiqurasiya kimi oxuyur (tətbiq və vidcet miras alır), Android isə
  `app/build.gradle.kts`-də `versionName`/`versionCode`-u ondan qurur. Buraxılışda yalnız
  `MARKETING_VERSION`-u (tarix) dəyiş; eyni gün ikinci Android buraxılışı üçün
  `ANDROID_RELEASE_OF_DAY`-i artır, yeni tarixdə 1-ə qaytar. Rəqəmi `build.gradle.kts`-ə və ya
  pbxproj-ə yazma.
- **`appLocale()` bootstrap anında hələ sistem defoltudur:** `setAppLocale` **ilk kompozisiyada**
  çağırılır, ona görə bootstrap-dan işləyən kod (məs. `NSDateFormatter` ilə həftənin günü) səhv
  dildə çıxa bilər — Compose Resources sətirləri düz gəldiyi halda. `appLocaleFlow`-a abunə ol və
  dil dəyişəndə nəticəni yenidən qur (`IosPrayerWidgetBridge` nümunədir).
- **Ehtiyat nüsxə ayarları əl ilə sadalanmır (2026-09-01):** eksport faylı bütün DataStore açarlarını
  tipli sətir kimi yazır (`PreferenceBackup`), yalnız `DEVICE_LOCAL_KEYS` kənarda qalır. Yeni ayar
  əlavə edəndə **heç nə etmə** — özü daşınır; cihaza bağlı açar (yüklənmiş resurs versiyası, gün/sessiya
  keşi, miqrasiya bayrağı) yazırsansa onu həmin dəstə **əlavə et**, yoxsa yeni telefona köçür və
  yeniləməni «artıq var» sanaraq bloklayır. Tip etiketi məcburidir: DataStore `Int`/`Long`/`Float`/
  `Double`-u ayırır, JSON isə yox — yanlış tiplə geri yazılan açar kompilyasiyada yox, **oxunanda**
  `ClassCastException` verir. (Səbəb: `ExportKeys`-dəki əl siyahısı illərlə geridə qalmışdı — «hər şeyi
  eksport et» hədis əlfəcinlərini, tarixçəni, mövzu rəngini və ana ekran düzənini daşımırdı.)
- **iOS üçün "hədəflər yaşıldır" kifayət deyil** — ekranı simulyatorda aç və gör.
- **App-scoped ViewModel keşi iOS-da proses boyu yaşayır (2026-09-01):** `HadithViewModel`-in bab keşi
  (`hadithCache`) instansiya daxilindədir; redaktor isə öz `viewModel { … }` instansiyasını qurur,
  oxucu `appScopedViewModelStoreOwner()` instansiyasını — yəni yazan tərəf oxuyan tərəfin keşini
  təmizləyə bilmir. Android bunu gizlədir (oxucu ayrıca `ActivityHadith`-dir, hər açılışda təzə
  ViewModel = boş keş), iOS-da isə tək instansiya proses bitənə qədər yaşayır: yeni əlavə olunmuş
  hədis **yalnız tətbiq bağlanıb açılandan sonra** görünürdü. Belə keşi instansiyadan kənar sayğac
  (`hadithContentRevision`) ilə etibarsız et və **eyni sayğacı UI-də açar kimi işlət** — slug
  dəyişmədiyi üçün `LaunchedEffect(slug)` özü yenidən işə düşmür (`HadithBabPager`).
- **Dublikat sinif tələsi:** commonMain-ə tip köçürəndə app-dakı kopyanı **mütləq sil**. Eyni FQN həm
  app-da, həm shared-də qalsa kompilyator susur, amma APK-da ART başqa dex-dəki sinfi yükləyir →
  `NoWhenBranchMatchedException` / `NoSuchMethodError`.
- **Asılılıq versiya sürüşməsi tələsi (yalnız iOS-da partlayır):** Gradle konflikti "ən yüksək versiya
  qalib" ilə həll edir, ona görə A kitabxanası B-ni transitiv olaraq qaldıra bilər — A isə köhnə B-yə
  qarşı kompilyasiya olunub. JVM-də sinif adətən hələ də tapılır (Android susur), Kotlin/Native isə
  simvolu run-time-da axtarır → `No class found for symbol ...`. Kompilyator və testlər bunu **tutmur**.
  Şəbəkə/serializasiya asılılığını dəyişəndə `./gradlew :shared:dependencyInsight --configuration
  iosSimulatorArm64CompileKlibraries --dependency <ad>` ilə **həll olunmuş** versiyanı yoxla, catalog-dakı
  yazını yox. Eyni səbəbdən Ktor engine (`darwin`/`okhttp`) və `ktor-client-core` **bir version ref**
  paylaşmalıdır — engine-lər core-un `@InternalAPI` funksiyalarını çağırır.
- **Android Auto media id tələsi:** browse ağacının verdiyi id (`onGetChildren`) ilə oynatma
  handler-inin gözlədiyi id (`onSetMediaItems`) **eyni sxemdə** olmalıdır. Uyğunsuzluqda media3
  default-a düşür, o da URI-siz elementlər üçün `UnsupportedOperationException` qaytarır və
  `MediaSessionLegacyStub` bunu **səssizcə udur** — maşında sürə seçilir, heç nə olmur, log təmiz,
  kompilyator sakit, telefonda tətbiq normal işləyir. 2026-08-13-də Play güncəlləməni məhz buna görə
  rədd etdi (`chapter_5` verilirdi, `auto_chapter_` gözlənilirdi). İd-lər yalnız
  `RecitationService.kt`-dəki `AutoMediaId` üzərindən qurulsun; sınaqlar:
  `AutoMediaIdTest` (JVM, round-trip) və `AutoBrowsePlaybackTest` (cihaz, Auto-nun `playFromMediaId`
  yolunu təqlid edir — DHU lazım deyil).
  ⚠️ `androidTest` dəsti də sürüşür: 2026-08-13-ə qədər `MainActivityTest` silinmiş `R.id.viewPager`-ə
  baxdığı üçün **bütün instrumentasiya dəsti kompilyasiya olunmurdu**. Yuxarıdakı dörd hədəf bunu
  da qurmur — Auto/media dəyişikliyindən sonra `:app:connectedDebugAndroidTest` işlət.
- **Glance vidcetlərində lazy siyahı kliki tələsi:** `LazyColumn`/`LazyVerticalGrid` elementlərinə
  `clickable` qoyma. Lazy konteyner RemoteViews kolleksiyasıdır, kolleksiyanın klik şablonu isə
  Android-də **yalnız Activity PendingIntent** ola bilər — ona görə Glance hər sətir toxunuşunu
  `InvisibleActionTrampolineActivity`-dən keçirir. Proses soyuq olanda One UI onu kəsir
  (`Skip pre-destroyed transaction item: LaunchActivityItem{dat=glance-action:...}`) və seçim
  **səssizcə düşür** — siyahı sürüşür, log təmizdir, kompilyator susur. Ölçdüm: 8 toxunuşdan 2-si
  çatdı. Səs çalınarkən proses canlı olduğu üçün test **keçir**, sonra istifadəçidə sınır.
  Əvəzinə adi `Column`/`Row` + offset-lə səhifələmə işlət — lazy konteynerdən kənarda eyni
  `actionRunCallback` broadcast-a çevrilir və düşmür. Səhifələməni ağrısız etmək üçün siyahını cari
  elementin üstündən aç (`RecitationPlayerWidgetUi.kt` → `PickerPager`). Yan qeyd: `GridCells.Fixed`
  yalnız **1–5 sütun** dəstəkləyir, artığı `IllegalArgumentException` verir və launcher-də boş vidcet
  kimi görünür.
- **`res/raw` yalnız release-də yox olur (2026-09-16):** `isShrinkResources = true` olduğu üçün R8-in
  resurs təmizləyicisi `R.raw.*`-a **birbaşa** müraciət görməsə faylı «not reachable» sayıb
  `resources.arsc`-dən silir. `getIdentifier(ad, "raw", pkg)` və `android.resource://<pkg>/raw/<ad>`
  formasındakı URI müraciət sayılmır — namaz səsləri buna görə debug-da işləyir, Play-dəki
  buraxılışda isə həm önizləmə (`resId == 0`), həm də bildiriş (kanalın səsi olmayan resursa işarə
  edir → sistem adi bildiriş səsinə düşür) susurdu. Kompilyator, testlər və debug build susur;
  yoxlama yalnız APK-nın içinə baxmaqla olur:
  `unzip -l app/build/outputs/apk/release/*.apk | grep raw` (və `mapping/release/resources.txt`).
  Ona görə hər raw resurs statik xəritədən keçir (`utils/app/AdhanSoundRes.kt`, tam `when`), URI isə
  **nömrə** ilə qurulur (`android.resource://<pkg>/<resId>`) — release-də fayl yolları qısaldılır.
  ⚠️ İkinci qat: **kanalın səsi yaradılandan sonra dondurulur**, ona görə faylı düzəltmək köhnə
  istifadəçidə kifayət etmir — eyni id-ni silib yenidən yaratmaq da işləmir (Android köhnə
  parametrləri bərpa edir). Kanal id-si versiyalanır (`prayer_v2_<id>`), köhnələri isə
  `NotificationUtils.deleteStalePrayerSoundChannels` silir.
- **Glance vidcetləri release-də bir-birinin yerinə keçir (2026-09-15):** `GlanceAppWidgetManager`
  `provider:<GlanceAppWidget sinfinin canonicalName-i>` → receiver xəritəsini **cihazda** saxlayır və
  `getGlanceIds(providerClass)` oradan keçir. Glance-ın consumer ProGuard qaydaları yalnız
  `ActionCallback` varislərini saxlayır — `GlanceAppWidget` varislərinin adını release-də R8 verir,
  o ad isə buraxılışdan buraxılışa sürüşür (siniflər birləşə də bilər). Köhnə xəritə qalır: `a.b`
  artıq başqa vidcetin sinfidir, sətir isə hələ də əvvəlki receiver-i göstərir → `update()` səhv
  `appWidgetId`-yə yazır və **pleyer kartında günün ayəsi görünür**. Debug-da (minify yoxdur) heç vaxt
  təkrarlanmır, kompilyator və testlər susur. İki qat bağlanıb: `refreshAllInstances` id-ləri
  manifestdəki `ComponentName`-dən alır (`GlanceWidgetSupport.kt`) və `proguard-rules.pro`
  `GlanceAppWidget`/`GlanceAppWidgetReceiver` varislərini saxlayır. Yeni vidcet əlavə edəndə id-ləri
  yenə receiver sinfindən al, `javaClass`-dan yox.
- **Vidcet mətnləri `localizedAppContext()` ilə oxunmalıdır:** `wrapContextWithAppLocale` API 33+-da
  bilərəkdən no-op-dur (platforma dili Activity-lərə özü tətbiq edir), amma Glance vidcet
  kompozisiyanı fon worker-ində qurur. `LocaleManager.applicationLocales` ilə SPAppConfigs
  ayrılanda vidcet **sistem dilində** çıxır — surə adları (paylaşılan `AppLocale`) azərbaycanca,
  ətrafındakı bütün etiketlər türkcə idi.
- **Səhifələmə düymələri `onKeyDown`-da tutulmur (2026-08-23):** `onKeyDown` view iyerarxiyasından
  **sonra** çağırılır, Compose isə PAGE_UP/PAGE_DOWN-u fokus keçidi və sürüşən konteynerlərin
  klaviatura dəstəyi üçün udur — cihazda ölçdüm: açılışdan sonra ilk basış yalnız fokusu geri
  düyməsinə aparır («Geri get» tooltip-i çıxır), sonrakılar fokusun yerindən asılı olaraq gah çatır,
  gah yox. Ona görə `MainActivity`/`ActivityHadith` bu düymələri `dispatchKeyEvent`-də tutur
  (ACTION_UP də udulur, yoxsa sistem səs paneli səhifənin üstündə açılır). Səs düymələri bu tələyə
  düşmür — Compose onlara toxunmur, ona görə səhv «volume işləyir, deməli düymə axını sağlamdır»
  nəticəsi çıxır. S Pen düyməsi də məhz PAGE_UP/PAGE_DOWN göndərir
  (`res/xml/spen_remote_action.xml`): Samsung çərçivəsi yalnız tətbiqin elan etdiyi KeyEvent-i
  göndərir — elan olmadan **ikiqat basış** «Anywhere action»-a düşür və tətbiqə heç vaxt çatmır
  (`priority="1"` → tək basış, `priority="2"` → ikiqat; tətbiq başına yalnız bir remote-action
  activity işləyir, o da `MainActivity`-dədir). İstifadəçi tərəfdə Ayarlar → Əlavə funksiyalar →
  S Pen → Air actions açıq olmalıdır.
- **Böyük faylı SAF ilə saxlayanda geri çağırışa güvənmə (2026-09-18):** `TextDocumentSaver` fayl
  seçicisini açır və tətbiq arxa fona keçir; 16 MB-lıq yedək Drive-a yazılarkən sistem **prosesi
  öldürdü** — fayl yazılıb qurtardı, `onSaved(true)` isə heç vaxt çağırılmadı, çünki onu çağıracaq
  proses artıq yox idi. Nəticə: «yedək alındı» yazısı da, tarixin yazılması da düşdü, ana ekrandakı
  xatırlatma uğurlu yedəkdən sonra da qaldı. Kompilyator, testlər və debug-da əl ilə sınaq susur —
  yalnız cihazda, böyük faylla və arxa fonda görünür (`pidof` boş qayıdır). İki qayda: (1) nəticəni
  seçici **açılan anda** yaz, geri çağırışda yalnız ləğv/xətanı geri al (`ContentBackupViewModel`);
  (2) mətni yaddaşda təkrarlama — sətirləri parse etmə, `encodeToByteArray()` əvəzinə
  `bufferedWriter()` işlət, yoxsa fayl yaddaşda üç nüsxə olur və öldürülmə ehtimalı artır.
- **Public bucket-dəki video egress-i yeyir (2026-09-18):** hekayə/elan videosu `public` fayldır,
  yəni hər baxışda **tam** endirilir və CDN-dən gəldiyi üçün Supabase-in «Cached Egress» kvotasına
  yazılır. Üç xam ekran yazısı (27.9 / 21.2 / 19.6 MB) gündə **1.65 GB** verdi və pulsuz plandakı
  5 GB bir neçə günə doldu (160%) — nə kompilyator, nə test, nə tətbiq bunu göstərir, yalnız
  hesabatda görünür. Ona görə `MediaPicker` actual-ları videonu **yükləməzdən əvvəl sıxışdırır**
  (Android: media3 `Transformer`; iOS: `IosVideoTranscoder` — reader/writer, çünki export session
  bitrate qəbul etmir; hər ikisi HEVC, qısa kənar 720, 30 fps, bitrate `MediaPickLimits.targetVideoBitrate`)
  və sıxışdırma alınmasa **xam fayl göndərilmir**, `MediaPickResult.Failed` qayıdır. Media yolunu
  dəyişəndə bu qapını saxla; həcmi yoxlamaq üçün `edge_logs`-a bax (sorğu `docs/supabase/SCHEMA.md`-dədir).
  2026-10-08: storage Oracle-a köçəndən sonra büdcə 8 → 18 MB oldu (405×720-də mətn oxunmurdu) və
  pleyerlər videonu diskdə keşləyir (Android `CacheDataSource`, iOS `StoryVideoCache.ios.kt`).
  ⚠️ **Güzəşt müddəti artıq işlənib (2026-10):** sentyabrdakı aşma üçün orqanizasiya 2026-10-19-a qədər
  grace period-dadır. Supabase-ə görə bundan sonra **ikinci güzəşt yoxdur** — kvota yenə aşılsa məhdudiyyət
  dərhal düşür və orqanizasiyanın **bütün** layihələri (köhnə Tokio da, yeni Frankfurt da) hər API sorğusuna
  `402` qaytarır, yəni tətbiqin onlayn hissəsi ay bitənə qədər ölür. Kvota layihə yox, orqanizasiya üzrədir.
- **`fallbackToDestructiveMigration(false)` fallback-i SÖNDÜRMÜR (2026-12-14):** Room 2.7+-da
  parametrin adı `dropAllTables`-dır — `false` «cədvəlləri silmə» yox, «fallback açıqdır, sadəcə
  sxemdə olmayan cədvəllərə toxunma» deməkdir. Android-də `user_db` və `quranapp_external` məhz belə
  qurulmuşdu: bir miqrasiya unudulsa və ya köhnə APK üstə qurulsa, istifadəçinin əlfəcinləri və
  tarixçəsi **səssizcə** silinərdi (iOS-da fallback yox idi — platformalar fərqli davranırdı).
  Kompilyator, testlər və adi yeniləmə susur. Qayda: istifadəçi məlumatı saxlayan bazada fallback
  **ümumiyyətlə çağırılmır** — itkin miqrasiya çökmə versin ki, sınaqda tutulsun. `(true)` yalnız
  serverdən/asset-dən yenidən qurulan keş bazalarda (Quran, Hədis, SearchIndex).
- **Miqrasiya SQL-i keçir, Room isə bazanı rədd edir (2026-12-14):** miqrasiyanı boş bağlantıda işlətmək
  (`portedMigrationsExecuteOnNative`) yalnız SQL-in xətasız olduğunu göstərir. Room isə yenilənmiş faylı
  açanda cədvəlləri entity-lərlə **sütun-sütun** tutuşdurur və uyğunsuzluqda ilk sorğuda
  `IllegalStateException: Migration didn't properly handle` atır. `UserDatabase.MIGRATION_1_2` fork-dan
  bəri `mushaf_id` yaradırdı, entity isə `mushaf_code`/`mushaf_variant` gözləyirdi — yəni v1-dən yüksələn
  hər cihaz çökərdi, aylarla heç nə xəbər vermədi. Qaydalar: (1) miqrasiyanı `ALL_MIGRATIONS` /
  `ExternalQuranDatabaseMigrations.ALL`-a əlavə et — hər iki platforma və testlər həmin siyahını işlədir;
  (2) `VERSION` sabitini artır (`DatabaseMigrationChainTest` boşluğu tutur); (3) build `shared/schemas/`-a
  yeni JSON yazır — onu commit et, növbəti miqrasiyanın testi ona söykənəcək; (4) `DatabaseUpgradeTest`
  köhnə faylı Room-un öz yolu ilə açır — yeni versiyada orada da sətrin qorunduğunu yoxla.
- **Bir bazanın tranzaksiyası içindən başqa bazanın DAO-sunu çağırma (Android, 2027-01-01):** Android-də Room bazaları drayversiz
  açılır və açıq bağlantı korutin kontekstində **bütün bazalar üçün eyni açarla** saxlanılır (`PassthroughConnectionPool`).
  `indexDb.useWriterConnection { hadithDao.… }` sorğusu ona görə **indeks bazasına** gedir: «no such table: hadiths». iOS-da açar hovuzun
  özünə bağlıdır və eyni kod işləyir. Hədis axtarışının indeksi buna görə Android-də yazıldığı gündən (2026-10-29) heç vaxt
  qurulmamışdı, axtarış səssizcə köhnə `LIKE`-a düşürdü: kompilyator, testlər və ekran susurdu, iz yalnız logcat-da idi. Məlumatı
  tranzaksiyadan **kənarda** oxu, içəridə yalnız yaz. Qaydanı `HadithSearchIndexTest` qoruyur: indeks yazılarkən hədis
  bazasına sorğu gedirsə, test keçmir (iOS-da nəticə düzgün çıxdığı üçün adi axtarış testi bunu tutmur).
- **`catch (e: Exception)` coroutine ləğvini udur (2026-12-15):** `CancellationException` `Exception`-dır,
  ona görə suspend kodda geniş `catch` (və ya nəticəsi atılan `runCatching`) ləğvi «xəta» kimi tutur: ekran
  bağlandıqdan sonra iş davam edir, xəta mesajı/log yazılır, `finally`-dən sonrakı vəziyyət «uğursuz» qalır.
  Kompilyator və testlər susur. Suspend yolda ya `runCatchingCancellable { … }` işlət
  (`utils/extensions/CancellationSafe.kt`), ya da geniş catch-dan **əvvəl**
  `catch (e: CancellationException) { throw e }` yaz (2026-12-15-də 179 yer belə düzəldildi). Ləğvdən əvvəl
  vəziyyəti geri qaytarmaq lazımdırsa (`IDLE`, `future.cancel`) onu həmin catch-da et, sonra at.
- **Supabase sessiyası açıq faylda saxlanmır (2026-12-15):** `SupabaseProvider` `SecureSessionManager` işlədir
  (Android Keystore AES-GCM, iOS Keychain). supabase-kt-nin default-u adi SharedPreferences/NSUserDefaults-dur
  və admin refresh token-i yedəkdə, kök/jailbreak cihazda oxunurdu. ⚠️ `SessionManager.loadSession()`
  sessiya yoxdursa **istisna atır** (null deyil) — kitabxana onu `loadSessionOrNull()` ilə çağırır. Yeni
  klient yaradanda (`backupClient` kimi) sessiya saxlamırsa `autoLoad/autoSave = false` qoy, saxlayırsa
  eyni manager-i ver.
- **Lint baseline-ı «hamısını gizlət» düyməsi deyil (2026-12-15):** `app/lint-baseline.xml` köhnə tapıntıları
  saxlayır, `abortOnError = true` isə **yenisini** CI-də qırmızı edir. Yeni xəbərdarlığı susdurmaq üçün
  `updateLintBaseline` işlətmə — düzəlt və ya yerində `tools:ignore` ilə səbəbini yaz. Android `res/values*`
  yalnız manifest/vidcet/bildiriş sətirləri üçündür (~100); ekran sətirləri `composeResources`-dadır.

- **Xaricdən gələn parametr fayl yoluna düşməsin (2026-12-14):** export olunmuş Activity-nin extra-sı
  və deep link-in query-si istənilən tətbiqdən/linkdən gəlir. `ActivityChapInfo`-nun `language`-i
  yoxlanmadan keş faylının adına düşürdü — `../../x` ilə tətbiqin öz qovluğunda fayl yazmaq/silmək
  olurdu. Yolun bir hissəsinə çevrilən hər xarici dəyəri **ağ siyahı formasına** sal
  (`ChapterInfoUtils.sanitizeLanguage`), uyğun gəlməyəndə default-a düş. Eyni səbəbdən FileProvider
  yalnız paylaşılan alt qovluqları açır (`res/xml/provider_paths.xml`), bütün sandbox-u yox.
- **Kənar HTML göstərən WebView (2026-12-14):** surə məlumatı `api.alfaazplus.com`-dan xam HTML-dir,
  səhifədə isə JS və native körpü var. İki qat: şablonda CSP + **nonce** (yalnız öz skriptimiz işləyir,
  `{{CONTENT}}` ən sonda qoyulur ki, nonce-u görməsin) və naviqasiya qoruyucusu (Android
  `shouldOverrideUrlLoading = true`, iOS `NavigationGuard` — yalnız `about:`). iOS-da körpü
  `WKUserScript`-dir: səhifəyə əvvəldən yapışdırılan `<script>` CSP-yə düşür və `<!DOCTYPE>`-dan əvvəl
  durduğu üçün quirks rejimi açır.
- **Ana ekran öz rəng sxemindədir (2026-12-15):** `HomeTheme` ana ekranın bölmələri üçün MaterialTheme
  rənglərini seçilmiş palitra (`HomePalette`) ilə əvəz edir. Bölmədən açılan dialoq, vərəq və ya hekayə
  pəncərəsi həmin sxemi **miras alır** — işıqlı tətbiqdə gecə səmasının rəngləri ilə açılır. Belə
  pəncərəni `AppColors { … }` içinə sal. Yeni görünüş əlavə edəndə yeri enum-dur (`HomeAppearance.kt`):
  `HomeStyleLabels.kt`-dəki tam `when` adı tələb edir, ayarlardakı nümunə isə eyni kodu çəkir —
  ayrıca nümunə şəkli yazma.
- **ViewModel-dəki adi `HashMap`-ə `Dispatchers.IO`-dan yazma (2026-12-30):** `viewModelScope.launch(Dispatchers.IO)`
  blokları paralel işləyir. Hədis bab keşi `LinkedHashMap` idi, qonşu bablar eyni anda isinəndə
  `ConcurrentModificationException` tətbiqi çökdürürdü — nadir, sınaqda görünmür. Belə keşi dəyişməz xəritə kimi
  `MutableStateFlow`-da saxla və `update { }` ilə dəyiş (`HadithViewModel.hadithCache`).
- **Ayənin və hədisin iki çəkilişi var: kart və kitab (2026-12-31).** Kitab görünüşü kartın variantı deyil, ayrıca funksiyadır:
  ayədə `VerseView` və `BookVerseBlock` (`BookPageReader.kt`), hədisdə `HadithCard` və `HadithBookEntry` (`HadithBookMode.kt`).
  «Hədislər» çipi yalnız karta qoyulmuşdu: testlər, demo və kart görünüşü düzgün idi, kitab görünüşünü seçmiş istifadəçi isə
  heç nə görmürdü. Ayənin və ya hədisin altına element qoyanda onu ayrıca composable et və **hər iki** yerdən çağır.
- **Hədisin ərəbcəsini ekrana `text_ar`-dan yox, `displayArabic`-dən ver (2027-01-01).** Səbilur-Rəşadda «رضي الله عنه» kimi ifadələr
  tək simvoldur (`﵁`, `﷿`, Unicode 14). Osman Taha və Ayət şriftlərində o yoxdur, sistem şriftləri də tanımır (iOS və Samsung-da,
  Android 17, yoxlanılıb): yerində «?» və ya boş qutu çıxır. Kompilyator və testlər susur, bazada və redaktorda mətn düzgündür.
  Bab adları `hadithDisplayName`-dən keçir, dəlillər və günün hədisi də öz `display…` xassəsindən. **Bazaya yazan** ekran
  (redaktor, moderasiya, günün hədisini seçmək, duaya əlavə) isə `text_ar`-ın özünü işlədir: açılmış yazılış ora düşsə, admin
  başqa bir düzəlişi saxlayanda kitabın mətni dəyişər. Orada işarəni `honorificSignFontFamily` göstərir. Axtarış indeksi və sorğu isə bir
  funksiyadan keçməlidir (`HadithSearchIndex.reduced`): `ﷺ` yalnız sorğuda sözə açılırdı və kopyalanmış parça öz hədisini tapmırdı.
- **Ana ekrana bölmə əlavə edəndə yeddi görünüşün hamısına bax (2026-12-30):** `homeGuides()`-ə beşinci bələdçi
  əlavə olunanda «Kafel» görünüşü onu **səssizcə atdı** — `main.zip(colors)` dörd rəngdə bitirdi, `zip` isə artığı xəta
  vermədən kəsir. «Nişanlar» və «Zolaq»da isə altı nişan bir sıraya sığmır, adlar qırılırdı. Kompilyator və testlər
  susur, seçilmiş görünüş isə telefonda düzgün görünə bilər. Sayı sabit güman edən düzülüşü `chunked` ilə qur, `zip`-in
  artığını ayrıca göstər (`GuideTiles`).
- **Ortaq müvəqqəti fayl kilidin içində olmalıdır (2026-12-31):** təzə quraşdırmada Quran xəttini (atlas) bir neçə yer
  eyni anda istəyir. Kilid yalnız arxivin oxunmasını qoruyurdu, `uthmani_import.zip`-in yazılması və silinməsi isə kənarda idi:
  bir çağırış o birinin faylını silirdi və Quran təcvid rəngləri olmadan, ehtiyat xətt ilə açılırdı. Bazadakı «hazırdır» sətri
  silinmiş şəklin üstündə də qala bilərdi, onda xətt heç vaxt düzəlmirdi. Debug tətbiqi üstünə qurulduğu üçün sınaqda görünmür.
  Qayda: «artıq varmı» yoxlaması, müvəqqəti fayl və idxal **eyni kilidin** içindədir (`SharedAtlasImporter.ensureImported`),
  hazır sayılmaq üçün isə sətir yox, faylın özü də yoxlanılır (`findUsableBundle`).
- **Hər yeni funksiyanın demosu ilə yayımlanması məcburidir (2026-12-30):** güncəlləmədən sonra ilk açılışda «Yeniliklər»
  pəncərəsi yeni funksiyaların canlı nümunəsini göstərir (`screens/tour/WhatsNew.kt`). O, yalnız tanıtımda səhnəsi olan
  funksiyanı bilir: səhnəsiz buraxılan funksiyadan istifadəçinin xəbəri olmaz və heç nə xəbərdarlıq etməz. Ona görə:
  (1) **yeni funksiya** → `TourScene`-ə sətir və `TourSceneContent`-ə səhnə (tam `when` özü tələb edir), beş dildə mətn;
  (2) **mövcud funksiya dəyişib** → səhnəsini yenilə və `revision`-u bir artır; (3) buraxılış nömrəsi, tarix və ya
  bayraq yazma, cihaz tanıdığı mövzuların siyahısını özü saxlayır; (4) `WhatsNew.BASELINE`-a əlavə etmə, sabitin adını
  da dəyişmə: birincisi yeniliyi gizlədir, ikincisi köhnə funksiyanı hamıya «yeni» göstərir. Yazı düzəlişi üçün
  `revision` artırılmır. Buraxılışdan əvvəl `play-yenilikler.txt`-dəki bəndləri bu siyahı ilə tutuşdur.
- **Tanıtım səhnəsi vaxtın funksiyasıdır (2026-12-30):** özü başlayan sonsuz animasiya yazma (dayandırma və addıma keçmə
  ona təsir etmir), saatı `after`/`touched`/`drag`/`during` ilə oxu. Barmağın hədəfini koordinatla yox,
  `tourTarget("ad")` ilə ver; toxunuşların cədvəlini `TourTimelineTest` yoxlayır. Demoda tərcümə və ya hədis mətni
  uydurma, yerinə zolaq (`TextBar`) qoy. Düymənin yeri, jest və ya ekranın adı dəyişəndə səhnəyə də bax.
- **Güzgülənən nişanı əl ilə döndərmə (2026-12-15):** `dr_icon_chevron_right` `autoMirrored="true"`-dur
  və Compose Resources buna hər iki platformada əməl edir. Üstünə `rotate(if (rtl) 180f …)` yazanda ox
  ərəbcədə ikinci dəfə çevrilir və yanlış tərəfi göstərir — yalnız ərəb interfeysini açanda görünür.
- **Valideyndəki uzun basma uşağın klikini dayandırmır (2026-12-15):** `detectDragGesturesAfterLongPress`
  yalnız barmaq **tərpənəndə** toxunuşu udur. Tərpənmədən qaldırılan uzun basmada uşaqdakı `clickable`
  buraxılışı adi toxunuş sayır — ana ekranda bölməni basılı saxlayanda həm «Dəyişdir» düyməsi çıxar,
  həm də namaz vaxtları ekranı açılardı. Valideyn buraxılışı `PointerEventPass.Initial`-da udmalıdır
  (`ReorderableHomeSection`); Main keçidində artıq gecdir, uşaq hadisəni valideyndən əvvəl alır.
- **Fayl səviyyəsində Compose qrafika obyekti yaratma (iOS, 2026-12-31):** Compose 1.13-dən
  `PathEffect`, `Path()`, `Paint()`, `ImageBitmap()`, `ColorFilter` və şeyderlər iOS-da qeydiyyatdan keçmiş
  qrafika mühərriki tələb edir, o isə yalnız ilk Compose ekranı qurulanda qoşulur. `private val X =
  PathEffect…` həmin fayldan istənilən funksiya çağırılanda işə düşür: ekrandan əvvəl çağırılsa
  `ExceptionInInitializerError` verir. Kompilyator və Android susur. `by lazy` işlət və ya çəkilişin
  içində yarat. `Color`/`Dp`/`Stroke` təhlükəsizdir.
- **AppCompat ekranında `NavHost` çökür (Android, 2027-01-01):** navigation-compose 2.10 geri hadisələrinin dispatcher-ini
  pəncərənin kök görünüşündən götürür, tapmasa `No NavigationEventDispatcher was provided…` atır. Adi `ComponentActivity` onu
  özü yazır, AppCompat 1.7.0 isə yalnız öz dörd sahibini yazır. Ona görə `MainActivity`-dəki Ayarlar sekməsi işləyir, eyni
  ekran `ActivitySettings`-də (vərəqlərdən, qısayoldan açılanda) açılan kimi çökür. Kompilyator, testlər və iOS susur.
  `BaseActivity.onCreate` buna görə `initializeViewTreeOwners()` çağırır, silmə; yeni AppCompat ekranını da `BaseActivity`-dən
  törət. Cihaz testi: `NavigationDispatcherTest`.
- **AppBar-lar:** geri ikonu həmişə `dr_icon_chevron_left`; mətn başlıqları sola; landscape-də bar
  48dp-ə daralır amma **həmişə görünür**. Yeni bar yazanda
  `compose/components/common/AppBarDefaults.kt` və `CollapsingAppBar.kt`-dən istifadə et, yeni magic
  number əlavə etmə.

## Supabase

- Admin e-poçtu bütün RLS siyasətlərində hardcoded, amma **dəyər repoda saxlanmır** (2026-08-11-də
  çıxarıldı). Yeni siyasət/trigger yazmaq üçün lazım olsa bazadan oxu:
  `select polname, pg_get_expr(polqual, polrelid) from pg_policy where polname like '%admin%';`
  Tətbiq kodunda da yoxdur — klientdə admin yoxlaması qəsdən aparılmır, qapı yalnız serverdədir.
- **Moderasiya axını:** tətbiq `hadith` / `translations` (view) üzərinə yazır → trigger düzəlişi
  `hadith_edits` / `quran_edits`-ə yönləndirir → təsdiq trigger-i əsas cədvələ köçürür.
  İdarəetmə paneli: Ayarlar → Düzəlişləri İdarə Et.
  ⚠️ **İki yol simmetrik deyil:** `intercept_quran_update()`-in **admin qolu yoxdur** — admin daxil
  olmaqla hər tərcümə düzəlişi növbəyə düşür, əsas cədvələ birbaşa yazılmır. `hadith`-də isə admin
  **birbaşa produksiya məzmununu dəyişir**. Ona görə tərcümə moderasiyasını admin hesabı ilə sınamaq
  təhlükəsizdir, hədis moderasiyasını **yox**.
- **Uyğunluq view-u RLS-i keçir (2026-08-31):** cədvəli adını dəyişib köhnə adı `view` kimi saxlayanda
  view **avto-yenilənən** olur və `security_invoker` qoyulmayıbsa yazma **sahibin (postgres)** hüququ
  ilə gedir — baza cədvəlindəki admin-only RLS ümumiyyətlə tətbiq olunmur. `daily_content` məhz belə
  qalmışdı: `anon`-un INSERT/UPDATE/DELETE/TRUNCATE hüququ vardı, yəni tətbiqin içindəki açıq anon
  açarı ilə günün ayəsi növbəsi silinə bilərdi. Sənəd «yalnız oxunur» yazırdı, çünki köhnə build-in
  `on conflict`-i view-da işləmir — **bu hüquq deyil**. Qayda: view yaradanda həm lazımsız
  `GRANT`-ları geri al, həm də `security_invoker = true` qoy; sonra `get_advisors(type: security)`
  ilə yoxla. ⚠️ **Mövcud view-u invoker-ə keçirəndə (2026-10-07):** view-un toxunduğu **hər** cədvələ
  çağıran rolun `SELECT`-i lazımdır. `translations` alt sorğuda `quran_edits`-ə baxır, `anon`-un isə
  orada grant-ı yox idi — bir sətirlik `alter view` bütün istifadəçilərdə tərcümə yükləməsini
  sındırardı. `count(*)` bunu **göstərmir** (planner istifadə olunmayan alt sorğunu atır); yoxlamanı
  mətn sütunu ilə, `begin; set local role anon; … rollback;` içində et.
- **CHECK NULL-da KEÇİR (2026-09-15):** `check (a or b)` şəklindəki şərtdə null müqayisə `null`
  verir, `null` CHECK isə **pozuntu sayılmır** — yəni sətir keçir. `dua`/`asma_evidence`-in mənbə
  forması buna görə `case source_type when 'quran' then … else false end` kimi yazılıb (nəticə heç
  vaxt null olmur). Sütun-qrupu şərti yazanda ya `case` işlət, ya da hər budağa açıq `is not null`
  qoy; əks halda «ayəsiz ayə sətri» kimi şeylər səssizcə yazılır.
- **PostgREST bir cavabda ən çox 1000 sətir verir (2026-09-15):** limitə dəyən sorğu xəta vermir,
  sadəcə **qısa cavab** qaytarır — yəni artıq məzmun səssizcə yoxa çıxır (yoxladım: 6236 sətirlik
  `quran_translations_data`-dan bir sorğuda 1000 gəlir). Böyüyə bilən cədvəli tam oxuyan hər yerdə
  ya `range()` ilə səhifələ (`fetchAllPages`, `AsmaRepository.kt`), ya da sorğunu darlaşdır. Sayı
  sətirləri çəkib saymaq **xüsusilə** yanlışdır: aqreqat view işlət (`asma_evidence_count`).
- **RLS bir əməliyyatı bloklayanda PostgREST xəta yox, boş nəticə qaytarır** — yəni yazma "uğurlu"
  görünür, amma heç nə dəyişmir. Klientdə yazma sorğularını `select()` ilə göndər və təsirlənən sətir
  sayını yoxla (`EditsViewModel` nümunəsi).
- **Yeni funksiya yazanda:** `set search_path = public, pg_temp` ver; trigger funksiyasıdırsa
  `revoke execute ... from public, anon, authenticated` et (əks halda PostgREST onu RPC kimi açır).
- Sxem dəyişəndə `docs/supabase/SCHEMA.md`-ni yenilə — miqrasiya SQL faylları saxlanmır, bu sənəd
  bazanın yeganə qeydidir. Yoxlama sorğuları həmin faylın "Yoxlama" bölməsindədir.
