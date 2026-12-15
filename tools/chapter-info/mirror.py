#!/usr/bin/env python3
"""Surə məlumatı (chapter info) — `api.alfaazplus.com` → öz storage-ımız (public `chapter-info` bucket-i).

    python3 mirror.py bucket   # bucket-i yaradır (bir dəfə; təkrar işə salmaq zərərsizdir)
    python3 mirror.py publish  # serverdə 114 surə × (en, ar) çəkir, yoxlayır, storage-a yazır
    python3 mirror.py verify   # ictimai URL-lərdən 228 faylı oxuyub yoxlayır (Mac-dan)

Niyə: upstream Cloudflare arxasındadır və Azərbaycandan TLS anında kəsilir (2026-12-14: `Connection reset by
peer`, həm simulyator, həm Mac curl) — keşi olmayan istifadəçi surə məlumatı əvəzinə xam şəbəkə xətası görürdü.
Upstream-i ona görə **serverdən** (Frankfurt) çəkirik; Mac-dan çəkmək alınmır.

Upstream yalnız iki dil verir (`en` — Tafsir Ibn Ashur-dan uyğunlaşdırılıb, `ar` — İbn Aşurun «ət-Təhrir vət-Tənvir»-i);
başqa dil istəyəndə ingiliscəni qaytarır, `language_code`-u isə həmişə `null`-dur. Güzgüdə `language_code`
doldurulur — tətbiq mətnin istiqamətini (ərəbcə RTL) ondan götürür. Fayl forması upstream cavabı ilə eynidir
(`ChapterInfoApiResponse`), yol: `v1/<dil>/<surə>.json`.

Server: `ssh -i ~/.ssh/oracle_cafarovceyxun ubuntu@130.61.171.105`. service_role açarı yalnız serverdə oxunur,
curl-ə stdin-dən verilir (`-K -`) və heç vaxt çap olunmur.
"""
import json
import os
import subprocess
import sys
import urllib.request

SSH = ['ssh', '-i', os.path.expanduser('~/.ssh/oracle_cafarovceyxun'), 'ubuntu@130.61.171.105']
PSQL = 'sudo docker exec -i supabase-db psql -U postgres -d postgres -v ON_ERROR_STOP=1 -X -q'
HOST = 'https://anamuslim.cafarovceyxun.com'
BUCKET = 'chapter-info'
VERSION = 'v1'
LANGUAGES = ('en', 'ar')
CHAPTERS = range(1, 115)
PUBLIC = f'{HOST}/storage/v1/object/public/{BUCKET}/{VERSION}/'

# Serverdə işləyir (bash -s). Hər addım yoxlanır; bir fayl da əskik/qısa olsa heç nə yüklənmir.
REMOTE = r'''
set -euo pipefail
W=$(mktemp -d)
trap 'rm -rf "$W"' EXIT
for lang in __LANGS__; do
  mkdir -p "$W/$lang"
  for n in $(seq 1 114); do
    curl -sf --retry 3 --retry-delay 2 --max-time 30 \
      "https://api.alfaazplus.com/quran/chapters/$n/info?language=$lang" -o "$W/$lang/$n.raw"
  done
done
python3 - "$W" __LANGS__ <<'PY'
import json, sys
w, langs = sys.argv[1], sys.argv[2:]
for lang in langs:
    for n in range(1, 115):
        d = json.load(open(f"{w}/{lang}/{n}.raw", encoding="utf-8"))
        ci = d["chapter_info"]
        text = ci.get("text") or ci.get("short_text") or ""
        if len(text) < 200:
            sys.exit(f"{lang}/{n}: mətn çox qısadır ({len(text)})")
        if lang == "ar" and not any("؀" <= c <= "ۿ" for c in text[:500]):
            sys.exit(f"ar/{n}: ərəbcə deyil — upstream ingiliscəyə düşüb?")
        ci["language_code"] = lang
        json.dump(d, open(f"{w}/{lang}/{n}.json", "w", encoding="utf-8"), ensure_ascii=False, separators=(",", ":"))
print("yoxlandı:", len(langs) * 114, "fayl")
PY
KEY=$(sudo grep -E "^SERVICE_ROLE_KEY=" /opt/supabase/.env | cut -d= -f2-)
fail=0
for lang in __LANGS__; do
  for n in $(seq 1 114); do
    code=$(printf 'header = "Authorization: Bearer %s"\nheader = "apikey: %s"\n' "$KEY" "$KEY" | \
      curl -K - -s -o /dev/null -w "%{http_code}" -X POST -H "x-upsert: true" \
        -H "Cache-Control: max-age=604800" -H "Content-Type: application/json" \
        --data-binary @"$W/$lang/$n.json" \
        "__HOST__/storage/v1/object/__BUCKET__/__VERSION__/$lang/$n.json")
    [ "$code" = 200 ] || { echo "FAIL $lang/$n: HTTP $code"; fail=1; }
  done
done
[ $fail = 0 ] && echo "yükləndi: hamısı HTTP 200"
exit $fail
'''


def remote(script: str) -> None:
    script = (script.replace('__LANGS__', ' '.join(LANGUAGES)).replace('__HOST__', HOST)
              .replace('__BUCKET__', BUCKET).replace('__VERSION__', VERSION))
    # Skript əvvəl fayla yazılır: `bash -s` ilə stdin-dən işləsə, içindəki əmrlər (curl, sudo) skriptin
    # qalanını stdin kimi oxuya bilər.
    wrapper = 'f=$(mktemp) && cat > "$f" && bash "$f"; rc=$?; rm -f "$f"; exit $rc'
    result = subprocess.run(SSH + [wrapper], input=script, text=True)
    if result.returncode != 0:
        sys.exit('serverdə alınmadı')


def bucket() -> None:
    """Public bucket, siyasətsiz: oxu public URL ilə hamıya, yazma yalnız service_role (`wbw`/`tts` kimi)."""
    sql = (f"insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types) "
           f"values ('{BUCKET}', '{BUCKET}', true, 1048576, array['application/json']) on conflict (id) do nothing;")
    subprocess.run(SSH + [PSQL], input=sql, text=True, check=True)
    print(f'bucket `{BUCKET}` hazırdır')


def verify() -> None:
    bad = 0
    for lang in LANGUAGES:
        for n in CHAPTERS:
            try:
                with urllib.request.urlopen(f'{PUBLIC}{lang}/{n}.json', timeout=30) as r:
                    ci = json.load(r)['chapter_info']
                ok = ci.get('language_code') == lang and len(ci.get('text') or '') >= 200
            except Exception as e:  # noqa: BLE001 — hər faylın nəticəsi ayrıca çap olunur
                ok, ci = False, {'error': str(e)}
            if not ok:
                bad += 1
                print(f'FAIL {lang}/{n}: {str(ci)[:120]}')
    total = len(LANGUAGES) * len(CHAPTERS)
    print(f'{total - bad}/{total} fayl düzdür')
    if bad:
        sys.exit(1)


if __name__ == '__main__':
    {'bucket': bucket, 'publish': lambda: remote(REMOTE), 'verify': verify}[sys.argv[1]]()
