#!/usr/bin/env python3
"""Surə məlumatının az / ru / tr mətnləri: `text/<dil>/*.txt` → tətbiqin oxuduğu JSON (`v1/<dil>/<surə>.json`).

    python3 translate.py todo <ingiliscə qovluq> 40 45     # tərcümə olunacaq sətirlər (kod|mətn)
    python3 translate.py build <ingiliscə qovluq> <çıxış>  # yoxlayır və JSON-ları yazır

Mənbə güzgüdəki ingiliscə mətndir (İbn Aşurun təfsirindən uyğunlaşdırılıb). Hər surə `#<nömrə>` ilə başlayır, sətirlər
ingiliscədəki bloklarla **eyni sıradadır**: `T` mövzu, `E` dövr, `I` vaxt, `X` şərait, `N` ad, `V` fəzilət, `-` icmalın bəndi
və s. (bax `LABELS`). Nazilolma sırası (`C`), ayə sayı (`A`) və tez-tez təkrarlanan dövr cümlələri mətnə yazılmır, şablondan
qurulur: yüz surədə eyni cümləni əl ilə yazanda rəqəm və ad səhvi qaçılmazdır.

`build` heç nəyi susdurmur: bir blok əskik olsa, bəndin ayə istinadı ingiliscədəkindən fərqlənsə və ya istinad surənin ayə
sayını aşsa, dayanır.
"""
import html
import json
import os
import re
import sys
import unicodedata

HERE = os.path.dirname(os.path.abspath(__file__))
LANGS = ('az', 'ru', 'tr')

# ---------------------------------------------------------------- ingiliscə mətnin blokları

HEADINGS = {'Context of Revelation:', 'Surah Overview:', 'Themes and purpose:', 'Themes and Purpose:', 'Name and Ayah Count:'}
CODES = {'Era:': 'E', 'Era': 'E', 'Time:': 'I', 'Time': 'I', 'Context:': 'X', 'Chronology:': 'C', 'Name:': 'N', 'Name': 'N', 'Virtue:': 'V',
         'Ayah Count:': 'A', 'Ayah Count': 'A', 'Verse Count:': 'A', 'Unique Feature:': 'U', 'Other Names:': 'O', 'Other Name:': 'O',
         'Conclusion:': 'Z', 'Order:': 'R'}


def raw_blocks(text):
    text = re.sub(r'<br\s*/?>', ' ', text)
    text = re.sub(r'<(?!/?(?:strong|p|ul|ol|li)\b)[^>]*>', '', text)
    text = html.unescape(re.sub(r'<(p|ul|ol|li|strong)[^>]*>', r'<\1>', text)).replace('\xa0', ' ')
    text = re.sub(r'\s+', ' ', text)
    for m in re.finditer(r'<(p|li)>(.*?)</\1>', text):
        body = re.sub(r'<strong>\s*</strong>', '', m.group(2)).strip()
        if re.sub('<[^>]+>', '', body).strip():
            yield m.group(1), body


def english(folder, surah):
    """[(kod, mətn)] — başlıqlar atılır, `*…*` qalın yazıdır."""
    with open(f'{folder}/{surah}.json', encoding='utf-8') as f:
        text = json.load(f)['chapter_info']['text']
    # Mənbədəki yarımçıq qalın yazı və mötərizələr: istinadlar oxuna bilsin.
    for broken, fixed in (('[<strong>33</strong>]', '[33]'), ('<strong>[33</strong>]', '[33]'), ('<strong>[90-91</strong>', '[90-91]')):
        text = text.replace(broken, fixed)
    out, heading, empty = [], '', None
    for kind, body in raw_blocks(text):
        plain = re.sub('</?strong>', '', body).strip()
        if plain in HEADINGS:
            heading = plain
            continue
        for h in HEADINGS:
            if plain.startswith(h):
                heading, body = h, body.replace(h, '', 1)
                plain = plain[len(h):].strip()
        if not plain:
            continue
        if kind == 'li':
            body = re.sub(r'<strong>\s*(\[[^\]]*\])\s*</strong>', r'\1', body)
            out.append(('-', re.sub(r'<strong>(.*?)</strong>', r'*\1*', body).strip()))
            continue
        m = re.match(r'<strong>\s*([^<]*?)\s*</strong>\s*:?\s*(.*)$', body.strip())
        rest = m and re.sub(r'</?strong>', '*', m.group(2)).strip()
        if m and not rest and m.group(1).strip() in CODES:
            empty = CODES[m.group(1).strip()]  # etiket ayrıca abzasdadır, mətni növbəti blokdur
            continue
        if empty and not m:
            out.append((empty, re.sub(r'</?strong>', '*', body).strip()))
            empty = None
            continue
        if m and m.group(1).strip() in CODES:
            out.append((CODES[m.group(1).strip()], rest))
        elif m and not heading.lower().startswith('themes'):
            out.append(('L', f'{m.group(1).strip()} {rest}'))
        else:
            out.append(('T' if heading.lower().startswith('themes') else 'P', re.sub(r'</?strong>', '*', body).strip()))
    return out


# ---------------------------------------------------------------- surə adları

def app_names():
    path = f'{HERE}/../../shared/src/commonMain/kotlin/com/cafarovceyxun/anamuslim/utils/quran/AzerbaijaniSurahNames.kt'
    with open(path, encoding='utf-8') as f:
        src = f.read()
    block = src[src.index('names = mapOf('):src.index('meanings = mapOf(')]
    return {int(a): b for a, b in re.findall(r'(\d+) to "([^"]*)"', block)}


def db_names(lang):
    import sqlite3
    con = sqlite3.connect(f'file:{HERE}/../../app/src/main/assets/db/quranapp.db?mode=ro', uri=True)
    return dict(con.execute('select surah_no, name from surah_localizations where lang_code = ?', (lang,))), \
        dict(con.execute('select surah_no, ayah_count from surahs'))


RU = ('Аль-Фатиха Аль-Бакара Аль_Имран Ан-Ниса Аль-Маида Аль-Анам Аль-Араф Аль-Анфаль Ат-Тауба Юнус Худ Юсуф Ар-Раад Ибрахим Аль-Хиджр '
      'Ан-Нахль Аль-Исра Аль-Кахф Марьям Та_Ха Аль-Анбия Аль-Хадж Аль-Муминун Ан-Нур Аль-Фуркан Аш-Шуара Ан-Намль Аль-Касас Аль-Анкабут Ар-Рум '
      'Лукман Ас-Саджда Аль-Ахзаб Саба Фатыр Йа_Син Ас-Саффат Сад Аз-Зумар Гафир Фуссилат Аш-Шура Аз-Зухруф Ад-Духан Аль-Джасия Аль-Ахкаф '
      'Мухаммад Аль-Фатх Аль-Худжурат Каф Аз-Зарият Ат-Тур Ан-Наджм Аль-Камар Ар-Рахман Аль-Вакиа Аль-Хадид Аль-Муджадила Аль-Хашр Аль-Мумтахана '
      'Ас-Сафф Аль-Джумуа Аль-Мунафикун Ат-Тагабун Ат-Таляк Ат-Тахрим Аль-Мульк Аль-Калям Аль-Хакка Аль-Мааридж Нух Аль-Джинн Аль-Муззаммиль '
      'Аль-Муддассир Аль-Кияма Аль-Инсан Аль-Мурсалят Ан-Наба Ан-Назиат Абаса Ат-Таквир Аль-Инфитар Аль-Мутаффифин Аль-Иншикак Аль-Бурудж '
      'Ат-Тарик Аль-Аля Аль-Гашия Аль-Фаджр Аль-Баляд Аш-Шамс Аль-Лейль Ад-Духа Аш-Шарх Ат-Тин Аль-Алак Аль-Кадр Аль-Баййина Аз-Залзаля '
      'Аль-Адият Аль-Кариа Ат-Такасур Аль-Аср Аль-Хумаза Аль-Филь Курайш Аль-Маун Аль-Каусар Аль-Кафирун Ан-Наср Аль-Масад Аль-Ихлас Аль-Фаляк Ан-Нас')
NAMES = {'az': app_names(), 'ru': {i + 1: n.replace('_', ' ') for i, n in enumerate(RU.split())}}
NAMES['tr'], AYAHS = db_names('tr')
assert len(NAMES['ru']) == len(NAMES['az']) == len(NAMES['tr']) == 114


def key(name):
    """«Sūrat al-Ṣāffāt» → «saffat»: ingiliscə mətndəki ad yazılışı baza ilə eyni deyil."""
    s = ''.join(c for c in unicodedata.normalize('NFD', name.lower()) if not unicodedata.combining(c))
    s = re.sub(r"[ʿʾ’‘'`ʼ.]", '', s).replace('/', ' / ')
    s = re.sub(r'\bsurat\b', '', s).split(' / ')[0].strip()
    return re.sub(r'[\s-]', '', re.sub(r'^(al|an|ar|as|at|ad|az|ash)[- ]', '', s))


EN_KEYS = ('fatihah baqarah alimran nisa maidah anam araf anfal tawbah yunus hud yusuf rad ibrahim hijr nahl isra kahf maryam taha anbiya hajj muminun nur '
           'furqan shuara naml qasas ankabut rum luqman sajdah ahzab saba fatir yasin saffat sad zumar ghafir fussilat shura zukhruf dukhan jathiyah ahqaf '
           'muhammad fath hujurat qaf dhariyat tur najm qamar rahman waqiah hadid mujadilah hashr mumtahanah saff jumuah munafiqun taghabun talaq tahrim mulk '
           'qalam haqqah maarij nuh jinn muzzammil muddaththir qiyamah insan mursalat naba naziat abasa takwir infitar mutaffifin inshiqaq buruj tariq ala '
           'ghashiyah fajr balad shams layl duha sharh tin alaq qadr bayyinah zilzal adiyat qariah takathur asr humazah fil quraysh maun kawthar kafirun nasr '
           'masad ikhlas falaq nas').split()
BY_KEY = {k: i + 1 for i, k in enumerate(EN_KEYS)}
BY_KEY.update(inshirah=94, zalzalah=99, mumin=40)

# ---------------------------------------------------------------- şablon cümlələr

WORDS = dict(first=1, second=2, third=3, fourth=4, fifth=5, sixth=6, seventh=7, eighth=8, ninth=9, tenth=10, eleventh=11)
CHRONOLOGY = re.compile(
    r'^(?:According to (?:the Makkan view|the view that it is Makkan|those who considered it Madinan), |On the view that it is Makkan, )?'
    r'[Ii]t (?:is|has been) (?:counted(?: \((?P<j1>by J[aā]bir ibn Zayd)\))?(?: as)? )?the (?P<n>\w+?) ?surah(?: ?in(?: the)? (?:order of (?:revelation|descent)|(?P<j0>well-known|traditional) '
    r'chronology of J[aā]bir ibn Zayd)[^.]*?)?,? (?:revealed |placing it )?(?:immediately )?after (?P<a>[^,.]+?) and before (?P<b>[^,.]+?)\.$')


def az_ordinal(n):
    d = n % 10
    if d:
        return f"{n}-{ {1: 'ci', 2: 'ci', 3: 'cü', 4: 'cü', 5: 'ci', 6: 'cı', 7: 'ci', 8: 'ci', 9: 'cu'}[d]}"
    tens = {10: 'cu', 20: 'ci', 30: 'cu', 40: 'cı', 50: 'ci', 60: 'cı', 70: 'ci', 80: 'ci', 90: 'cı', 0: 'cü'}
    return f'{n}-{tens[n % 100]}'


# Məkkə/Mədinə mübahisəli olanda sıra yalnız bir rəyə görədir — cümlə bunu deməlidir.
VIEW = {
    'Makkan': {'az': 'Məkkə surəsi sayanlara görə ', 'ru': 'По мнению тех, кто считает её мекканской, это ', 'tr': 'Mekkî sayanlara göre '},
    'Madinan': {'az': 'Mədinə surəsi sayanlara görə ', 'ru': 'По мнению тех, кто считает её мединской, это ', 'tr': 'Medenî sayanlara göre '},
}
JABIR = {'az': 'Cabir ibn Zeydin məşhur siyahısında ', 'ru': 'В известном перечне Джабира ибн Зейда это ', 'tr': 'Câbir b. Zeyd’in meşhur listesinde '}
# Səhifənin yuxarısındakı «Nazilolma sırası» müshəfin siyahısındandır və otuzdan çox surədə İbn Aşurunkundan fərqlənir: sahibi
# yazılmasa eyni səhifədə iki fərqli rəqəm səhv kimi görünür.
IBN_ASHUR = {'az': 'İbn Aşurun verdiyi ', 'ru': 'В перечне, который приводит Ибн Ашур, это ', 'tr': 'İbn Âşûr’un verdiği '}


def chronology(lang, text):
    m = CHRONOLOGY.match(text)
    if not m:
        return None
    n = WORDS.get(m['n']) or int(re.sub(r'\D', '', m['n']) or 0)
    after, before = BY_KEY.get(key(m['a'])), BY_KEY.get(key(m['b']))
    if not (n and after and before):
        return None
    a, b = NAMES[lang][after], NAMES[lang][before]
    view = next((v[lang] for k, v in VIEW.items() if k in text), '')
    start = view or (JABIR if 'Zayd' in text else IBN_ASHUR)[lang]
    if lang == 'az':
        return f'{start}nazilolma sırasında {az_ordinal(n)} surədir: {a} surəsindən sonra, {b} surəsindən əvvəl nazil olub.'
    if lang == 'tr':
        return f'{start}nüzul sırasında {n}. suredir: {a} suresinden sonra, {b} suresinden önce inmiştir.'
    return f'{start}{n}-я сура по порядку ниспослания: ниспослана после суры «{a}» и до суры «{b}».'


PLACES = {
    'madinah': ('Mədinə', 'Медина', 'Medine'), 'madinan': ('Mədinə', 'Медина', 'Medine'), 'makkah': ('Məkkə', 'Мекка', 'Mekke'),
    'makkan': ('Məkkə', 'Мекка', 'Mekke'), 'sham': ('Şam', 'Шам', 'Şam'), 'shami': ('Şam', 'Шам', 'Şam'), 'kufah': ('Kufə', 'Куфа', 'Kûfe'),
    'kufan': ('Kufə', 'Куфа', 'Kûfe'), 'kufan count': ('Kufə', 'Куфа', 'Kûfe'), 'basrah': ('Bəsrə', 'Басра', 'Basra'), 'basran': ('Bəsrə', 'Басра', 'Basra'),
    'hijaz': ('Hicaz', 'Хиджаз', 'Hicaz'), 'majority': ('əksəriyyət', 'большинство', 'çoğunluk'),
}
COUNT_PART = re.compile(r'^(\d+(?:/\d+)?)(?: (?:ayahs?|āyāt))?(?: \(([^)]+)\))?$')


def plain_key(s):
    return ''.join(c for c in unicodedata.normalize('NFD', s.lower()) if not unicodedata.combining(c)).strip()


def ru_ayahs(n):
    n = int(str(n).split('/')[-1])
    if n % 10 == 1 and n % 100 != 11:
        return 'аят'
    return 'аята' if n % 10 in (2, 3, 4) and n % 100 not in (12, 13, 14) else 'аятов'


def ayah_count(lang, text):
    i = LANGS.index(lang)
    text = text.replace('*Surah Overview:*', '').strip()
    m = re.match(r'^(\d+)(?: (?:ayahs?|āyāt))? by (?:unanimous agreement|consensus|the agreed-upon count)[^.]*\.$', text)
    if m:
        return {'az': f'{m[1]} ayə, bu sayda fikir ayrılığı yoxdur.', 'ru': f'{m[1]} {ru_ayahs(m[1])}, в этом числе разногласий нет.',
                'tr': f'{m[1]} ayet, bu sayıda ihtilaf yoktur.'}[lang]
    m = re.match(r'^(\d+) ayahs\.$', text)
    if m:
        return {'az': f'{m[1]} ayə.', 'ru': f'{m[1]} {ru_ayahs(m[1])}.', 'tr': f'{m[1]} ayet.'}[lang]
    body = re.sub(r'^The count varies: ', '', text).rstrip('.')
    parts, out = [p.strip() for p in re.split(r',? or |, (?=\d)', body)], []
    for part in parts:
        m = COUNT_PART.match(part)
        if not m or not m[2]:
            return None
        places = [PLACES.get(plain_key(p)) for p in re.split(r'[/,]', m[2])]
        if None in places:
            return None
        out.append(f"{m[1].replace('/', '–')} ({', '.join(p[i] for p in places)})")
    tail = {'az': 'və ya', 'ru': 'или', 'tr': 'veya'}[lang]
    counted = ', '.join(out[:-1]) + f' {tail} {out[-1]}'
    return counted + '.'


def era_key(text):
    return re.sub(r'[^a-z ]', '', plain_key(text).replace('meccan', 'makkan')).strip()


AGREED = {'az': '{}, bu barədə fikir birliyi var.', 'ru': '{}, в этом учёные единодушны.', 'tr': '{}, bu konuda görüş birliği vardır.'}
MOST = {'az': 'Alimlərin əksəriyyətinə görə {}.', 'ru': 'По мнению большинства учёных, {}.', 'tr': 'Âlimlerin çoğunluğuna göre {}.'}
MAKKAN = {'az': ('Məkkə surəsidir', 'Məkkə surəsidir'), 'ru': ('Мекканская сура', 'это мекканская сура'), 'tr': ('Mekkî suredir', 'Mekkî suredir')}
MADINAN = {'az': ('Mədinə surəsidir', 'Mədinə surəsidir'), 'ru': ('Мединская сура', 'это мединская сура'), 'tr': ('Medenî suredir', 'Medenî suredir')}


def era(lang, text):
    m = re.match(r'^(makkan|madinan)(?: (.*))?$', era_key(text))
    if not m:
        return None
    who = MAKKAN[lang] if m[1] == 'makkan' else MADINAN[lang]
    rest = m[2] or ''
    if not rest:
        return who[0] + '.'
    if rest in ('by consensus', 'by unanimous agreement', 'by agreement', 'according to consensus', 'by the consensus of scholars',
                'according to the consensus of scholars', 'according to the consensus of commentators'):
        return AGREED[lang].format(who[0])
    if rest in ('according to most scholars', 'according to the majority', 'according to the vast majority', 'according to the majority view',
                'according to the majority of scholars', 'according to the majority of commentators'):
        return MOST[lang].format(who[1])
    return None


AUTO = {'C': chronology, 'A': ayah_count, 'E': era}


def automatic(lang, code, text):
    return AUTO[code](lang, text) if code in AUTO else None


# ---------------------------------------------------------------- etiketlər və yığım

LABELS = {
    'az': dict(themes='Mövzu və məqsəd', context='Nazil olması', name='Adı və ayə sayı', overview='Surənin icmalı', E='Dövr', I='Vaxt', X='Şərait',
               C='Sıra', N='Ad', V='Fəziləti', A='Ayə sayı', U='Fərqləndirici xüsusiyyəti', O='Digər adları', Z='Nəticə', R='Sıra'),
    'ru': dict(themes='Тема и цель', context='Ниспослание', name='Название и число аятов', overview='Краткое содержание', E='Период', I='Время',
               X='Обстоятельства', C='Порядок', N='Название', V='Достоинство', A='Число аятов', U='Особенность', O='Другие названия', Z='Итог', R='Порядок'),
    'tr': dict(themes='Konusu ve amacı', context='Nüzulü', name='Adı ve ayet sayısı', overview='Surenin özeti', E='Dönem', I='Zaman', X='Ortam',
               C='Sıra', N='Adı', V='Fazileti', A='Ayet sayısı', U='Ayırt edici özelliği', O='Diğer adları', Z='Sonuç', R='Sıra'),
}
LANGUAGE_NAME = {'az': 'azerbaijani', 'ru': 'russian', 'tr': 'turkish'}
SOURCE = {
    'az': 'İbn Aşurun «ət-Təhrir vət-Tənvir» təfsirindən uyğunlaşdırılıb. Tərcümə süni intellektlədir.',
    'ru': 'По тафсиру Ибн Ашура «Ат-Тахрир ва-т-танвир». Перевод выполнен искусственным интеллектом.',
    'tr': 'İbn Âşûr’un «et-Tahrîr ve’t-Tenvîr» tefsirinden uyarlanmıştır. Çeviri yapay zekâ ile yapılmıştır.',
}
SECTION = {'T': 'themes', 'E': 'context', 'I': 'context', 'X': 'context', 'C': 'context', 'N': 'name', 'O': 'name', 'A': 'name', '-': 'overview'}


def translations(lang):
    out, surah = {}, None
    folder = f'{HERE}/text/{lang}'
    for name in sorted(os.listdir(folder)):
        with open(f'{folder}/{name}', encoding='utf-8') as f:
            for no, line in enumerate(f, 1):
                line = line.rstrip('\n')
                if not line.strip():
                    continue
                if line.startswith('#'):
                    surah = int(line[1:])
                    if surah in out:
                        sys.exit(f'{lang}/{name}:{no}: {surah} iki dəfə yazılıb')
                    out[surah] = []
                    continue
                code, sep, text = line.partition('|')
                if not sep or not text.strip():
                    sys.exit(f'{lang}/{name}:{no}: sətir «kod|mətn» deyil: {line[:60]}')
                out[surah].append((code.strip(), text.strip()))
    return out


REFS = re.compile(r'\[([^\]]*)\]')


def refs(text):
    """Sətirdəki ayə istinadları — tərcümədə eyni olmalıdır."""
    return sorted(int(n) for part in REFS.findall(text) for n in re.findall(r'\d+', re.sub(r'\b\d+:', '', part)))


# İngiliscə mətndə ayə nömrəsi səhvdir: bənd başqa ayədən danışır. Toxunanda düz ayə açılsın deyə tərcümədə düzəldilib.
SOURCE_REF_ERRORS = {
    (47, 'Conclusion: a warning against corruption'): [22],
}


# İngiliscə mətn güzgüdəki ərəbcə orijinalın (İbn Aşurun müqəddiməsi) xülasəsidir və ondan ayrıldığı yerlər var. Şablondan
# qurulan sətirdə düzəliş ingiliscə cümlənin özündədir, orijinalda olmayan iddia (None) isə tərcümə edilmir.
# Əl ilə yazılan sətirlərdəki düzəlişlər (76, 77, 78, 83, 89, 100, 107, 108-in dövrü, sırası, adı) birbaşa mətndədir.
SOURCE_ERRORS = {
    (38, 'V'): None,  # «Quranın qəlbi» Yasin surəsi üçün deyilib
    (64, 'E'): 'Madinan according to the majority',  # orijinalda: «في قول الجمهور»
    (87, 'E'): 'Makkan according to the majority',
    (92, 'E'): 'Makkan according to the majority',
}


def expected_refs(surah, text):
    return next((fixed for (no, start), fixed in SOURCE_REF_ERRORS.items() if no == surah and text.startswith(start)), refs(text))


def inline(text, surah):
    """`*qalın*` və `[2-4, 7]` → HTML; istinad toxunulanda ayəni açır (`/surə/ilk-son`, bax chapter_info_script.js)."""
    text = html.escape(text, quote=False)
    text = re.sub(r'\*(.+?)\*', r'<strong>\1</strong>', text)

    def link(m):
        def one(p):
            a, b = p.group(1), p.group(2) or p.group(1)
            if not 1 <= int(a) <= int(b) <= AYAHS[surah]:
                sys.exit(f'{surah}: ayə istinadı surədən kənardır: {m.group(0)}')
            return f'<a href="/{surah}/{a}{"-" + b if b != a else ""}">{p.group(0)}</a>'
        return '[' + re.sub(r'(\d+)(?:\s*[-–‑]\s*(\d+))?', one, m.group(1)) + ']'

    return REFS.sub(link, text)


def build(folder, out, only=None):
    texts = {lang: translations(lang) for lang in LANGS}
    problems, done = [], 0
    for lang in LANGS:
        os.makedirs(f'{out}/{lang}', exist_ok=True)
        L = LABELS[lang]
        for surah in range(1, 115):
            if only and surah not in only:
                continue
            source, mine = english(folder, surah), list(texts[lang].get(surah, ()))
            if not mine:
                problems.append(f'{lang}/{surah}: yoxdur')
                continue
            parts, section, in_list, introduced = [], None, False, False
            for code, en in source:
                en = SOURCE_ERRORS.get((surah, code), en)
                if en is None:
                    continue
                text = automatic(lang, code, en)
                if text is None:
                    if not mine:
                        problems.append(f'{lang}/{surah}: «{code}» bloku əskikdir: {en[:50]}')
                        break
                    got, text = mine.pop(0)
                    if got != code:
                        problems.append(f'{lang}/{surah}: «{code}» gözlənilirdi, «{got}» gəldi: {text[:50]}')
                        break
                    # Bənddə istinadlar tam eynidir; abzasda isə başqa surənin ayəsi sözlə yazıla bilər («İsra surəsi, 85»).
                    if refs(text) != expected_refs(surah, en) if code == '-' else not set(refs(text)) <= set(refs(en)):
                        problems.append(f'{lang}/{surah}: istinad fərqlidir {refs(en)} ≠ {refs(text)}: {text[:60]}')
                wanted = SECTION.get(code, section)
                if code == 'T' and section or code == '-' and introduced:
                    wanted = section  # adların və ya vaxtların siyahısı: icmal deyil, elə həmin bölmədədir
                introduced = text.endswith(':') or code == '-' and introduced
                if in_list and code != '-':
                    parts.append('</ul>')
                    in_list = False
                if wanted != section:
                    parts.append(f'<h2>{L[wanted]}</h2>')
                    section = wanted
                if code == '-':
                    if not in_list:
                        parts.append('<ul>')
                        in_list = True
                    parts.append(f'<li>{inline(text, surah)}</li>')
                elif code in L:
                    parts.append(f'<p><strong>{L[code]}:</strong> {inline(text, surah)}</p>')
                else:
                    parts.append(f'<p>{inline(text, surah)}</p>')
            if in_list:
                parts.append('</ul>')
            if mine:
                problems.append(f'{lang}/{surah}: {len(mine)} artıq sətir: {mine[0][1][:50]}')
            parts.append(f'<p><em>{SOURCE[lang]}</em></p>')
            payload = {'chapter_info': {'language_name': LANGUAGE_NAME[lang], 'short_text': '', 'source': SOURCE[lang],
                                        'text': '\n'.join(parts), 'language_code': lang}}
            with open(f'{out}/{lang}/{surah}.json', 'w', encoding='utf-8') as f:
                json.dump(payload, f, ensure_ascii=False, separators=(',', ':'))
            done += 1
    for p in problems:
        print(p)
    print(f'{done} mətn yazıldı, {len(problems)} problem')
    sys.exit(1 if problems else 0)


if __name__ == '__main__':
    if sys.argv[1] == 'todo':
        for surah in range(int(sys.argv[3]), int(sys.argv[4]) + 1):
            print(f'#{surah}')
            for code, text in english(sys.argv[2], surah):
                if SOURCE_ERRORS.get((surah, code), text) and automatic('az', code, text) is None:
                    print(f'{code}|{text}')
    else:
        # Hissə-hissə yazanda: build <en> <çıxış> 1 4 — yalnız bu aralığı yoxlayır.
        build(sys.argv[2], sys.argv[3], range(int(sys.argv[4]), int(sys.argv[5]) + 1) if len(sys.argv) > 5 else None)
