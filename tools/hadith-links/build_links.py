#!/usr/bin/env python3
"""Hədis ↔ ayə/surə bağlantıları (`hadith_verse_link`): seed SQL-i və yoxlama siyahısı.

    python3 build_links.py <giriş qovluğu> <quranapp.db> <çıxış qovluğu> [--print]

Giriş qovluğu: `fetch.sh`-in canlı bazadan çıxardığı JSONL faylları (volumes, books, chapters, subchapters, hadith).

Bağlantı **yalnız mətnin özündən** çıxır, heç bir hədis «mövzusu uyğundur» deyə bağlanmır:

1. tərcümədə və ya haşiyədə mötərizədə istinad — «(Bəqərə, 187)»;
2. ərəbcə mətndə ayə sitatı — Quranla söz-söz tutuşdurulur (imla fərqinə dözümlü: Uthmani və imlai yazı);
3. müəllifin babı — baba ayə qoyulubsa, həmin babın hədisləri o ayəyə bağlanır (`kind = 'chapter'`);
4. hədisdə adı çəkilən və ya babı olan surə (`kind = 'surah'`, `verse_no` boşdur).

Avtomatın səhv etdiyi yerlər əl ilə yazılıb: `ADD`, `DROP`, `REF_FIX`, `SURAH`. «Zəif rəvayətlər» kitabı (`my1b35`)
bağlanmır: orada hədis yox, zəiflik bəyanı var.
"""
import collections
import json
import os
import re
import sqlite3
import sys
import unicodedata

SRC, QURAN_DB, OUT = sys.argv[1:4]
PRINT = '--print' in sys.argv


def rows(name):
    with open(f'{SRC}/{name}.jsonl', encoding='utf-8') as f:
        return [json.loads(line) for line in f if line.strip()]


books = {r['slug']: r for r in rows('books')}
chapters = {r['slug']: r for r in rows('chapters')}
subs = {r['slug']: r for r in rows('subchapters')}
hadiths = rows('hadith')
H = {h['id']: h for h in hadiths}


def family(h):
    """Muheyminin yeddi cildi bir toplusudur (`c`); `sr1` və `my1` ayrı kitablardır."""
    v = volume(h)
    return 'c' if v.startswith('c') else v


def volume(h):
    return books[chapters[h['chapter_slug']]['book_slug']]['volume_slug']


# ---------------------------------------------------------------- mətn normallaşdırma

DIACRITICS = re.compile('[\u0610-\u061a\u064b-\u065f\u0670\u06d6-\u06ed\u08d3-\u08ff\u0640\u200b-\u200f\u202a-\u202e\u2066-\u2069\ufeff]')
AR_WORD = re.compile('[\u0621-\u064a]+')
PIECE = re.compile(r'[^\s،؛:.,;!?؟"“”«»{}()\[\]\-–—/\\﴿﴾*…|_0-9٠-٩]+')


def norm(s):
    s = unicodedata.normalize('NFKC', s).replace('\u06cc', 'ي').replace('\u06a9', 'ك')
    s = DIACRITICS.sub('', s)
    s = re.sub('[أإآٱ]', 'ا', s)
    return s.replace('ى', 'ي').replace('ؤ', 'و').replace('ئ', 'ي').replace('ة', 'ه').replace('ء', '')


def tokens(s):
    """[(söz, başlanğıc, son)] — mövqelər xam mətndədir."""
    out = []
    for m in PIECE.finditer(s):
        for w in AR_WORD.findall(norm(m.group())):
            out.append((w, m.start(), m.end()))
    return out


def skeleton(w):
    """Uthmani yazı əlifləri buraxır (ٱلصَّلَوٰة / الصلاة) — müqayisə uzatma hərfləri olmadan aparılır."""
    return re.sub('[اويه]', '', w)


# ---------------------------------------------------------------- Quran söz axını

con = sqlite3.connect(QURAN_DB)
AYAH_COUNT = dict(con.execute('select surah_no, ayah_count from surahs'))
stream, owner = [], []
for aid, text in sorted((int(a), t) for a, t in con.execute('select c0ayah_id, c1text from arabic_search_content')):
    for w, _, _ in tokens(text):
        stream.append(w)
        owner.append(aid)
sk_stream = [skeleton(w) for w in stream]
N = 4
index = collections.defaultdict(list)
for i in range(len(stream) - N + 1):
    if owner[i] // 1000 == owner[i + N - 1] // 1000 and sum(map(len, sk_stream[i:i + N])) >= 7:
        index[tuple(sk_stream[i:i + N])].append(i)


def ref(pos, length):
    a, b = owner[pos], owner[pos + length - 1]
    return a // 1000, a % 1000, b % 1000


def quran_matches(text):
    """[(başlanğıc, son, söz sayı, {ayə aralıqları})] — ən uzun uyğunluqlar."""
    tk = tokens(text)
    ws = [skeleton(t[0]) for t in tk]
    out, i = [], 0
    while i <= len(ws) - N:
        best, places = 0, []
        for p in index.get(tuple(ws[i:i + N]), ()):
            length = N
            while (i + length < len(ws) and p + length < len(stream) and ws[i + length] == sk_stream[p + length]
                   and owner[p] // 1000 == owner[p + length] // 1000):
                length += 1
            if length > best:
                best, places = length, [p]
            elif length == best:
                places.append(p)
        if best:
            out.append((tk[i][1], tk[i + best - 1][2], best, sorted({ref(p, best) for p in places})))
            i += best
        else:
            i += 1
    return out


def quran_quotes(text):
    """Quran sitatı kimi işarələnmiş parçalar: ﴿…﴾ (Səbilur-Rəşad) və tək {…} (Muheymin; {{…}} hədis sözüdür)."""
    out = [(m.start(), m.end()) for m in re.finditer(r'﴿[^﴾]*﴾', text)]
    i = 0
    while i < len(text):
        if text.startswith('{{', i):
            j = text.find('}}', i + 2)
            i = j + 2 if j >= 0 else i + 2
        elif text[i] == '{':
            j = text.find('}', i + 1)
            j = len(text) if j < 0 else j
            out.append((i, j + 1))
            i = j + 1
        else:
            i += 1
    return out


# ---------------------------------------------------------------- tərcümədəki istinadlar

def simple(s):
    s = s.lower().replace('i̇', 'i')
    for a, b in (('ə', 'e'), ('ı', 'i'), ('ü', 'u'), ('ö', 'o'), ('ş', 's'), ('ç', 'c'), ('ğ', 'g'), ('â', 'a'), ('î', 'i'),
                 ('û', 'u'), ('q', 'k'), ('x', 'h'), ('-', ' '), ('.', ' ')):
        s = s.replace(a, b)
    return re.sub(r'\s+', ' ', re.sub("['’ʼ`‘]", '', s)).strip()


NAMES = {
    'fatihe': 1, 'fatiha': 1, 'bekere': 2, 'bakara': 2, 'ali imran': 3, 'al i imran': 3, 'nise': 4, 'nisa': 4, 'maide': 5, 'enam': 6,
    'eraf': 7, 'araf': 7, 'enfal': 8, 'berae': 9, 'beraa': 9, 'beraet': 9, 'tovbe': 9, 'tevbe': 9, 'yunus': 10, 'hud': 11, 'yusuf': 12, 'rad': 13,
    'ibrahim': 14, 'hicr': 15, 'nehl': 16, 'nahl': 16, 'isra': 17, 'kehf': 18, 'meryem': 19, 'taha': 20, 'enbiya': 21, 'hecc': 22, 'hac': 22,
    'muminun': 23, 'nur': 24, 'furkan': 25, 'suara': 26, 'suera': 26, 'neml': 27, 'kasas': 28, 'ankebut': 29, 'rum': 30, 'logman': 31,
    'lokman': 31, 'secde': 32, 'ehzab': 33, 'ahzab': 33, 'sebe': 34, 'fatir': 35, 'yasin': 36, 'saffet': 37, 'saffat': 37, 'sad': 38,
    'zumer': 39, 'gafir': 40, 'mumin': 40, 'fussilet': 41, 'sura': 42, 'zuhruf': 43, 'duhan': 44, 'casiye': 45, 'ehkaf': 46, 'ahkaf': 46,
    'muhemmed': 47, 'muhammed': 47, 'feth': 48, 'fetih': 48, 'hucurat': 49, 'kaf': 50, 'zariyat': 51, 'tur': 52, 'necm': 53, 'kemer': 54,
    'kamer': 54, 'er rehmen': 55, 'er rahmen': 55, 'rahmen': 55, 'rahman': 55, 'rehmen': 55, 'vakie': 56, 'vakia': 56, 'hedid': 57, 'hadid': 57, 'mucadile': 58, 'mucadele': 58, 'hesr': 59, 'hasr': 59,
    'mumtehene': 60, 'mumtehine': 60, 'saff': 61, 'cume': 62, 'cumue': 62, 'cumua': 62, 'munafikun': 63, 'tegabun': 64, 'talak': 65, 'tehrim': 66,
    'mulk': 67, 'kelem': 68, 'kalem': 68, 'hakka': 69, 'mearic': 70, 'nuh': 71, 'cin': 72, 'muzzemmil': 73, 'muddessir': 74, 'kiyamet': 75,
    'insan': 76, 'murselet': 77, 'nebe': 78, 'naziat': 79, 'abese': 80, 'tekvir': 81, 'infitar': 82, 'mutaffifin': 83, 'insikak': 84,
    'buruc': 85, 'tarik': 86, 'ele': 87, 'ala': 87, 'gasiye': 88, 'fecr': 89, 'beled': 90, 'sems': 91, 'leyl': 92, 'duha': 93, 'insirah': 94,
    'serh': 94, 'tin': 95, 'elek': 96, 'alek': 96, 'alak': 96, 'kedr': 97, 'kadr': 97, 'beyyine': 98, 'zilzal': 99, 'zelzele': 99, 'adiyat': 100, 'karie': 101,
    'tekesur': 102, 'tekasur': 102, 'esr': 103, 'humeze': 104, 'fil': 105, 'kureys': 106, 'meun': 107, 'maun': 107, 'kovser': 108, 'kevser': 108,
    'kafirun': 109, 'nesr': 110, 'nasr': 110, 'mesed': 111, 'ihlas': 112, 'felek': 113, 'nes': 114, 'nas': 114,
}
CITE = re.compile(r"\(\s*([A-ZƏÖÜÇŞİĞÂ][A-Za-zƏÖÜÇŞİĞəöüçşığâîû'’ʼ‘`\- ]{1,18}?)\s*(?:surəsi(?:nin)?|suresi(?:nin)?)?\s*[,:\-–]?\s*(\d{1,3})"
                  r"\s*(?:[-–,]\s*(\d{1,3}))?\s*\.?\s*(?:ayə[a-z]*|ayət[a-z]*)?\s*\)")
ROW_REF = re.compile(r"^\W*([^\d,:()]+?)\s*(?:surəsi)?\s*,?\s*(\d{1,3})(?:\s*:\s*(\d{1,3}))?(?:\s*[-,]\s*(\d{1,3}))?\W*$")


def citations(text):
    out = []
    for m in CITE.finditer(text or ''):
        surah = NAMES.get(simple(m.group(1)))
        if not surah:
            continue
        a, b = int(m.group(2)), int(m.group(3) or m.group(2))
        b = max(a, b)
        if 1 <= a <= b <= AYAH_COUNT[surah]:
            out.append((surah, a, b, m.start(), m.end()))
    return out


# ---------------------------------------------------------------- əl qərarları

# Tərcümədəki istinad yazı səhvidir: ərəbcə sitat başqa ayədir (bazada düzəldilənə qədər burada düzəlir).
REF_FIX = {
    (651, 4, 104): (4, 101), (1581, 33, 21): (33, 23), (2265, 33, 21): (33, 23), (2418, 33, 21): (33, 23),
    (3728, 33, 21): (33, 23), (3729, 33, 21): (33, 23),
}
# Ayə sətrinin öz mənbəyi səhvdir.
ROW_FIX = {4: (5, 3, 3), 99: (7, 3, 3), 151: (27, 45, 45)}

# Avtomatın tapa bilmədiyi və ya iki yerdən birini seçə bilmədiyi sitatlar.
ADD = {
    39: [(6, 82), (31, 13)], 62: [(3, 7)], 70: [(14, 25)], 130: [(9, 84)], 131: [(9, 80), (9, 84)], 136: [(4, 51)], 386: [(38, 35)],
    446: [(50, 39)], 517: [(6, 79), (6, 162, 163)], 554: [(6, 79), (6, 162, 163)], 520: [(1, 2)], 602: [(1, 7)], 611: [(3, 128)],
    482: [(33, 21)], 749: [(3, 190, 191)], 770: [(33, 6)], 773: [(9, 80), (9, 84)], 765: [(96, 1)],
    1185: [(26, 214)], 1283: [(48, 2)], 1287: [(48, 2)], 1349: [(48, 2)], 3443: [(48, 2)], 8059: [(48, 2)], 8376: [(48, 2)],
    1331: [(63, 8)], 1874: [(63, 8)], 2466: [(63, 8)], 3031: [(63, 8)], 7510: [(63, 8)],
    1167: [(96, 1, 3)], 1760: [(96, 1, 3)], 1889: [(96, 1, 3)], 2276: [(96, 1, 3)], 7624: [(96, 1, 5)],
    1550: [(3, 172)], 1604: [(3, 172)], 2426: [(3, 172)], 8117: [(3, 172)],
    1507: [(3, 36)], 1631: [(3, 93)], 2215: [(3, 93)], 1652: [(87, 1)],
    1666: [(2, 159, 160)], 1954: [(2, 159, 160)], 1681: [(12, 18), (24, 11), (24, 22)], 2467: [(12, 18), (24, 11), (24, 22)],
    1802: [(1, 2)], 2910: [(1, 2)], 7365: [(1, 2)], 6136: [(1, 2)], 6137: [(1, 2)],
    1805: [(2, 58)], 7657: [(2, 58)], 1838: [(18, 60, 82)], 1839: [(18, 60, 82)], 7674: [(18, 60, 82)], 7675: [(18, 60, 82)],
    1842: [(26, 214)], 1844: [(26, 214)], 1845: [(26, 214), (111, 1, 2)], 2282: [(26, 214), (111, 1, 2)],
    1846: [(31, 34)], 7682: [(31, 34)], 1873: [(54, 15)], 7698: [(54, 15)], 1913: [(5, 117)], 1971: [(6, 158)], 3356: [(6, 158)],
    3357: [(6, 158)], 3377: [(6, 158)], 8523: [(6, 158)], 1499: [(39, 68)],
    2372: [(5, 24)], 2373: [(5, 24)], 2374: [(5, 24)], 2498: [(48, 24), (48, 26)], 2718: [(33, 6)], 7012: [(33, 6)],
    2662: [(3, 77)], 2663: [(3, 77)], 3118: [(3, 77)], 6942: [(3, 77)], 6943: [(3, 77)],
    2873: [(2, 201)], 3254: [(2, 201)], 5491: [(2, 201)], 7358: [(2, 201)], 7586: [(2, 201)], 7587: [(2, 201)],
    3258: [(6, 79), (6, 162, 163)], 5220: [(6, 79), (6, 162, 163)], 3483: [(6, 151), (7, 33)], 8418: [(6, 151), (7, 33)],
    3487: [(112, 1, 4)], 8421: [(112, 1, 4)], 3676: [(4, 171)], 3741: [(4, 171)], 8573: [(4, 171)],
    3972: [(50, 30)], 4026: [(27, 80), (35, 22), (35, 18)], 5182: [(30, 30)], 5867: [(14, 25)], 7672: [(12, 110)], 7881: [(7, 44)],
    8102: [(22, 2)], 5452: [(33, 23)], 5203: [(38, 35)], 1879: [(74, 1, 5)], 2314: [(60, 10)], 2492: [(60, 10)],
    # «Bəqərə surəsinin axırındakı ayətlər (riba haqqında) nazil olanda…»
    2583: [(2, 275, 279)], 2704: [(2, 275, 279)], 2837: [(2, 275, 279)], 2858: [(2, 275, 279)], 6994: [(2, 275, 279)],
    # Son iki ayə: Bəqərə 285–286. Ali-İmranın son ayələri: hədisin başqa rəvayətində 190-cı ayədən başlayır.
    1812: [(2, 285, 286)], 3221: [(2, 285, 286)], 7568: [(2, 285, 286)], 8036: [(2, 285, 286)],
    748: [(3, 190, 200)], 6383: [(3, 190, 200)], 712: [(2, 136), (3, 52), (3, 64)],
}

# Sitat deyil: hədisin öz sözü ayənin bir parçası ilə təsadüfən üst-üstə düşür.
DROP = {(1800, 39, 75), (1848, 4, 36), (1876, 46, 30), (3128, 9, 36), (7703, 75, 1)}
# «نزل» sözü ayədən danışmır («مما أنزل عليه», «فنزلت فأوترت»).
NOT_REVEALED = {(1869, 5, 67), (482, 33, 21), (7684, 33, 37)}
# Qısa sitat (üç söz) avtomatın həddindən aşağıdır, hədis isə «bu ayə nazil olanda» ilə başlayır.
ALSO_REVEALED = {(1185, 26, 214), (1842, 26, 214), (1844, 26, 214), (1845, 26, 214), (2282, 26, 214), (2283, 26, 214), (1879, 74, 1), (7701, 74, 1),
                 (2583, 2, 275), (2704, 2, 275), (2837, 2, 275), (2858, 2, 275), (6994, 2, 275)}

# Hədisdə surənin özü danışılır (qiraəti, fəziləti, nazil olması): surə səviyyəsində bağlantı.
SURAH = {
    314: [5], 519: [1], 521: [1], 522: [1], 526: [77], 527: [52], 528: [50], 529: [23], 570: [85, 86, 87, 91, 92], 647: [62, 63],
    648: [62, 88], 649: [32, 76], 650: [32, 76, 62, 63], 763: [53], 764: [84], 765: [84, 96], 776: [1], 994: [9],
    1054: [52], 1072: [109, 112], 1352: [112, 113, 114], 1574: [98], 1648: [1], 1652: [87], 1766: [33], 1767: [33], 1768: [54], 1783: [25],
    1786: [48], 1787: [18], 1795: [53], 1796: [84], 1797: [84, 96], 1800: [1], 1801: [1], 1803: [1], 1804: [2, 3],
    1833: [9], 1865: [48], 1870: [53], 1876: [72], 1879: [74], 1880: [73], 1883: [84, 96], 1884: [84], 1890: [84, 96], 1891: [98],
    1892: [112], 1893: [112], 1894: [112], 1895: [112, 113, 114], 1896: [113, 114], 2173: [87], 2208: [24], 2391: [9, 8, 59],
    2394: [59], 2566: [48], 2622: [9], 2624: [9], 2775: [77], 2912: [112, 113, 114],
    3228: [112, 113, 114], 3403: [102], 3526: [98], 5227: [62, 88], 5234: [53], 5318: [112, 113, 114], 5655: [98],
    6134: [87], 6136: [1], 6143: [77], 6145: [50], 6146: [23], 6212: [85, 86, 87, 91, 92], 6213: [87, 91, 92], 6262: [62, 88],
    6263: [32, 76, 62, 63], 6264: [32, 76], 6403: [38], 6405: [84], 6406: [84, 96], 6407: [84], 6718: [52], 6893: [65],
    7107: [24], 7305: [77], 7306: [77], 7574: [112, 113, 114], 7628: [54], 7631: [33], 7639: [18], 7643: [25], 7645: [12], 7647: [48],
    7654: [1], 7656: [2, 3], 7671: [9], 7702: [74, 96], 7708: [110], 7710: [112], 7711: [113, 114], 7799: [87], 8134: [12, 16],
    8141: [98], 8182: [62], 8336: [102],
}
WEAK_BOOK = 'my1b35'
PREFACE_BOOK = 'c1mu1'  # müəllifin müqəddiməsi: ayələr oradakı hədislərin babı deyil, mətnin öz dəlilləridir


# ---------------------------------------------------------------- hesablama

def verse_rows():
    """Baba ayrıca sətir kimi qoyulmuş ayələr: mənbə sahəsi yalnız istinaddır («Bəqərə 2:254», «(Zuxruf, 43)»)."""
    out = {}
    for h in hadiths:
        source = (h['source'] or '').strip()
        if h['id'] in ROW_FIX:
            out[h['id']] = [ROW_FIX[h['id']]]
            continue
        if not source or len(source) >= 60 or volume(h) in ('sr1', 'my1'):
            continue
        m = ROW_REF.match(source.replace('’', "'").replace('–', '-'))
        surah = m and NAMES.get(simple(m.group(1)))
        if not surah:
            continue
        first, second, last = m.group(2), m.group(3), m.group(4)
        a = int(second or first)
        if second and int(first) != surah:
            sys.exit(f"{h['id']}: mənbənin surə nömrəsi adına uyğun deyil: {source}")
        b = int(last or a)
        if not 1 <= a <= b <= AYAH_COUNT[surah]:
            sys.exit(f"{h['id']}: mənbə yanlışdır: {source}")
        out[h['id']] = [(surah, a, b)]
    return out


ROWS = verse_rows()
REVEALED = re.compile('نزل')
REVEALED_AFTER = re.compile(r'[^{.]{0,60}?(?:nazil\s+(?:ol|ed|et)|\bindir)', re.I)
REVEALED_BEFORE = re.compile(r'(?:nazil\s+(?:ol|ed|et)\w*|indir\w*)[^{"]{0,30}$', re.I)
# Bab ayəsi: müəllif onu hədisin nömrəsindən (isnaddan) əvvəl yazır — sitat deyil, babın öz ayəsidir.
NUMBER_AZ = re.compile(r'(?:^|\n)\s*-?\s*\d{1,4}\s*\.\s*\S')
NUMBER_AR = re.compile(r'(?:^|\n)\s*-?\s*[٠-٩]{1,4}\s*-')


def head_length(text, number):
    """Mətnin hədis nömrəsinə qədərki (bab ayələrinin yazıldığı) hissəsi."""
    m = number.search(text)
    return m.start() if m else 0


def merge(refs):
    """Eyni surənin üst-üstə düşən və ya bitişik aralıqlarını birləşdirir."""
    out = []
    for c, a, b in sorted(set(refs)):
        if out and out[-1][0] == c and a <= out[-1][2] + 1:
            out[-1] = (c, out[-1][1], max(b, out[-1][2]))
        else:
            out.append((c, a, b))
    return out


def direct_links(h):
    """({(surə, ilk, son): 'revelation' | 'quote'}, [babın ayələri]) — hədisin öz mətnindən."""
    hid, found, head, revealed = h['id'], [], [], set()
    text_az, text_ar = h['text_az'] or '', h['text_ar'] or ''
    split_az, split_ar = head_length(text_az, NUMBER_AZ), head_length(text_ar, NUMBER_AR)
    for field in ('text_az', 'note'):
        text = h.get(field) or ''
        for c, a, b, at, end in citations(text):
            if (hid, c, a) in REF_FIX:
                c, a = REF_FIX[(hid, c, a)]
                b = a
            if field == 'text_az' and at < split_az:
                head.append((c, a, b))
                continue
            found.append((c, a, b))
            opening = max(text.rfind('{', 0, at), text.rfind('"', 0, max(0, at - 3)), text.rfind('“', 0, at))
            before = re.sub(r'\s+', ' ', text[max(0, opening - 70):opening]) if opening >= 0 else ''
            if field == 'text_az' and (REVEALED_AFTER.match(re.sub(r'\s+', ' ', text[end:end + 70])) or REVEALED_BEFORE.search(before)):
                revealed.add((c, a, b))
    if volume(h) != 'c1':  # 1-ci cilddə tək {…} hədis sözüdür, sitat deyil — orada yalnız istinad və ADD
        for s, e in quran_quotes(text_ar):
            for _, _, _, places in quran_matches(text_ar[s:e]):
                if len(places) == 1:
                    (head if s < split_ar else found).append(places[0])
    found += [(r[0], r[1], r[-1] if len(r) == 3 else r[1]) for r in ADD.get(hid, ())]
    found = merge(f for f in found if (hid, f[0], f[1]) not in DROP)
    # Nazilolma: ərəbcədə sitatdan dərhal əvvəl «نزلت / أنزل الله», tərcümədə «nazil oldu».
    for s, e, _, places in quran_matches(text_ar):
        if s >= split_ar and REVEALED.search(norm(text_ar[max(0, s - 75):s])):
            revealed |= set(places)

    def is_revealed(f):
        if (hid, f[0], f[1]) in NOT_REVEALED:
            return False
        return (hid, f[0], f[1]) in ALSO_REVEALED or any(f[0] == c and a <= f[2] and b >= f[1] for c, a, b in revealed)

    return {f: 'revelation' if is_revealed(f) else 'quote' for f in found}, merge(head)


links = {}  # (hədis, surə, ilk, son) → növ; surə səviyyəsində ilk = son = None


def is_hadith(h):
    """Muheymin cildlərində müqəddimə, tərcüməçi izahı və yalnız ayələrdən ibarət sətirlər də var — onlar hədis deyil."""
    if h['id'] in ROWS or chapters[h['chapter_slug']]['book_slug'] == WEAK_BOOK:
        return False
    text = h['text_az'] or ''
    return family(h) != 'c' or bool(NUMBER_AZ.search(text)) or 'danışdı' in text


usable = [h for h in hadiths if is_hadith(h)]
usable_ids = {h['id'] for h in usable}


def covers(hid, c, a=None, b=None):
    """Hədisin bu surəyə (və ya aralığa) artıq bağlantısı varmı."""
    return any(k[0] == hid and k[1] == c and k[2] is not None and (a is None or (k[2] <= b and k[3] >= a)) for k in by_hadith[hid])


by_hadith = collections.defaultdict(set)


def put(hid, c, a, b, kind):
    links.setdefault((hid, c, a, b), kind)
    by_hadith[hid].add((hid, c, a, b))


heads = {}
for h in usable:
    direct, heads[h['id']] = direct_links(h)
    for (c, a, b), kind in direct.items():
        put(h['id'], c, a, b, kind)

# Müəllifin babı: babdakı ayə sətirləri və ilk hədisin başındakı ayələr → həmin babın hədisləri.
leaves = collections.defaultdict(list)
for h in hadiths:
    leaves[(h['chapter_slug'], h.get('sub_chapter_slug') or '')].append(h['id'])
for members in leaves.values():
    head = merge(r for hid in members for r in [*ROWS.get(hid, ()), *heads.get(hid, ())])
    for hid in members:
        if hid in usable_ids and chapters[H[hid]['chapter_slug']]['book_slug'] != PREFACE_BOOK:
            for c, a, b in head:
                if not covers(hid, c, a, b):
                    put(hid, c, a, b, 'chapter')

# Surə babları («Bəqərə surəsi haqqında gələnlər babı») və surənin adı çəkilən hədislər.
SURAH_CHAPTER = re.compile(r'^(.+?)\s+sur(?:ə|e)(?:si|sinin|ləri|leri)\b')
for h in usable:
    chapter = chapters[h['chapter_slug']]
    surahs = list(SURAH.get(h['id'], ()))
    if chapter['book_slug'] in ('c4qu1', 'sr1b31', 'my1b11'):
        m = SURAH_CHAPTER.match(chapter['name'].strip())
        for part in re.split(r'\s+(?:və|ve)\s+', re.sub(r'\s*\([^)]*\)', '', m.group(1))) if m else ():
            surah = 112 if 'huvallahu' in part else NAMES.get(simple(part))
            if not surah:
                sys.exit(f"bab adı tanınmadı: {chapter['name']}")
            surahs.append(surah)
    for surah in surahs:
        if not covers(h['id'], surah):
            put(h['id'], surah, None, None, 'surah')

# Muheymin eyni hədisi bir neçə babda təkrarlayır: ayənin siyahısında yalnız biri görünməlidir (hədisdə hamısı bağlı qalır).
shingles = {}
for hid in {k[0] for k in links}:
    ws = [w for w, _, _ in tokens(H[hid]['text_ar'] or '')] or simple(H[hid]['text_az'] or '').split()
    shingles[hid] = {tuple(ws[i:i + 3]) for i in range(max(1, len(ws) - 2))}


def same(a, b):
    x, y = shingles[a], shingles[b]
    return len(x & y) >= 0.8 * min(len(x), len(y)) and len(x & y) >= 0.5 * max(len(x), len(y))


RANK = {'revelation': 0, 'quote': 1, 'surah': 2, 'chapter': 3}
repeats = set()
groups = collections.defaultdict(list)
for key in links:
    groups[(key[1], key[2], key[3], family(H[key[0]]))].append(key)
for keys in groups.values():
    keys.sort(key=lambda k: (RANK[links[k]], chapters[H[k[0]]['chapter_slug']]['book_slug'] != 'c4qu1', k[0]))
    kept = []
    for key in keys:
        if any(same(key[0], other[0]) for other in kept):
            repeats.add(key)
        else:
            kept.append(key)

result = [dict(hadith_id=k[0], chapter_no=k[1], verse_no=k[2], verse_end=k[3] if k[3] != k[2] else None, kind=kind, is_repeat=k in repeats)
          for k, kind in links.items()]
result.sort(key=lambda r: (r['chapter_no'], r['verse_no'] or 0, r['verse_end'] or 0, r['hadith_id']))

os.makedirs(OUT, exist_ok=True)
with open(f'{OUT}/links.json', 'w', encoding='utf-8') as f:
    json.dump(result, f, ensure_ascii=False, indent=0)


def lit(v):
    return 'null' if v is None else 'true' if v is True else 'false' if v is False else str(v) if isinstance(v, int) else "'" + v + "'"


with open(f'{OUT}/links_seed.sql', 'w', encoding='utf-8') as f:
    f.write('-- tools/hadith-links/build_links.py yaradıb. Əl ilə (admin) yazılmış sətirlərə toxunmur: yalnız öz sətirlərini yeniləyir.\n'
            "begin;\ndelete from public.hadith_verse_link where created_by is null;\n"
            'insert into public.hadith_verse_link (hadith_id, chapter_no, verse_no, verse_end, kind, is_repeat, created_by)\n'
            'select v.hadith_id, v.chapter_no, v.verse_no::int, v.verse_end::int, v.kind, v.is_repeat, null\nfrom (values\n')
    f.write(',\n'.join('  (' + ', '.join(lit(r[c]) for c in ('hadith_id', 'chapter_no', 'verse_no', 'verse_end', 'kind', 'is_repeat')) + ')'
                       for r in result))
    f.write('\n) as v(hadith_id, chapter_no, verse_no, verse_end, kind, is_repeat)\n'
            'join public.hadith h on h.id = v.hadith_id\non conflict do nothing;\ncommit;\n')

kinds = collections.Counter(r['kind'] for r in result)
verses = {(r['chapter_no'], v) for r in result if r['verse_no'] for v in range(r['verse_no'], (r['verse_end'] or r['verse_no']) + 1)}
print(f"{len(result)} bağlantı ({dict(kinds)}), {len({r['hadith_id'] for r in result})} hədis, {len(verses)} ayə, "
      f"{len({r['chapter_no'] for r in result})} surə, {len(repeats)} təkrar, {len(ROWS)} ayə sətri")
if PRINT:
    for r in result:
        h = H[r['hadith_id']]
        where = f"{r['chapter_no']}:{r['verse_no'] or '*'}" + (f"-{r['verse_end']}" if r['verse_end'] else '')
        print(where, r['kind'], '(təkrar)' if r['is_repeat'] else '', h['id'], volume(h), re.sub(r'\s+', ' ', h['text_az'])[:110], sep=' | ')
