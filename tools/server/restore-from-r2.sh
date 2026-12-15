#!/bin/bash
# Fəlakətdən bərpa: boş Ubuntu 24.04 serverində bütün yığını (AnaMuslim Supabase, lisany, paramedik,
# vaultwarden, xray, Caddy) Cloudflare R2-dəki şifrəli gecəlik paketdən qaldırır.
# Paketi serverdə /usr/local/bin/offsite-backup.sh hazırlayır. Addım-addım izah: README.md (bu qovluqda).
#
#   sudo bash restore-from-r2.sh --check   # heç nəyə toxunmur: paketi endirir, açır, içini yoxlayır
#   sudo bash restore-from-r2.sh           # tam bərpa (yalnız BOŞ serverdə)
#
# Sirr soruşulur, faylda saxlanmır (yalnız bərpadan sonra /etc/anamuslim/r2.env-ə, 600, gecəlik yedək davam etsin deyə).
set -euo pipefail
MODE=${1:-}
R=/var/restore
PROJECTS="supabase lisany paramedik"

say()  { printf '\n\033[1m== %s\033[0m\n' "$*"; }
fail() { printf '\n\033[31m✗ %s\033[0m\n' "$*" >&2; exit 1; }
nows() { printf %s "$1" | tr -d '[:space:]'; }

[ "$(id -u)" = 0 ] || fail "sudo ilə işlət"
[ -t 0 ] || [ -n "${R2_ENV:-}" ] || fail "interaktiv terminalda işlət (ssh -t)"
if [ "$MODE" != "--check" ]; then
  if [ -d /opt/supabase ] || { command -v docker >/dev/null && [ -n "$(docker ps -q 2>/dev/null)" ]; }; then
    [ "${FORCE:-}" = 1 ] || fail "Bu serverdə artıq /opt/supabase və ya işləyən konteyner var. Bərpa yalnız boş serverdə edilir.
  Yoxlamaq üçün: --check. Həqiqətən üstünə yazmaq lazımdırsa: FORCE=1"
  fi
fi

ARCH=$(uname -m)
if [ "$ARCH" != aarch64 ] && [ "$MODE" != "--check" ]; then
  echo "⚠️  Bu server $ARCH-dır, köhnəsi aarch64 (ARM) idi. Bazanın FİZİKİ nüsxəsi ARM üçündür;"
  echo "   başqa arxitekturada açılmaya bilər. Mümkünsə ARM server götür (Oracle A1, Hetzner CAX)."
  read -rp "   Yenə də davam edilsin? [b/X]: " a; [ "$a" = b ] || exit 1
fi

say "1/9 Paketlər"
export DEBIAN_FRONTEND=noninteractive
# Yalnız əskik olanı qur, mövcudu YENİLƏMƏ (--check işləyən serverdə də işlədilir)
missing=""
for c in curl gpg sqlite3 python3; do command -v "$c" >/dev/null || missing="$missing $c"; done
if [ -n "$missing" ]; then
  apt-get update -q >/dev/null
  apt-get install -y -q --no-upgrade ca-certificates curl gnupg sqlite3 python3 >/dev/null
fi
echo "curl, gpg, sqlite3, python3: OK"

say "2/9 R2 giriş məlumatları"
if [ -n "${R2_ENV:-}" ]; then
  # Qeyri-interaktiv: mövcud r2.env faylından (məs. işləyən serverdə --check sınağı üçün)
  # shellcheck disable=SC1090
  . "$R2_ENV"
  ACC=$R2_ACCOUNT_ID BUCKET=$R2_BUCKET AKID=$R2_ACCESS_KEY_ID SECRET=$R2_SECRET_ACCESS_KEY PASS=$GPG_PASSPHRASE
  echo "məlumatlar $R2_ENV-dən oxundu"
else
while :; do
  read -rp "Endpoint (https://....r2.cloudflarestorage.com) və ya Account ID: " ACC
  ACC=$(nows "$ACC" | sed -E 's#^https?://##; s#\.r2\.cloudflarestorage\.com.*##')
  [[ "$ACC" =~ ^[0-9a-f]{32}$ ]] && break; echo "   ✗ endpoint deyil"
done
read -rp "Bucket [anamuslim-offsite]: " BUCKET; BUCKET=${BUCKET:-anamuslim-offsite}
while :; do read -rp "Access Key ID: " AKID; AKID=$(nows "$AKID"); [[ "$AKID" =~ ^[0-9a-f]{32}$ ]] && [ "$AKID" != "$ACC" ] && break; echo "   ✗ 32 simvollu Access Key ID"; done
while :; do read -rsp "Secret Access Key (görünməyəcək): " SECRET; echo; SECRET=$(nows "$SECRET"); [[ "$SECRET" =~ ^[0-9a-f]{64}$ ]] && break; echo "   ✗ 64 simvol olmalıdır"; done
read -rsp "Yedək şifrəsi (görünməyəcək): " PASS; echo
fi

BASE="https://$ACC.r2.cloudflarestorage.com/$BUCKET"
EMPTY=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855
cfg() { printf 'user = "%s:%s"\n' "$AKID" "$SECRET"; }
r2get() { curl -sS --fail --retry 3 --config <(cfg) --aws-sigv4 "aws:amz:auto:s3" -H "x-amz-content-sha256: $EMPTY" "$@"; }

say "3/9 Paket seçimi"
KEYS=$(r2get "$BASE?list-type=2&prefix=daily/" | grep -oE '<Key>daily/[0-9-]+\.tar\.gpg</Key>' | sed -E 's#</?Key>##g' | sort) \
  || fail "R2 siyahısı alınmadı — endpoint/açar/bucket səhvdir"
[ -n "$KEYS" ] || fail "R2-də paket yoxdur"
echo "$KEYS" | nl -w2 -s') '
LATEST=$(echo "$KEYS" | tail -1)
pick=""
[ -t 0 ] && read -rp "Hansı? [Enter = ən sonuncu: ${LATEST#daily/}]: " pick
KEY=$LATEST; [ -n "$pick" ] && KEY=$(echo "$KEYS" | sed -n "${pick}p")
[ -n "$KEY" ] || fail "seçim səhvdir"

say "4/9 Endirmə və şifrəni açma ($KEY)"
rm -rf "$R"; mkdir -p "$R/x"; chmod 700 "$R"
r2get -o "$R/pkg.gpg" "$BASE/$KEY"
echo "endirildi: $(du -h "$R/pkg.gpg" | cut -f1)"
gpg --batch --quiet --pinentry-mode loopback --passphrase-fd 3 3< <(printf %s "$PASS") -d "$R/pkg.gpg" \
  | tar -C "$R/x" -xpf - --numeric-owner || fail "şifrə səhvdir və ya paket pozuqdur"
rm -f "$R/pkg.gpg"
A=$(ls -d "$R"/x/20*/ | head -1); A=${A%/}
E=$R/x/extra
for f in "$A/OK" "$A/storage-files.tgz" "$E/files.tgz" "$E/compose-projects.json"; do [ -e "$f" ] || fail "paketdə yoxdur: ${f#$R/x/}"; done
for p in $PROJECTS; do
  [ -s "$E/phys/$p.tar.gz" ] || fail "paketdə yoxdur: phys/$p.tar.gz"
  [ -s "$E/volumes/${p}_db-config.tgz" ] || fail "paketdə yoxdur: volumes/${p}_db-config.tgz"
done
(cd "$A" && sha256sum -c --quiet SHA256SUMS) || fail "AnaMuslim yedəyinin yoxlama cəmi tutmur"
echo "paket tamdır: $(basename "$A"), $(cat "$A/COUNTS")"

if [ "$MODE" = "--check" ]; then
  say "YOXLAMA BİTDİ — heç nə dəyişdirilmədi"
  ls -la "$E" "$E/phys" "$E/volumes" | grep -vE '^(total|d)'
  rm -rf "$R"
  exit 0
fi

say "5/9 Docker"
if ! command -v docker >/dev/null; then
  install -m 0755 -d /etc/apt/keyrings
  curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
  chmod a+r /etc/apt/keyrings/docker.asc
  echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" \
    > /etc/apt/sources.list.d/docker.list
  apt-get update -q >/dev/null
  apt-get install -y -q docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin >/dev/null
fi
systemctl enable --now docker >/dev/null
echo "$(docker --version)"

say "6/9 Fayllar və konfiqlər"
apt-get install -y -q -o Dpkg::Options::=--force-confold fail2ban iptables-persistent >/dev/null
tar -C / -xzpf "$E/files.tgz" --numeric-owner
for p in $PROJECTS; do
  d=/opt/$p/volumes/db/data
  rm -rf "$d"; mkdir -p "$d"
  tar -C "$d" -xzpf "$E/phys/$p.tar.gz" --numeric-owner
  chown 100:0 "$d"; chmod 700 "$d"
  docker volume create "${p}_db-config" >/dev/null
  tar -C "$(docker volume inspect -f '{{.Mountpoint}}' "${p}_db-config")" -xzpf "$E/volumes/${p}_db-config.tgz" --numeric-owner
  echo "$p: baza + açar yerində"
done
tar -C /opt/supabase/volumes -xzpf "$A/storage-files.tgz" --numeric-owner
echo "AnaMuslim storage: $(find /opt/supabase/volumes/storage -type f | wc -l) fayl"
if [ -f "$A/vaultwarden.sqlite3" ]; then
  mkdir -p /opt/vaultwarden/data
  cp "$A/vaultwarden.sqlite3" /opt/vaultwarden/data/db.sqlite3
  tar -C /opt/vaultwarden/data -xzpf "$A/vaultwarden-files.tgz" --numeric-owner
  echo "vaultwarden: OK"
fi

umask 077; mkdir -p /etc/anamuslim
{ printf "R2_ACCOUNT_ID=%q\nR2_BUCKET=%q\nR2_ACCESS_KEY_ID=%q\nR2_SECRET_ACCESS_KEY=%q\nGPG_PASSPHRASE=%q\n" \
    "$ACC" "$BUCKET" "$AKID" "$SECRET" "$PASS"; } > /etc/anamuslim/r2.env
chmod 600 /etc/anamuslim/r2.env
# Oracle Object Storage hesabla birlikdə getmiş ola bilər — PAR işləmirsə söndür, yoxsa gecəlik yedək
# yükləmədə yıxılır, OK işarəsi qoyulmur və R2 yedəyi də dayanır.
if [ -s /etc/anamuslim/backup-par.url ]; then
  t=$(mktemp); echo test > "$t"
  if curl -sSf --max-time 20 -T "$t" "$(cat /etc/anamuslim/backup-par.url)restore-test/ping" >/dev/null 2>&1; then
    echo "Oracle Object Storage hələ işləyir — saxlanıldı"
  else
    mv /etc/anamuslim/backup-par.url /etc/anamuslim/backup-par.url.disabled
    echo "Oracle Object Storage əlçatmazdır — söndürüldü (backup-par.url.disabled)"
  fi
  rm -f "$t"
fi

say "7/9 Firewall və SSH"
[ -f /etc/iptables/rules.v4 ] && iptables-restore < /etc/iptables/rules.v4 && echo "iptables: bərpa olundu"
[ -f /etc/iptables/rules.v6 ] && ip6tables-restore < /etc/iptables/rules.v6 || true
systemctl restart fail2ban || true
sshd -t && systemctl reload ssh || echo "⚠️  sshd konfiqində xəta — əl ilə bax: sshd -t"

say "8/9 Konteynerlər"
python3 - "$E/compose-projects.json" <<'PY' > "$R/compose.list"
import json, sys
for p in json.load(open(sys.argv[1])):
    print(p["Name"], " ".join("-f " + f for f in p["ConfigFiles"].split(",")))
PY
while read -r name files; do
  # shellcheck disable=SC2086
  (cd "/opt/$name" 2>/dev/null || cd /; docker compose -p "$name" $files up -d --quiet-pull) && echo "$name: qalxdı"
done < "$R/compose.list"
echo "sağlamlıq gözlənilir (3 dəq-ə qədər)..."
for i in $(seq 1 36); do
  bad=$(docker ps --format '{{.Names}} {{.Status}}' | grep -cE 'starting|unhealthy|Restarting' || true)
  [ "$bad" = 0 ] && break; sleep 5
done
docker ps --format '{{.Names}}\t{{.Status}}' | sort

say "9/9 Taymerlər və yoxlama"
systemctl daemon-reload
for t in anamuslim-backup anamuslim-backup-sync duzelis-refresh weekly-upgrade offsite-backup; do
  [ -f "/etc/systemd/system/$t.timer" ] && systemctl enable --now "$t.timer" >/dev/null && echo "$t.timer: aktiv"
done
LIVE=$(docker exec supabase-db psql -U supabase_admin -d postgres -XAt -c \
  "select 'hadith='||(select count(*) from public.hadith)||' dua='||(select count(*) from public.dua)||' users='||(select count(*) from auth.users)" 2>/dev/null || echo "baza cavab vermir")
echo "yedəkdə : $(cat "$A/COUNTS")"
echo "bərpada : $LIVE"

IP=$(curl -s --max-time 10 https://cloudflare.com/cdn-cgi/trace | sed -n 's/^ip=//p')
MAIN=$(grep -E '^PROXY_DOMAIN=' /opt/supabase/.env | cut -d= -f2- | tr -d '"')
say "QALDI: DNS — Cloudflare-də bu A qeydlərini yeni IP-yə yönəlt: ${IP:-<serverin IP-si>}"
{ echo "$MAIN"; grep -E '^[a-z0-9][a-z0-9.-]*\.[a-z]+[ ,]*.*\{\s*$' /opt/supabase/volumes/proxy/caddy/Caddyfile | sed -E 's/[ ,]*\{.*//'; } | sort -u | sed 's/^/   /'
echo
echo "DNS dəyişəndən 1-5 dəq sonra Caddy sertifikatları özü alır. Sonra yoxla:"
echo "   curl -s -o /dev/null -w '%{http_code}\n' https://$MAIN/storage/v1/status     # 200 gözlənilir"
rm -rf "$R"
