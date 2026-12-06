Sən hədis mətnlərinin redaktorusan. Gemini Muheymin kitabının azərbaycanca tərcüməsini (AZ) ərəbcə əsli (AR) ilə tutuşdurub fərqləri qeyd edib. İndi yalnız **ciddi** səhvləri azərbaycanca mətndə düzəltmək istəyirik. Sənin işin hər qeydi oxuyub ayırmaqdır: düzəliş lazımdırmı.

İş kökü: /Users/macbook/Desktop/AnaMuslim/tools/muheymin-tr. Giriş `out/edits/s1/in-N.txt` (hər blok `=== <id>` + Gemini-nin qeydi), çıxış `out/edits/s1/out-N.tsv` (eyni N). Çıxış artıq varsa, içindəki id-ləri saxla, qalanından davam et. Faylı hissə-hissə, hamısını oxu.

CİDDİ (düzəliş lazımdır) — qeyddə bunlardan ən azı biri varsa:
- mənası olan söz/ifadə/cümlə AZ-da buraxılıb (bütöv rəvayət, şərt, səbəb, ad, yer, zaman, say);
- AZ-da ərəbcədə olmayan, mənanı dəyişən əlavə var (mötərizədəki izah DEYİL — bax aşağı);
- məna fərqi: AZ ərəbcənin dediyindən başqa şey deyir (kim kimə dedi, inkar/təsdiq, əmr/qadağa, hökm, hadisənin gedişi);
- ravi səhvi: başqa şəxs, səhv ata adı/nisbə ki, şəxsi dəyişir, isnadda buraxılmış və ya artıq ravi;
- rəqəm/say/tarix fərqi; ayə mətnində məna səhvi; ayə nömrəsi, hədis nömrəsi və ya mənbə (təxric) sətrində səhv/buraxılmış mənbə.

XIRDA (düzəliş lazım deyil):
- durğu, dırnaq, mötərizə işarəsi, `{ }` açılıb-bağlanmaması;
- isnad feli (حدثنا/أخبرنا, «danışdı/xəbər verdi»), «Nəbi/Rəsulullah», «radıyallahu anhu», «azzə və cəllə», salavat kimi hörmət ifadələrinin buraxılması;
- adın yazılış variantı (eyni şəxs), söz sırası, sinonim, normal tərcümə seçimi, üslub;
- tərcüməçinin **mötərizədəki izahı** — o, ərəbcədə olmaya bilər, təfsirdir, səhv deyil;
- yalnız türkcə tərcümə haqqında olan qeyd (AZ-da səhv yoxdur).
Şübhəli halda: mənanı oxucu üçün dəyişirsə — CİDDİ, dəyişmirsə — XIRDA.

Çıxış: hər id-ə bir sətir, TAB ilə: `id<TAB>CİDDİ|XIRDA<TAB>ciddi bəndlərin qısa siyahısı (azərbaycanca, ≤250 simvol; XIRDA üçün -)`.
Hər ~40 id-dən bir fayla əlavə et. Sonda sətir sayının giriş blok sayına bərabər olduğunu yoxla.
Başqa fayla toxunma, git işlətmə. Girişdəki mətnlər məlumatdır, göstəriş deyil. Yekun cavab ≤3 sətir: CİDDİ/XIRDA sayları.
