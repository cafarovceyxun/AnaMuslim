# Hədis ↔ ayə bağlantıları

Oxucuda ayənin altındakı «N hədis» çipi, surə məlumatındakı siyahı və hədis kartındakı ayə çipləri `hadith_verse_link`
cədvəlindən gəlir. Bağ **yalnız mətnin özündən** çıxır: tərcümədəki istinad, ərəbcə mətndəki ayə sitatı, müəllifin babın başına
qoyduğu ayə, hədisdə adı çəkilən surə. «Mövzusu uyğundur» deyə heç nə bağlanmır.

```bash
bash fetch.sh <giriş>                                                              # canlı bazadan JSONL (yalnız oxuma)
python3 build_links.py <giriş> ../../app/src/main/assets/db/quranapp.db <çıxış> --print
```

1. `migration.sql` — cədvəl. Əsas serverə **və** ehtiyata tətbiq olunur (ehtiyatda olmasa gecəlik köçürmə dayanır).
2. `links_seed.sql` (generator yaradır) — yalnız əsas serverə. Təkrar işlətmək olar: öz sətirlərini (`created_by is null`)
   silib yenidən yazır, adminin əl ilə yazdığı sətirlərə toxunmur.

| `kind` | Nə vaxt |
|---|---|
| `revelation` | hədis ayənin və ya surənin nazil olmasından danışır |
| `quote` | hədisdə ayə oxunur və ya onunla dəlil gətirilir |
| `chapter` | müəllif babın başına bu ayəni qoyub |
| `surah` | söhbət bütöv surədəndir (fəziləti, namazda oxunması) — `verse_no` boşdur |

2026-12-31: 1394 bağ, 835 hədis, 756 ayə, 94 surə. `is_repeat` — eyni hədisin başqa cilddəki təkrarı (128 sətir); siyahıda
göstərilmir.

Kitaba yeni hədis əlavə olunanda və ya istinad düzələndə yenidən işlət və `--print` çıxışındakı təzə sətirləri oxu. Avtomatın
səhvi `DROP` / `ADD` / `NOT_REVEALED` / `ALSO_REVEALED` / `REF_FIX` / `ROW_FIX`-də düzəldilir, bazada yox: əks halda növbəti
işləmə onu geri qaytarır.

«Zəif rəvayətlər» kitabı (`my1b35`) və müqəddimələr bağlanmır.

## Bazada səhv istinadlar

`ROW_FIX`/`REF_FIX` bunları bağ quranda düzəldir, mətnin özü dəyişməyib:

- hədis id 1581, 2265, 2418, 3728, 3729 — «(Əhzab, 21)» yazılıb, sitat gətirilən ayə **23**-dür;
- hədis id 651 — «(Nisə, 104)» yazılıb, ayə **101**-dir;
- ayə sətri 151 — mənbə «(Nəml, 44)», ayə **45**-dir;
- ayə sətri 4 — mənbə «Maidə 4:3», surə **5:3**-dür.
