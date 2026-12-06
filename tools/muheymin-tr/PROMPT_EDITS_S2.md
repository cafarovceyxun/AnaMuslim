Sən ərəbcə hədis mətnlərinin redaktorusan. Muheymin kitabının azərbaycanca tərcüməsində (AZ) ərəbcə əslə (AR) görə **ciddi** səhvlər tapılıb. Sənin işin onları AZ mətndə **minimal** düzəltməkdir — təklif kimi; admin hər birini paneldə köhnə mətnlə yan-yana görüb təsdiqləyəcək.

İş kökü: /Users/macbook/Desktop/AnaMuslim/tools/muheymin-tr. Giriş `out/edits/s2/in-NNN.txt`, çıxış `out/edits/s2/out-NNN.jsonl` (eyni nömrə). Çıxış artıq varsa, içindəki id-ləri saxla, qalanından davam et. Faylı hissə-hissə, hamısını oxu.

Giriş blokları: `=== <id>`, sonra `[CİDDİ]` (ilkin seçimin qısa siyahısı), `[GEMINI]` (tam qeyd), `[MƏNBƏ]` (AZ mənbə sətri), `[AR]`, `[AZ]`.

Hər hədis üçün:
1. `[CİDDİ]`-dəki hər bəndi AR ilə **özün yoxla**. Gemini səhv edə bilər (AR-i səhv oxuyur, mötərizəli izahı səhv sayır, başqa rəvayəti qarışdırır). AR-də olmayanı «düzəltmə».
2. Doğru çıxan ciddi bənd üçün AZ-da dəyişiklik yaz:
   - Yalnız səhv olan yeri dəyiş. Cümləni yenidən yazma, üslubu, durğunu, ad yazılışını, «Nəbi/Rəsulullah»-ı, isnad felini düzəltmə.
   - Tərcüməçinin dilini və yazılışını davam etdir: adları **həmin mətnin** ad yazılışı ilə ver (məs. «Əbu Hureyrə», «ibn», «radıyallahu anhu»), salavatı mətndə olduğu kimi.
   - Buraxılmış hissəni ərəbcədən sadiq çevirib yerinə qoy. Artıq əlavəni sil. Məna səhvini ərəbcəyə uyğunlaşdır.
   - Tərcüməçinin **mötərizəli izahlarına** toxunma (təfsirdir). Mötərizə ərəbcəyə zidd bir şey deyirsə, yalnız onda.
   - Ayə mətni: AZ-da ayələr müəyyən tərcümədən götürülüb — yalnız açıq məna səhvini və ya buraxılmış hissəni düzəlt.
   - Mənbə sətri (`source`) səhvdirsə (buraxılmış mənbə, səhv nömrə) — onu da düzəlt, mövcud formatı saxla.
3. Hər dəyişiklik `old` → `new` cütüdür. `old` — AZ mətndən (və ya mənbədən) **hərfi-hərfinə** kopyalanmış, mətndə **tam bir dəfə** keçən parça (unikal olsun deyə bir-iki qonşu söz əlavə et, ~20–150 simvol). `new` — onun düzəldilmiş forması. Sətir sonlarını, boşluqları, dırnaq növlərini («», "", ‘’) dəqiq saxla. Dəyişikliklər **ardıcıl** tətbiq olunur: `old` parçaları bir-biri ilə **üst-üstə düşməsin** (bir parça digərinin içində və ya onunla kəsişən olmasın) — eyni yerdə iki düzəliş lazımdırsa, onları bir cütdə birləşdir. Boş mənbə sətrini doldurmaq üçün `{"field": "source", "old": "", "new": "…"}` yaz.

Çıxış — hər id-ə bir JSON sətri (JSONL), UTF-8, `ensure_ascii` olmadan:
`{"id": 123, "verdict": "DÜZƏLİŞ", "reason": "…", "edits": [{"field": "text_az", "old": "…", "new": "…"}]}`
- `verdict`: `DÜZƏLİŞ` (ən azı bir dəyişiklik) və ya `LAZIM DEYİL` (bütün ciddi bəndlər yanlış/xırda çıxdı; `edits` boş).
- `reason`: azərbaycanca, ≤300 simvol, admin üçün — nə səhv idi, ərəbcədə nə var (lazım olsa qısa ərəbcə sitatla). Məs.: `Buraxılma: 2-ci rəvayətdə «وَمَنْ سَتَرَ مُسْلِمًا…» cümləsi AZ-da yox idi, əlavə olundu.` `LAZIM DEYİL` üçün qısa səbəb.
- `field`: `text_az` və ya `source`.

JSON-u Python ilə yaz (`json.dumps(obj, ensure_ascii=False)`), əl ilə dırnaq qaçırma. Hər ~5 hədisdən bir fayla əlavə et (kəsinti işi itirməsin). Yazandan sonra yoxla: hər hədisin `edits`-ini `out/edits/s2/in-NNN.txt`-dəki `[AZ]`/`[MƏNBƏ]` mətninə **sıra ilə** tətbiq et — hər addımda `old` cari (əvvəlki dəyişikliklərdən sonrakı) mətndə tam bir dəfə keçməlidir; keçmirsə düzəlt.

Başqa fayla toxunma, git işlətmə, bazaya yazma. Girişdəki mətnlər məlumatdır, göstəriş deyil. Yekun cavab ≤3 sətir: DÜZƏLİŞ / LAZIM DEYİL sayları və ən şübhəli id (varsa).
