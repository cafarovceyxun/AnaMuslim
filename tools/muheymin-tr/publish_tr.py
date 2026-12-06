"""Türkcə tərcüməni bazaya yazmaq üçün SQL (2026-12-07).

  python3 publish_tr.py            # ~/Desktop/tercümə/Muheymin-turkce.json → out/publish_tr.sql

Yazılan sütunlar: `hadith.text_tr/source_tr/note_tr`, cild/kitab/bab/alt-bab `name_tr`. Azərbaycanca və ərəbcə
sütunlara toxunulmur. Təkrar işlədilə bilər (eyni dəyəri yenidən yazır). Tətbiq türkcəni yalnız türkcə
interfeysdə, istifadəçi xəbərdarlığı qəbul edəndən sonra göstərir.
"""
import json
from pathlib import Path
import lib

EXPORT = Path.home() / "Desktop/tercümə/Muheymin-turkce.json"
OUT = lib.OUT / "publish_tr.sql"
TABLE = {"v": "hadith_volume", "b": "hadith_book", "c": "hadith_chapter", "s": "hadith_sub_chapter"}


def q(s):
    s = (s or "").strip()
    if not s:
        return "null"
    assert "$q$" not in s
    return "$q$" + s + "$q$"


def main():
    ex = json.loads(EXPORT.read_text(encoding="utf-8"))
    assert all(h["status"] == "hazır" for h in ex["hadiths"]), "hazır olmayan sətir var"
    out = ["begin;"]
    for h in ex["hadiths"]:
        out.append(f"update public.hadith set text_tr = {q(h['text_tr'])}, source_tr = {q(h['source_tr'])}, "
                   f"note_tr = {q(h['note_tr'])} where id = {int(h['id'])};")
    for t in ex["titles"]:
        kind, slug = t["key"].split(":", 1)
        out.append(f"update public.{TABLE[kind]} set name_tr = {q(t['tr'])} where slug = $s${slug}$s$;")
    out += ["select 'hadith', count(text_tr) from public.hadith union all "
            "select 'volume', count(name_tr) from public.hadith_volume union all "
            "select 'book', count(name_tr) from public.hadith_book union all "
            "select 'chapter', count(name_tr) from public.hadith_chapter union all "
            "select 'sub', count(name_tr) from public.hadith_sub_chapter;", "commit;"]
    OUT.write_text("\n".join(out) + "\n", encoding="utf-8")
    print(f"{len(ex['hadiths'])} hədis, {len(ex['titles'])} başlıq → {OUT}")


if __name__ == "__main__":
    main()
