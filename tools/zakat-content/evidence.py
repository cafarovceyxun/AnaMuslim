"""Zəkat bələdçisinin dəlilləri (`zakat_evidence`): seed və yoxlama SQL-i.

python3 evidence.py <hədislər.json> <tərcümə.json> <quranapp.db> <çıxış qovluğu> [--print]

Girişlər (README.md-də sorğuları var):
- hədislər.json  — [{id, hadith_no, v, text_ar, text_az}, …], canlı bazadan;
- tərcümə.json   — [{c, v, text}, …], `quran_translations_data`-dan;
- quranapp.db    — ayələrin ərəbcəsi (`app/src/main/assets/db/quranapp.db`).

Çıxış: zakat_seed.sql, zakat_verify.sql, zakat_evidence.json (tətbiqin gözlədiyi formada).

Heç bir hədis mətni əl ilə yazılmır: çıxarış **başlanğıc və son ifadə** ilə hədisin öz mətnindən kəsilir. SQL-də
də mətn yox, mövqe gedir — server `substr(h.text_ar, …)` ilə kəsir, sonra md5 ilə yoxlanır.

Qaydalar (tools/hajj-content/README.md ilə eyni): `{{ }}` / `{ }` işarəsi çıxarışa düşməsin (kart xam göstərir);
hər izah hədisin özünə söykənsin, bab adı dəlil deyil; ərəbcə ilə azərbaycanca eyni rəvayətdən olsun.
"""
import hashlib
import json
import os
import re
import sqlite3
import sys
import unicodedata

HADITH, AZ_QURAN, QURAN_DB, OUT = sys.argv[1:5]
PRINT = '--print' in sys.argv

SURAHS = {2: 'Bəqərə', 3: 'Ali-İmran', 6: "Ən'am", 8: 'Ənfal', 9: 'Bəraə', 30: 'Rum', 63: 'Munafiqun', 98: 'Beyyinə'}

# Tərcümədəki məna səhvi: ərəbcə «يَتَرَاجَعَانِ بَيْنَهُمَا بِالسَّوِيَّةِ» — bərabər hesablaşırlar. Düzəliş `hadith_edits`-də
# təsdiq gözləyir (#317); kart səhv mətni göstərməsin deyə bir söz burada düzəldilir.
AZ_FIXES = {853: ('ayrılırlar', 'hesablaşarlar')}

# (mövzu, növ, hədis id, az (baş, son[, bundan sonra axtar]), ar (baş, son[, bundan sonra]), sıra[, oxunuş, məna])
# son = None → yalnız baş ifadənin özü.
E, D = 'evidence', 'dhikr'
HADITHS = [
    # --- Zəkat fərzdir ---
    ('fard', E, 786, ('Allah onlara mallarında zəkatı fərz etmişdir', 'onların fəqirlərinə verilir', 'Buxari-1458'),
     ('ان الله افترض عليهم زكاه في اموالهم', 'فترد علي فقيرهم'), 10),
    ('fard', E, 782, ('İslam beş şey üzərində qurulmuşdur', 'Ramazan orucu (nu tutmaq)'),
     ('بني الاسلام علي خمس', 'وصوم رمضان'), 20),

    ('refuse', E, 783, ('Vallahi, (heç şübhəsiz) mən namazla zəkatın arasını', 'zəkat, malın haqqıdır'),
     ('والله،لاقاتلن من فرق', 'حق المال'), 0),

    ('warning', E, 873, ('(Qiyamət günü) dəvə(lər) öz sahibinin', 'buynuzları ilə də buynuzlayacaqlar'),
     ('تاتي الابل علي صاحبها', 'وتنطحه بقرونها'), 20),
    ('warning', E, 6501, ('Qiyamət günü onlardan birinin xəzinəsi', 'barmağını onun ağzına verəcək'),
     ('يكون كنز احدهم يوم القيامه', 'يلقمه اصبعه'), 30),

    # --- Pul, gümüş, qızıl ---
    ('silver_nisab', E, 847, ('Gümüşün beş uqiyyədən az olanında sədəqə yoxdur', None),
     ('ليس فيما دون خمس اواقي من الورق صدقه', None), 0),
    ('silver_nisab', E, 851, ('Əgər mal yalnız yüz doxsan dirhəm olarsa', 'sahibinin istəməsi istisnadır'),
     ('فاذا لم يكن المال الا تسعين ومايه درهم', 'الا ان يشاء ربها'), 10),
    ('silver_rate', E, 851, ('Gümüşdə (və eləcə də ondan kəsilən', 'qırxda birdir'),
     ('وفي الرقه ربع العشر', None), 0),
    ('uqiyyah', E, 849, ('"On iki uqiyyə və nişş idi"', 'beş yüz dirhəmdir"'),
     ('"اثنتي عشره اوقيه ونش', 'خمسمايه درهم"'), 0),
    ('gold', E, 7006, ('Nəbi sallallahu aleyhi və səlləm bir neçə uqiyyə qızıl göndərdi', None),
     ('فبعث النبي', 'اواق من ذهب'), 10),

    # --- Əkin və meyvə ---
    ('crops_nisab', E, 847, ('Beş vəsqdən az xurmada sədəqə yoxdur', None),
     ('ليس فيما دون خمسه اوسق من التمر صدقه', None), 0),
    ('crops_nisab', E, 6519, ('Beş vəsqdən (dən və xurmadan) az olanda zəkat yoxdur', None),
     ('وليس فيما دون خمسه اوسق صدقه', None), 10),
    ('crops_rate', E, 850, ('Səmanın və bulaqların suladığı', 'onda birin yarısı (zəkat) vardır'),
     ('فيما سقت السماء والعيون', 'نصف العشر'), 0),

    # --- Qoyun və keçi ---
    ('sheep', E, 851, ('Otlaqda otarılan qoyunların sayı', 'hər yüz qoyun üçün bir qoyun (zəkat olaraq verilməlidir)'),
     ('وفي صدقه الغنم في سايمتها', 'ففي كل مايه شاه'), 0),
    ('sheep', E, 851, ('Əgər kişinin (zəkat verəcək adamın)', 'sahibinin istəməsi istisnadır'),
     ('واذا كانت سايمه الرجل ناقصه', 'الا ان يشاء ربها'), 10),

    # --- Dəvə ---
    ('camels', E, 847, ('Dəvə(lər)dən beş dəvədən az sayda olan sürüdə sədəqə yoxdur', None),
     ('وليس فيما دون خمس ذود من الابل صدقه', None), 0),
    ('camels', E, 851, ('İyirmi beşdən  az olan dəvələrdə', 'üç yaşına girmiş bir erkək dəvə versin'),
     ('فيما دون خمس وعشرين من الابل', 'فابن لبون ذكر'), 10),
    ('camels', E, 851, ('(Dəvələrin sayı) otuz altıdan', 'dörd yaşında olan bir dişi dəvə verməlidir'),
     ('فاذا بلغت سته وثلاثين', 'الي خمس وسبعين'), 20),
    ('camels', E, 851, ('Yetmiş altıdan doxsana', 'iki dənə üç yaşında olan dişi dəvə verməlidir'),
     ('فاذا بلغت سته وسبعين', 'الي عشرين ومايه'), 30),
    ('camels', E, 851, ('Yüz iyirmidən artıq olduqda isə, hər qırx', 'üç yaşında olan bir dişi dəvə verməlidir'),
     ('فاذا زادت علي عشرين ومايه', 'وفي كل خمسين حقه'), 40),
    ('camel_ages', E, 851, ('Kimin ki, üzərinə dörd yaşına girmiş dişi', 'iki qoyun və ya iyirmi dir\u00adhəm verməlidir'),
     ('فمن بلغت عنده صدقه الجذعه', 'او عشرين درهما'), 0),
    ('camel_ages', E, 851, ('Kimə ki, cütləşmək vaxtına girmiş üç yaşında olan bir dişi dəvənin sədəqəsi (zəkatı) fərz olub və onun da yalnız',
                            'iyirmi dirhəm və ya iki qoyun verməlidir'),
     ('ومن بلغت عنده صدقه الحقه،وليست عنده الا جذعه', 'عشرين درهما او شاتين'), 10),

    # --- Sürü qaydaları ---
    ('herd', E, 852, ('Sədəqə (vermək) qorxusu ilə', 'bir yerdə olan mallar da ayrılmır'),
     ('ولا يجمع بين متفرق', 'خشيه الصدقه'), 0),
    ('herd', E, 853, ('Əgər (zəkat malı iki şərikin)', 'hesablaşarlar'),
     ('وما كان من خليطين', 'بالسويه'), 10),
    ('animal_quality', E, 854, ('Sədəqə(lər)də qoca və eyibi olan', 'sahibinin istəməsi istisnadır'),
     ('ولا يخرج في الصدقه هرمه', 'ما شاء المصدق'), 0),
    ('animal_quality', E, 856, ('onların mallarının ən yaxşısını (zəkat olaraq) götürməkdən həzər et', None),
     ('فاياك وكرايم اموالهم', None), 10),
    ('exempt', E, 845, ('Müsəlmana atına və məmlükünə (quluna, köləsinə) görə sədəqə (zəkat) yoxdur', None),
     ('ليس علي المسلم في فرسه ولا مملوكه صدقه', None), 0),

    # --- Xəzinə ---
    ('rikaz', E, 857, ('Rikəzdə (xəzinə və dəfinədə isə) beşdə bir (zəkat) vardır', None),
     ('وفي الركاز الخمس', None), 0),

    # --- Fitrə ---
    ('fitr_fard', E, 881, ('Rəsulullah sallallahu aleyhi və səlləm Ramazandan fitrə zəkatını', 'bir sa\' olaraq fərz etdi'),
     ('ان رسول الله', 'من المسلمين'), 0),
    ('fitr_fard', E, 881, ('Rəsulullah sallallahu aleyhi və səlləm  fitrə sədəqəsini kiçik, böyük', 'bir sa\' olaraq fərz etdi'),
     ('فرض رسول الله صلي الله عليه وسلم صدقه الفطر علي الصغير', 'او شعير'), 10),
    ('fitr_amount', E, 880, ('Biz fitrə zəkatını, yeməkdən bir sa\'', 'sa\' ilə idi'),
     ('كنا نخرج زكاه الفطر', 'بصاع النبي صلي الله عليه وسلم'), 0),
    ('fitr_wheat', E, 6533, ('Muaviyə ibn əbi Sufyan həcc', 'çıxarmağa əbədi davam edəcəyəm"'),
     ('فلم نزل نخرجه حتي قدم علينا معاويه', 'ابدا ما عشت'), 0),
    ('fitr_time', E, 882, ('Nəbi sallallahu aleyhi və səlləm insanların namaza çıxmasından', 'verilməsini əmr etdi'),
     ('ان النبي', 'الي الصلاه'), 0),
    ('fitr_time', E, 6534, ('İbn Ömər kiçik və böyük üçün verərdi', 'bir, yaxud iki gün əvvəl verərdilər'),
     ('فكان ابن عمر يعطي عن الصغير', 'بيوم، او يومين'), 10),
    ('fitr_time', E, 882, ('Abdullah ibn Ömər (öz) fitrə zəkatını Fitrdən', 'kimsəyə göndərirdi'),
     ('ان عبد الله بن عمر كان يبعث', 'بيومين او ثلاثه'), 20),

    # --- Kimə verilir ---
    ('miskin', E, 838, ('O kimsədir ki, ona bəs edəcək', 'insanlardan (bir şey) istəmir'),
     ('الذي لا يجد غني يغنيه', 'فيسال الناس'), 0),
    ('collector', E, 836, ('Musaddiqlərinizi (zəkat məmurlarınızı) razı salın', None),
     ('ارضوا مصدقيكم', None), 0),
    ('collector', E, 2013, ('Bizim işlərimizdən bir iş üzərinə', 'ona hədiyyə gəlir ya yox?'),
     ('ما بال العامل', 'ام لا'), 10),
    ('hearts', E, 878, ('(Bir dəfə) bir kişi Onun yanına gəlib', 'çoxlu qoyun (verilməsini) əmr etdi'),
     ('فاتاه رجل فساله،فامر له بشاء كثير', 'شاء الصدقه'), 0),
    ('hearts', E, 6530, ('Mən bir kişiyə verirəm, halbuki', 'Oda atmasından qorxaraq (edirəm)'),
     ('اني لاعطي الرجل', 'في النار'), 10),
    ('debtor', E, 6506, ('Sədəqə bizə gələnədək (burada) qal, sənin üçün ondan (verilməsini) əmr edərik', None),
     ('اقم حتي تاتينا الصدقه', 'فنامر لك بها'), 0),
    ('debtor', E, 6506, ('Dilənmək yalnız üç nəfərdən birinə', 'haram olaraq yeyir'),
     ('ان المساله لا تحل', 'صاحبها سحتا'), 10),
    ('cause', E, 822, ('Xalidə gəlincə, şübhəsiz ki', 'Allah yolunda həbs (vəqf) etmişdir'),
     ('واما خالد', 'في سبيل الله'), 0),

    ('relatives', E, 6486, ('Ona iki savab var: qohumluq savabı və sədəqə savabı', None),
     ('لها اجران', 'واجر الصدقه'), 0),
    ('relatives', E, 6485, ('Ərin və övladın sədəqə verəcəyin kəslərin ən layiqidir', None),
     ('زوجك وولدك', 'عليهم'), 10),
    ('ahl_bayt', E, 6521, ('Bilmirsənmi ki, biz sədəqə yemirik?', None),
     ('اما شعرت انا لا ناكل الصدقه', None), 0),
    ('ahl_bayt', E, 1572, ('Həqiqətən də, sədəqə(lər) Muhəmmədə halal deyildir', 'yalnız insanların çirkləridir'),
     ('ان الصدقه لا تنبغي لمحمد', 'اوساخ الناس'), 10),
    ('mistaken', E, 818, ('Oğruya verdiyin sədəqəyə gəlincə', 'nemətlərdən (Onun yolunda) xərcləsin'),
     ('اما صدقتك علي سارق', 'مما اعطاه الله'), 0),

    # --- Necə verilir ---
    ('halal', E, 5903, ('Allah azzə və cəllə qənimətdən oğurlanmış', 'qəbul etmir'),
     ('لا يقبل الله', 'بغير طهور'), 0),
    ('halal', E, 6469, ('Kim halal (maldan) bir sədəqə versə', 'dəvə balasını böyüdür'),
     ('ما تصدق احد بصدقه من طيب', 'او فصيله'), 10),
    ('secret', E, 788, ('sədəqə verən, ancaq sağ əlinin', 'gizləyən kişi'),
     ('ورجل تصدق بصدقه', 'يمينه'), 10),
    ('hurry', E, 8341, ('Evdə sədəqədən işlənməmiş qızıl qoymuşdum', 'onu böldüm'),
     ('كنت خلفت في البيت تبرا', 'فقسمته'), 0),
    ('no_return', E, 6528, ('Onu satın alma, sənə onu bir dirhəmə', 'qusuğuna geri dönən it kimidir'),
     ('لا تشتره، وان اعطاكه', 'في قييه'), 0),
    ('family_first', E, 6490, ('Himayəndə olanlardan başla. Sədəqənin ən xeyirlisi', '(sahibini) ehtiyacsız qoyandır'),
     ('وابدا بمن تعول', 'عن ظهر غني'), 0),
    ('jewelry', E, 6486, ('Ey qadınlar camaatı! Zinət əşyalarınızdan olsa belə, sədəqə verin', None),
     ('يا معشر النساء', 'ولو من حليكن'), 0),

    # --- Zəkat alanın duası ---
    ('dua', D, 6503, ('Allahım, onlara rəhmət et', None), ('اللهم صل عليهم', None), 0, 'Allahummə salli aleyhim'),
]

# (mövzu, surə, ayə, son ayə | None, az (baş, son) | None = bütöv, ar (baş, son) | None, sıra)
VERSES = [
    ('fard', 2, 43, None, None, None, 0),
    ('fard', 98, 5, None, None, None, 5),
    ('purify', 9, 103, None, None, None, 0),
    ('purify', 30, 39, None, ('Allahın Üzünü diləyərək verdiyiniz zəkat', 'qat-qat artıranlardır.'),
     ('وما ءاتيتم من زكوه', 'المضعفون'), 10),
    ('warning', 9, 34, 35, ('O kəslər ki, qızılı və gümüşü', 'yığdıqlarınıza görə dadın əzabı!”'),
     ('والذين يكنزون الذهب', 'ما كنتم تكنزون'), 0),
    ('warning', 3, 180, None, None, None, 10),
    ('gold', 9, 34, None, ('O kəslər ki, qızılı və gümüşü', 'əzabla müjdələ!'), ('والذين يكنزون الذهب', 'بعذاب اليم'), 0),
    ('trade', 2, 267, None, ('Ey iman gətirənlər! Qazandığınız şeylərdən', '(Allah yolunda) infaq edin'),
     ('يايها الذين', 'من الارض'), 0),
    ('crops_harvest', 6, 141, None, ('Bar verdiyi zaman onların məhsulundan', 'israf etməyin!'),
     ('كلوا من ثمره', 'ولا تسرفوا'), 0),
    ('recipients', 9, 60, None, None, None, 0),
    ('poor', 2, 273, None, ('Onlar iffətli olduqları', 'tanıyarsan (bilərsən).'),
     ('يحسبهم الجاهل', 'تعرفهم بسيمهم'), 0),
    ('relatives', 2, 215, None, None, None, -10),
    ('best', 2, 267, None, ('ondan (malınızdan) pis olanı infaq etməyə yönəlməyin', 'gözünüzü yumaraq alardınız!'),
     ('ولا تيمموا الخبيث', 'تغمضوا فيه'), 0),
    ('secret', 2, 271, None, ('Əgər sədəqələri açıqdan versəniz', 'bu sizin üçün daha xeyirlidir.'),
     ('ان تبدوا الصدقت', 'خير لكم'), 0),
    ('reminder', 2, 262, None, None, None, 0),
    ('hurry', 63, 10, None, None, None, -10),
]


def fold(s):
    """Ərəbcə: hərəkəsiz, hamzəsiz; hər hərfin xam mövqeyi saxlanır (çıxarış xam mətndən kəsilir)."""
    out, idx = [], []
    for i, ch in enumerate(s):
        for c in unicodedata.normalize('NFKD', ch):
            if unicodedata.combining(c) or c in 'ـ\u200f\u200e\u200d\u200c' or '\u06d6' <= c <= '\u06ed':
                continue
            c = {'إ': 'ا', 'أ': 'ا', 'آ': 'ا', 'ٱ': 'ا', 'ى': 'ي', 'ة': 'ه', 'ؤ': 'و', 'ئ': 'ي', 'ٰ': ''}.get(c, c)
            if not c:
                continue
            # Ardıcıl boşluqlar bir boşluqdur; durğudan sonrakı boşluq axtarışı pozmur.
            if c.isspace():
                c = ' '
                if out and out[-1] == ' ':
                    continue
            out.append(c)
            idx.append(i)
    return ''.join(out), idx


def cut_ar(raw, spec, where):
    folded, idx = fold(raw)
    start_key, end_key = fold(spec[0])[0], fold(spec[1])[0] if spec[1] else None
    base = 0
    if len(spec) > 2:
        base = folded.index(fold(spec[2])[0])
    a = folded.find(start_key, base)
    assert a >= 0, f'{where}: ərəbcə başlanğıc tapılmadı: {spec[0]}'
    if end_key is None:
        b = a + len(start_key)
    else:
        e = folded.find(end_key, a)
        assert e >= 0, f'{where}: ərəbcə son tapılmadı: {spec[1]}'
        b = e + len(end_key)
    lo, hi = idx[a], idx[b - 1] + 1
    # Son hərfin hərəkələri və vəqf işarələri çıxarışa daxildir.
    while hi < len(raw) and (unicodedata.combining(raw[hi]) or '\u06d6' <= raw[hi] <= '\u06ed'):
        hi += 1
    return lo, hi


def cut_az(raw, spec, where):
    base = raw.index(spec[2]) if len(spec) > 2 else 0
    a = raw.find(spec[0], base)
    assert a >= 0, f'{where}: başlanğıc tapılmadı: {spec[0]}'
    if spec[1] is None:
        return a, a + len(spec[0])
    e = raw.find(spec[1], a)
    assert e >= 0, f'{where}: son tapılmadı: {spec[1]}'
    return a, e + len(spec[1])


def lit(s):
    return "'" + s.replace("'", "''") + "'"


def md5(s):
    return hashlib.md5(s.encode()).hexdigest()


hadiths = {r['id']: r for r in json.load(open(HADITH, encoding='utf-8'))}
az_quran = {(r['c'], r['v']): r['text'] for r in json.load(open(AZ_QURAN, encoding='utf-8'))}
db = sqlite3.connect(f'file:{QURAN_DB}?mode=ro', uri=True)


def verse_ar(surah, ayah):
    """Tətbiqin öz yazılışı (`uthmani`), sondakı ayə nömrəsi olmadan."""
    words = [w for (w,) in db.execute(
        'select w.text from ayah_words w join ayahs a on a.ayah_id = w.ayah_id '
        'where a.surah_no = ? and a.ayah_no = ? and w.script_id = 1 order by w.word_index', (surah, ayah))]
    assert words, (surah, ayah)
    text = ' '.join(words).replace('۞ ', '')
    return re.sub(r'\s*[٠-٩]+\s*$', '', text)


def verse_az(surah, ayah):
    return re.sub(r'^\s*-?\d+\s*[:.]\s*', '', az_quran[(surah, ayah)]).strip()


def source_of(h):
    if h['v'] == 'sr1':
        return f"Səbilur-Rəşad, № {h['hadith_no']}"
    no = re.match(r'[\s_]*(\d+)\.', h['text_az'])[1]
    vol = int(h['v'][1:])
    suffix = {1: 'ci', 2: 'ci', 3: 'cü', 4: 'cü', 5: 'ci', 6: 'cı', 7: 'ci'}[vol]
    return f'Muheymin {vol}-{suffix} cild, № {no}'


rows, hadith_sql, fixed_sql, quran_sql = [], [], [], []

for topic, kind, hid, az, ar, sort_no, *rest in HADITHS:
    h, where = hadiths[hid], f'{topic}/{hid}'
    raw_az = h['text_az']
    if hid in AZ_FIXES:
        old, new = AZ_FIXES[hid]
        assert old in raw_az or new in raw_az, where
        raw_az = raw_az.replace(old, new)
    a, b = cut_az(raw_az, az, where)
    c, d = cut_ar(h['text_ar'], ar, where)
    text_az, text_ar = raw_az[a:b], h['text_ar'][c:d]
    assert not re.search(r'[{}]', text_az + text_ar), f'{where}: mötərizə işarəsi çıxarışa düşüb'
    translit = rest[0] if rest else None
    if translit:
        assert translit in raw_az, f'{where}: oxunuş hədisdə yoxdur'
    rows.append(dict(topic=topic, kind=kind, source_type='hadith', hadith_id=hid, text_ar=text_ar, text_az=text_az,
                     transliteration=translit, source=source_of(h), sort_no=sort_no))
    tr = lit(translit) if translit else 'null'
    if hid in AZ_FIXES:
        fixed_sql.append(f"  ({lit(topic)}, {lit(kind)}, {hid}, {c + 1}, {d - c}, {lit(text_az)}, {tr}, {lit(source_of(h))}, {sort_no})")
    else:
        hadith_sql.append(f"  ({lit(topic)}, {lit(kind)}, {hid}, {c + 1}, {d - c}, {a + 1}, {b - a}, {tr}, {lit(source_of(h))}, {sort_no})")

for topic, surah, first, last, az, ar, sort_no in VERSES:
    where = f'{topic}/{surah}:{first}'
    ayat = range(first, (last or first) + 1)
    full_ar = ' '.join(verse_ar(surah, n) for n in ayat)
    full_az = ' '.join(verse_az(surah, n) for n in ayat)
    a, b = cut_az(full_az, az, where) if az else (0, len(full_az))
    c, d = cut_ar(full_ar, ar, where) if ar else (0, len(full_ar))
    text_az, text_ar = full_az[a:b], full_ar[c:d]
    # Tərcümədəki haşiyə rəqəmi («fəqirlər1») kartda xam görünərdi — belə yerdən keçməyən parça seç.
    assert not re.search(r'[^\W\d_]\d', text_az), f'{where}: haşiyə rəqəmi: {text_az}'
    label = f"{SURAHS[surah]} {surah}:{first}" + (f'-{last}' if last else '')
    rows.append(dict(topic=topic, kind=E, source_type='quran', chapter_no=surah, verse_no=first, verse_end=last,
                     text_ar=text_ar, text_az=text_az, source=label, sort_no=sort_no))
    quran_sql.append(f"  ({lit(topic)}, 'evidence', {surah}, {first}, {last or 'null'}, {lit(text_ar)}, {lit(text_az)}, {lit(label)}, {sort_no})")

rows.sort(key=lambda r: (r['topic'], r['sort_no']))
keys = [(r['topic'], md5(r['text_ar']), r.get('hadith_id'), r.get('chapter_no'), r.get('verse_no')) for r in rows]
assert len(set(keys)) == len(keys), 'təkrar sətir'

os.makedirs(OUT, exist_ok=True)
with open(f'{OUT}/zakat_seed.sql', 'w', encoding='utf-8') as f:
    f.write('-- tools/zakat-content/evidence.py yaradıb. Hədis çıxarışı server tərəfdə kəsilir (mövqe + uzunluq).\n')
    f.write('insert into public.zakat_evidence (topic, kind, source_type, hadith_id, text_ar, text_az, transliteration, source, sort_no)\n'
            "select v.topic, v.kind, 'hadith', h.id, substr(h.text_ar, v.ar_at, v.ar_len), substr(h.text_az, v.az_at, v.az_len),\n"
            '       v.translit, v.source, v.sort_no\nfrom (values\n')
    f.write(',\n'.join(hadith_sql))
    f.write('\n) as v(topic, kind, hadith_id, ar_at, ar_len, az_at, az_len, translit, source, sort_no)\n'
            'join public.hadith h on h.id = v.hadith_id\non conflict do nothing;\n\n')
    f.write('insert into public.zakat_evidence (topic, kind, source_type, hadith_id, text_ar, text_az, transliteration, source, sort_no)\n'
            "select v.topic, v.kind, 'hadith', h.id, substr(h.text_ar, v.ar_at, v.ar_len), v.text_az, v.translit, v.source, v.sort_no\n"
            'from (values\n')
    f.write(',\n'.join(fixed_sql))
    f.write('\n) as v(topic, kind, hadith_id, ar_at, ar_len, text_az, translit, source, sort_no)\n'
            'join public.hadith h on h.id = v.hadith_id\non conflict do nothing;\n\n')
    f.write('insert into public.zakat_evidence (topic, kind, source_type, chapter_no, verse_no, verse_end, text_ar, text_az, source, sort_no)\n'
            "select v.topic, v.kind, 'quran', v.chapter_no, v.verse_no, v.verse_end::integer, v.text_ar, v.text_az, v.source, v.sort_no\n"
            'from (values\n')
    f.write(',\n'.join(quran_sql))
    f.write('\n) as v(topic, kind, chapter_no, verse_no, verse_end, text_ar, text_az, source, sort_no)\non conflict do nothing;\n')

with open(f'{OUT}/zakat_verify.sql', 'w', encoding='utf-8') as f:
    f.write('-- Bazadakı hər sətir generatorun kəsdiyi ilə eynidirmi (md5).\nwith expected(topic, source, sort_no, ar, az) as (values\n')
    f.write(',\n'.join(f"  ({lit(r['topic'])}, {lit(r['source'])}, {r['sort_no']}, {lit(md5(r['text_ar']))}, {lit(md5(r['text_az']))})" for r in rows))
    f.write('\n)\nselect count(*) as gozlenilen, count(z.id) as tapilan,\n'
            '       count(*) filter (where md5(z.text_ar) = e.ar and md5(z.text_az) = e.az) as eyni,\n'
            '       (select count(*) from public.zakat_evidence) as cedvelde\n'
            'from expected e\nleft join public.zakat_evidence z on z.topic = e.topic and z.source = e.source and z.sort_no = e.sort_no;\n')

with open(f'{OUT}/zakat_evidence.json', 'w', encoding='utf-8') as f:
    json.dump([dict(id=i + 1, **r) for i, r in enumerate(rows)], f, ensure_ascii=False, indent=1)

if PRINT:
    for r in rows:
        print(f"\n[{r['topic']}/{r['sort_no']}] {r['source']} ({r['kind']})\n  AZ: {re.sub(chr(92) + 's+', ' ', r['text_az'])}\n  AR: {re.sub(chr(92) + 's+', ' ', r['text_ar'])}")
        if r.get('transliteration'):
            print('  OX:', r['transliteration'])
print(f'\n{len(rows)} sətir, {len({r["topic"] for r in rows})} mövzu')
