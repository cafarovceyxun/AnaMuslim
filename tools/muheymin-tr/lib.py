"""Ortaq köməkçilər: mənbə, mənbə sətri lüğəti, hissə faylları."""
import json, re, unicodedata
from pathlib import Path
DIR = Path(__file__).resolve().parent
OUT = DIR / "out"
EXTERNAL = ("c1", "c6")  # 2026-11-25: 1-ci cildin qalanını istifadəçi Gemini (Antigravity) ilə çevirir — buradakı hazır hissələr qalır
NEXT_ORDER = ("c5", "c7", "c4", "c3")  # 2026-11-26: «3-cü cildi keç, 5-dən davam»; 2026-11-29: «Gemini 6-nı edib, sən 7-ni et» — 6-cı cild EXTERNAL-dadır
HELD_BOOKS = {"c1im2"}  # istifadəçinin qərarı (2026-11-23): İman kitabı hələlik saxlanılır


def load():
    return json.loads((OUT / "source.json").read_text(encoding="utf-8"))


def clean(t):
    t = unicodedata.normalize("NFKC", t or "") if re.search(r"[ﭐ-﷿ﹰ-﻿]", t or "") else (t or "")
    t = re.sub(r"[​-‍﻿‪-‮]", "", t).replace("\r\n", "\n").replace("\r", "\n")
    t = re.sub(r"[ \t]+\n", "\n", t)
    return re.sub(r"\n{3,}", "\n\n", t).strip()


SRC = [(a, b) for a, b in (l.split("=") for l in """Əbu Bəkr ibn əbi Şeybə=Ebu Bekir b. Ebi Şeybe
Əbu Bəkr ibn Əbi Şeybə=Ebu Bekir b. Ebi Şeybe
ibn əbi Şeybə=İbn Ebi Şeybe
İbn əbi Şeybə=İbn Ebi Şeybe
ibn Əbi Şeybə=İbn Ebi Şeybe
İshaq ibn Rahaveyh=İshak b. Rahuye
İshaq ibn Rahuyə=İshak b. Rahuye
Abd ibn Humeyd=Abd b. Humeyd
Abdullah ibnul-Mubarək=Abdullah b. el-Mübarek
İsmayıl ibn Cəfər=İsmail b. Cafer
ibnul-Mubarək=İbnü'l-Mübarek
İbnul-Mubarək=İbnü'l-Mübarek
ibnul-Carud=İbnü'l-Carud
ibnul-Cə'd=İbnü'l-Ca'd
Əbu Davud=Ebu Davud
Əbu Yə'lə=Ebu Ya'la
Əbu Yə’lə=Ebu Ya'la
Əbu Avanə=Ebu Avane
Əbu Nuaym=Ebu Nuaym
ibn Macə=İbn Mace
İbn Macə=İbn Mace
ibn Xuzeymə=İbn Huzeyme
İbn Xuzeymə=İbn Huzeyme
ibn Hibban=İbn Hibban
İbn Hibban=İbn Hibban
Əhməd=Ahmed
Buxari=Buhari
Muslim=Müslim
Müslim=Müslim
Məlik=Malik
Humeydi=Humeydi
Tayəlisi=Tayalisi
Darimi=Darimi
Nəsai=Nesai
Tirmizi=Tirmizi
Beyhaqi=Beyhaki
Bəzzar=Bezzar
Tabarani=Taberani
Şafii=Şafii
"Ədəbul-mufrad"-da=el-Edebü'l-Müfred'de
"əş-Şəməil"-də=eş-Şemail'de
"ət-Təvhid"-də=et-Tevhid'de
"Tövhid"-də=et-Tevhid'de
“Tövhid”-də=et-Tevhid'de
"Zühd"-də=ez-Zühd'de
"əz-Zuhd"-də=ez-Zühd'de
rəvayət etmişdir=rivayet etmiştir
tə'liq olaraq=ta'lik olarak
və=ve""".splitlines())]
SRC.sort(key=lambda p: -len(p[0]))
SURAH = dict(zip("Fatihə Bəqərə Ali-İmran Nisə Nisa Maidə Ən'am Əraf Ə'raf Ənfal Bəraə Tövbə Yunus Hud Yusuf Ra'd İbrahim Hicr Nəhl İsra Kəhf Məryəm Taha Ənbiya Həcc Muminun Nur Furqan Şuara Nəml Qasas Ankəbut Rum Loğman Səcdə Əhzab Səbə Fatir Yasin Saffət Sad Zumər Ğafir Fussilət Şura Zuxruf Duxan Casiyə Əhqaf Muhəmməd Fəth Hucurat Qaf Zariyat Tur Nəcm Qəmər ər-Rahmən Vaqiə Hədid Mucadələ Həşr Mumtəhənə Saff Cumə Munafiqun Təğabun Talaq Təhrim Mulk Qələm Haqqə Məaric Nuh Cin Muzzəmmil Muddəssir Qiyamət İnsan Mursəlat Nəbə Naziat Əbəsə Təkvir İnfitar Mutaffifin İnşiqaq Buruc Tariq Ə'la Ğaşiyə Fəcr Bələd Şəms Leyl Duha Şərh Tin Ələq Qədr Beyyinə Zəlzələ Adiyat Qariə Təkasur Əsr Huməzə Fil Qureyş Maun Kövsər Kafirun Nəsr Məsəd İxlas Fələq Nas".split(),
                 "Fatiha Bakara Âl-i_İmran Nisa Nisa Maide En'am A'raf A'raf Enfal Berae Tevbe Yunus Hud Yusuf Ra'd İbrahim Hicr Nahl İsra Kehf Meryem Taha Enbiya Hac Mü'minun Nur Furkan Şuara Neml Kasas Ankebut Rum Lokman Secde Ahzab Sebe Fatır Yasin Saffat Sad Zümer Gafir Fussilet Şura Zuhruf Duhan Casiye Ahkaf Muhammed Fetih Hucurat Kaf Zariyat Tur Necm Kamer er-Rahman Vakıa Hadid Mücadele Haşr Mümtehine Saff Cuma Münafikun Tegabün Talak Tahrim Mülk Kalem Hakka Mearic Nuh Cin Müzzemmil Müddessir Kıyamet İnsan Mürselat Nebe Naziat Abese Tekvir İnfitar Mutaffifin İnşikak Buruc Tarık A'la Gaşiye Fecr Beled Şems Leyl Duha Şerh Tin Alak Kadir Beyyine Zilzal Adiyat Karia Tekasür Asr Hümeze Fil Kureyş Maun Kevser Kafirun Nasr Mesed İhlas Felak Nas".split()))


def source_auto(s):
    """Mənbə sətrini lüğətlə çevirir; bütün sözlər tanınmırsa None (agent çevirir)."""
    s = clean(s)
    m = re.fullmatch(r"([^\d,]+?)[ ,]+(\d[\d:\-– ,]*)\.?", s.replace("’", "'"))
    if m and m.group(1) in SURAH:
        return s.replace("’", "'").replace(m.group(1), SURAH[m.group(1)].replace("_", " "))
    out, i = "", 0
    while i < len(s):
        for a, b in SRC:
            if s.startswith(a, i) and not (i + len(a) < len(s) and s[i + len(a)].isalpha()):
                out += b; i += len(a); break
        else:
            if s[i].isalpha() or s[i] in "\"“”*":
                return None
            out += s[i]; i += 1
    return out


PAT = re.compile(r"^=== (\d+)[ \t]*$", re.M)


def parse(text):
    parts = PAT.split(text)
    res = {}
    for i in range(1, len(parts), 2):
        seg = re.split(r"^--- (SRC|NOTE|FLAG)[ \t]*$", parts[i + 1], flags=re.M)
        r = {"text": seg[0].strip()}
        for j in range(1, len(seg), 2):
            r[seg[j].lower()] = seg[j + 1].strip()
        res[int(parts[i])] = r
    return res
