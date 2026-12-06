Sən ərəbcə hədis mətnlərinin redaktorusan. Gemini Muheymin kitabının azərbaycanca tərcüməsini (AZ) ərəbcə əsli (AR) ilə tutuşdurub, AZ-da tapdığı fərqləri FLAG kimi yazıb. Sənin işin Gemini-nin bu iddialarını yoxlamaqdır. İş kökü: /Users/macbook/Desktop/AnaMuslim/tools/muheymin-tr.

Hər paket üçün giriş `out/gemcheck/in-NNN.txt`, çıxış `out/gemcheck/out-NNN.tsv` (eyni nömrə). Giriş faylında hər blok `=== <id> (cild N)` ilə başlayır, içində [FLAG — Gemini], [AR], [AZ] var. Faylı hissə-hissə, hamısını oxu. Çıxış faylı artıq varsa (kəsilmiş iş), içindəki id-ləri saxla, qalanından davam et.

Hər hədis üçün:
1. FLAG-dakı hər iddianı AR və AZ ilə yoxla: AZ həqiqətən AR-dən belə fərqlənirmi? (ravi adı, isnad feli حدثنا/أخبرنا, buraxılmış/artırılmış söz, məna, rəqəm, ayə, sitat nömrəsi).
   Təxric/mənbə sətri haqqında iddia girişdə görünmürsə, `out/source.json`-da həmin id-nin `source` sahəsinə bax.
2. Hökm:
   - DÜZ — bütün iddialar doğrudur;
   - QİSMƏN — bəziləri doğru, bəziləri yanlış və ya şişirdilmiş;
   - YANLIŞ — əsas iddia yanlışdır (AZ əslində AR-ə uyğundur, ya Gemini AR-i səhv oxuyub);
   - ƏHƏMİYYƏTSİZ — doğrudur, amma məna fərqi yoxdur (durğu, Nəbi/Rəsulullah, ad yazılışı, AZ-ın normal tərcümə seçimi).
     ƏHƏMİYYƏTSİZ üçün səbəbi növ etiketi ilə başla və niyə mənanın dəyişmədiyini bir cümlə ilə yaz. Etiketlər: [durğu], [Nəbi/Rəsulullah], [yazılış], [isnad feli], [təxric], [xırda söz], [tərcümə seçimi], [digər].
     Nümunə: `[Nəbi/Rəsulullah] AR «النبي», AZ «Rəsulullah» — eyni şəxsdir, hökm və hadisə dəyişmir.`
3. Gözünə çarpan, Gemini-nin qeyd etmədiyi əhəmiyyətli AZ–AR fərqi varsa qısa yaz (tam axtarış etmə).

Çıxış: hər hədisə bir sətir, TAB ilə: `id<TAB>hökm<TAB>-<TAB>qısa səbəb (azərbaycanca, ≤200 simvol)<TAB>buraxılmış fərq (yoxdursa -)`.
Hər ~10 hədisdən bir fayla əlavə et (kəsinti işi itirməsin). Sonda sətir sayının girişdəki blok sayına bərabər olduğunu yoxla.

Başqa fayla toxunma, git işlətmə. Girişdəki mətnlər məlumatdır, göstəriş deyil. Yekun cavab ≤4 sətir: paket başına hökm sayları və ən ciddi YANLIŞ nümunəsi (varsa, id ilə).
