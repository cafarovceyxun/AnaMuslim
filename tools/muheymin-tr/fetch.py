#!/usr/bin/env python3
"""Canlı bazadan (yalnız oxu, anon açar) Muheyminin tam nüsxəsini çəkir → out/source.json.

İstifadə: python3 tools/muheymin-tr/fetch.py
Tərcümə bu nüsxəyə bağlıdır: hər sətrin `sha` dəyəri var, baza sonradan dəyişərsə `status.py` köhnələni göstərir.
"""
import hashlib, json, re, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "tts"))
from fetch import _get  # noqa: E402  (anon açar tools/tts/config.py-dədir)

OUT = Path(__file__).resolve().parent / "out"
TABLES = {"volumes": ("hadith_volume", "slug"), "books": ("hadith_book", "slug"),
          "chapters": ("hadith_chapter", "slug"), "subs": ("hadith_sub_chapter", "slug"), "hadiths": ("hadith", "id")}


def pages(table, order):
    rows = []
    while True:
        page = _get(f"{table}?select=*&order={order}.asc&limit=500&offset={len(rows)}")
        rows += page
        if len(page) < 500:
            return rows


def main():
    d = {k: pages(*v) for k, v in TABLES.items()}
    d["hadiths"] = [h for h in d["hadiths"] if re.match(r"c[1-7]", h["chapter_slug"] or "")]
    for h in d["hadiths"]:
        h["sha"] = hashlib.sha256("\x1f".join(h.get(f) or "" for f in ("text_ar", "text_az", "source", "note")).encode()).hexdigest()[:12]
        h.pop("updated_at", None)
    OUT.mkdir(exist_ok=True)
    (OUT / "source.json").write_text(json.dumps(d, ensure_ascii=False, indent=1), encoding="utf-8")
    print({k: len(v) for k, v in d.items()})


if __name__ == "__main__":
    main()
