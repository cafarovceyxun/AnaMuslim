# Server itsə — yenidən qaldırma

Server (Oracle Always Free, Frankfurt) pulsuzdur və hesab xəbərdarlıqsız bağlana bilər. Bu sənəd
boş bir serverdə hər şeyi — AnaMuslim Supabase, lisany, paramedik, vaultwarden, xray (VPN), Caddy —
gecəlik yedəkdən **bir skriptlə** qaldırmaq üçündür.

## Server yoxdursa, tətbiq nə olur?

Tətbiq dayanmır: oxu sorğuları avtomatik ehtiyat Supabase-ə (Frankfurt, `backup.` domeni) keçir.
Ehtiyatda bütün cədvəllər var (hər gecə köçürülür), amma **storage faylları yoxdur** (video, TTS
modeli, sözbəsöz paketi) və qari səsi keçidi işləmir. Yəni tələsmə — bu təlimatı sakit icra et.

## Yedək harada

| Yer | Nə | Ömrü |
|---|---|---|
| **Cloudflare R2**, bucket `anamuslim-offsite` | hər gün bir şifrəli paket `daily/YYYY-MM-DD.tar.gpg` | 7 gün |
| Oracle Object Storage | AnaMuslim yedəyi (hesab bağlansa bu da gedir) | — |
| Ehtiyat Supabase (Frankfurt) | yalnız cədvəllər | hər gecə |

Paketin içi (`/usr/local/bin/offsite-backup.sh` hazırlayır, hər gün 03:45 UTC):

- `extra/phys/<layihə>.tar.gz` — hər bazanın **fiziki nüsxəsi**: aç, yerinə qoy, işə sal.
  Hesablar, RLS, trigger-lər, Vault — hamısı olduğu kimi.
- `extra/volumes/<layihə>_db-config.tgz` — bazanın şifrələmə açarı (`pgsodium_root.key`). Onsuz
  Vault sirləri açılmır.
- `extra/files.tgz` — `/opt/*` (compose faylları, `.env`-lər, Caddyfile, xray), skriptlər,
  systemd taymerləri, iptables, fail2ban, sshd ayarları, lisany/paramedik storage faylları.
- `<tarix>/` — AnaMuslim-in məntiqi dump-ları (`public.dump`, `auth.dump`), storage faylları, vaultwarden.
- `extra/*-pg_dumpall.sql.gz` — lisany/paramedik məntiqi dump-ları (ehtiyat yol).

## Lazım olanlar

1. **R2 açarları** — Cloudflare → R2 → Manage API tokens. Köhnə token işləyirsə onu işlət;
   yoxdursa yenisini yarat: `Object Read & Write`, yalnız `anamuslim-offsite`. Endpoint, Access
   Key ID, Secret Access Key.
2. **Yedək şifrəsi** — Apple Parollar-da (vaultwarden-də DEYİL: o da serverlə birlikdə gedir).
   Şifrə olmasa paketlər açılmır.
3. **SSH açarı** — `~/.ssh/oracle_cafarovceyxun` (Mac-də).

## Addımlar

### 1. Yeni server

- **ARM (aarch64)** götür: bazanın fiziki nüsxəsi ARM-dandır. Oracle A1 (pulsuz) və ya Hetzner CAX.
- **Ubuntu 24.04**, ən azı 2 CPU / 8 GB RAM / 50 GB disk.
- Açıq portlar: **22, 80, 443** (TCP) və **443 UDP**. Oracle-da bu, VCN → Security List-dədir.
- SSH açarı kimi `~/.ssh/oracle_cafarovceyxun.pub`-ı əlavə et.

### 2. Əvvəlcə yoxla (heç nəyə toxunmur)

```bash
scp -i ~/.ssh/oracle_cafarovceyxun tools/server/restore-from-r2.sh ubuntu@<YENİ-IP>:
ssh -t -i ~/.ssh/oracle_cafarovceyxun ubuntu@<YENİ-IP> 'sudo bash restore-from-r2.sh --check'
```

Açarları və şifrəni soruşur, paketi endirir, açır, içini yoxlayır və silir. «YOXLAMA BİTDİ» görməsən
davam etmə — çıxan xəta mesajı nəyin səhv olduğunu deyir.

### 3. Bərpa

```bash
ssh -t -i ~/.ssh/oracle_cafarovceyxun ubuntu@<YENİ-IP> 'sudo bash restore-from-r2.sh'
```

~10 dəqiqə. Docker-i qurur, faylları və bazaları yerinə qoyur, konteynerləri qaldırır, taymerləri
yandırır və sonda yedəkdəki saylarla canlı sayları yan-yana göstərir (`hadith=… dua=… users=…`) —
**eyni olmalıdır**. Skript yalnız boş serverdə işləyir; dolu serverin üstünə yazmaqdan imtina edir.

### 4. DNS

Skript sonda domen siyahısını və yeni IP-ni çap edir. Cloudflare → DNS-də həmin A qeydlərini yeni
IP-yə dəyiş. 1–5 dəqiqə sonra Caddy sertifikatları özü alır. Yoxlama:

```bash
curl -s -o /dev/null -w '%{http_code}\n' https://anamuslim.cafarovceyxun.com/storage/v1/status   # 200
```

### 5. Sonra

- `CLAUDE.md`-dəki SSH əmrində IP-ni yenilə.
- Oracle hesabı getmişsə, skript Oracle Object Storage yükləməsini özü söndürür
  (`/etc/anamuslim/backup-par.url.disabled`) — R2 yedəyi davam edir.
- Ertəsi gün yoxla: `sudo cat /var/backups/offsite-last.txt` bugünün tarixini göstərməlidir.

## Server x86 olarsa

Fiziki nüsxə başqa arxitekturada açılmaya bilər (skript xəbərdarlıq edir). Onda bazalar məntiqi
dump-dan bərpa olunur: AnaMuslim üçün `tools/supabase/project-migration/README.md`-dəki `restore`
yolu (eyni dump formatıdır), lisany/paramedik üçün `extra/*-pg_dumpall.sql.gz`. Bu yol əl işidir —
mümkünsə ARM server götür.

## Yoxlanılıb

- 2026-12-14: hər üç bazanın fiziki nüsxəsi şəbəkəsiz müvəqqəti konteynerdə qaldırıldı və canlı ilə
  tutuşduruldu — hesablar, cədvəllər, **dəqiq** sətir sayları, storage qeydləri, Vault sirləri eyni.
- 2026-12-14: R2-dən endirilmiş paketin şifrəsi açıldı, içi tam idi (`--check`).
- ⚠️ Tam bərpa (boş serverdə 3-cü addım) hələ **məşq edilməyib** — ilk imkanda ikinci pulsuz Oracle
  A1 serverində sına və nəticəni bura yaz.
