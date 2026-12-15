#!/usr/bin/env python3
"""Üçüncü tərəf resurslarının öz storage-ımızdakı güzgüsü (public `inventory` bucket-i).

    python3 mirror.py bucket   # bucket-i yaradır (bir dəfə; təkrar işə salmaq zərərsizdir)
    python3 mirror.py publish  # faylları serverdə orijinaldan çəkir və storage-a yazır
    python3 mirror.py verify   # Mac-dan: ölçü orijinalla eynidirmi, kiçik fayllarda sha256 da

Niyə: oxucunun atlası və sözbəsöz (WBW) vaxt cədvəli `AlfaazPlus/QuranAppInventory` GitHub reposundan, WBW surə
səsləri isə tanımadığımız `dabatase/wbw_a1` hesabının release-indən gəlirdi — onlar silinsə/dəyişsə funksiya
səssizcə ölür. Tətbiq indi əvvəl buradan oxuyur, alınmasa orijinala düşür (`InventoryMirror`).

Yollar `InventoryMirror.kt` ilə eyni olmalıdır:
    alfaazplus/<QuranAppInventory master-dəki yol>   (atlas/…, wbw_timings/…)
    wbw_a1/v1/<NNN>.webm                             (114 surə, ≈504 MB, ən böyüyü 42 MB < 50 MB limit)

Güzgülənməyən: tək söz klipləri (`audio.qurancdn.com/wbw/…`, 77 min+ fayl) — orijinaldan qalır.
Server: `ssh -i ~/.ssh/oracle_cafarovceyxun ubuntu@130.61.171.105`. service_role açarı yalnız serverdə oxunur,
curl-ə stdin-dən verilir (`-K -`) və heç vaxt çap olunmur.
"""
import hashlib
import os
import subprocess
import sys
import urllib.request

SSH = ['ssh', '-i', os.path.expanduser('~/.ssh/oracle_cafarovceyxun'), 'ubuntu@130.61.171.105']
PSQL = 'sudo docker exec -i supabase-db psql -U postgres -d postgres -v ON_ERROR_STOP=1 -X -q'
HOST = 'https://anamuslim.cafarovceyxun.com'
BUCKET = 'inventory'
PUBLIC = f'{HOST}/storage/v1/object/public/{BUCKET}/'

ALFAAZ_RAW = 'https://raw.githubusercontent.com/AlfaazPlus/QuranAppInventory/master/'
ALFAAZ_FILES = [
    'atlas/dk_indopak/6x.zip',
    'atlas/dk_indopak_v2/6x.zip',
    'atlas/uthmani/6x.zip',
    'wbw_timings/wbw_a1.json.gz',
]
WBW_AUDIO = 'https://github.com/dabatase/wbw_a1/releases/download/v1/'


def entries():
    """(orijinal URL, bucket-dəki yol, Content-Type)."""
    for path in ALFAAZ_FILES:
        ctype = 'application/zip' if path.endswith('.zip') else 'application/gzip'
        yield ALFAAZ_RAW + path, 'alfaazplus/' + path, ctype
    for n in range(1, 115):
        name = f'{n:03d}.webm'
        yield WBW_AUDIO + name, 'wbw_a1/v1/' + name, 'video/webm'


def remote_script() -> str:
    lines = [
        'set -euo pipefail',
        'W=$(mktemp -d)',
        "trap 'rm -rf \"$W\"' EXIT",
        'KEY=$(sudo grep -E "^SERVICE_ROLE_KEY=" /opt/supabase/.env | cut -d= -f2-)',
        'fail=0',
        'up() {  # orijinal, yol, tip',
        '  f="$W/file"',
        '  curl -sfL --retry 3 --retry-delay 2 --max-time 600 "$1" -o "$f" || { echo "FAIL endirmə $2"; fail=1; return; }',
        '  [ -s "$f" ] || { echo "FAIL boş $2"; fail=1; return; }',
        '  code=$(printf \'header = "Authorization: Bearer %s"\\nheader = "apikey: %s"\\n\' "$KEY" "$KEY" | \\',
        '    curl -K - -s -o /dev/null -w "%{http_code}" --max-time 900 -X POST -H "x-upsert: true" \\',
        '      -H "Cache-Control: max-age=2592000" -H "Content-Type: $3" --data-binary @"$f" \\',
        f'      "{HOST}/storage/v1/object/{BUCKET}/$2")',
        '  [ "$code" = 200 ] || { echo "FAIL yükləmə $2: HTTP $code"; fail=1; }',
        '}',
    ]
    for url, path, ctype in entries():
        lines.append(f'up "{url}" "{path}" "{ctype}"')
    lines += ['[ $fail = 0 ] && echo "yükləndi: hamısı HTTP 200"', 'exit $fail']
    return '\n'.join(lines) + '\n'


def run_remote(script: str) -> None:
    # Skript əvvəl fayla yazılır: `bash -s` ilə stdin-dən işləsə, içindəki curl/sudo qalanını oxuya bilər.
    wrapper = 'f=$(mktemp) && cat > "$f" && bash "$f"; rc=$?; rm -f "$f"; exit $rc'
    if subprocess.run(SSH + [wrapper], input=script, text=True).returncode != 0:
        sys.exit('serverdə alınmadı')


def bucket() -> None:
    """Public, siyasətsiz: oxu public URL ilə hamıya, yazma yalnız service_role (`wbw`/`tts` kimi)."""
    sql = (f"insert into storage.buckets (id, name, public, file_size_limit) "
           f"values ('{BUCKET}', '{BUCKET}', true, 52428800) on conflict (id) do nothing;")
    subprocess.run(SSH + [PSQL], input=sql, text=True, check=True)
    print(f'bucket `{BUCKET}` hazırdır')


def head_size(url: str) -> int:
    req = urllib.request.Request(url, method='HEAD')
    with urllib.request.urlopen(req, timeout=60) as r:
        return int(r.headers.get('Content-Length', -1))


def sha256(url: str) -> str:
    with urllib.request.urlopen(url, timeout=120) as r:
        return hashlib.sha256(r.read()).hexdigest()


def verify() -> None:
    bad = 0
    for url, path, _ in entries():
        mine = PUBLIC + path
        try:
            if path.startswith('alfaazplus/'):  # kiçikdir — məzmunu tutuşdur
                ok = sha256(url) == sha256(mine)
            else:  # 114 səs faylı, 504 MB — ölçünü tutuşdur
                ok = head_size(url) == head_size(mine) > 0
        except Exception as e:  # noqa: BLE001 — hər faylın nəticəsi ayrıca çap olunur
            ok = False
            print(f'FAIL {path}: {e}')
        if not ok:
            bad += 1
            print(f'FAIL {path}')
    total = len(list(entries()))
    print(f'{total - bad}/{total} fayl orijinalla eynidir')
    if bad:
        sys.exit(1)


if __name__ == '__main__':
    {'bucket': bucket, 'publish': lambda: run_remote(remote_script()), 'verify': verify}[sys.argv[1]]()
