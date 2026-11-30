# Arabify — serverga deploy (arabify.hihi.uz)

Bu hujjat loyihani **bizning VPS arxitekturamizga** (Docker + Caddy + umumiy `postgres` va `minio`)
qanday joylashtirishni tushuntiradi. Hech qanday maxfiy qiymat bu faylda yo'q.

## Arxitektura

```
Internet ──> Caddy (80/443, TLS)  arabify.hihi.uz
               ├─ /api/*  ──> arabify-backend:8080   (Spring Boot: mobil ilova, admin API, Telegram webhook)
               └─ qolgani ──> arabify-admin:80       (React admin panel, nginx)

Internet ──> Caddy  arabify-web.hihi.uz   (foydalanuvchilar uchun veb ilova)
               ├─ /api/*  ──> arabify-backend:8080
               └─ qolgani ──> arabify-web:80         (React SPA, frontend-web/, nginx)

arabify-backend ──> postgres:5432   (umumiy konteyner, baza `arabify_app`, rol `arabify_app`)
                └─> minio:9000      (umumiy konteyner, bucket `arabify`, alohida service account)
```

- Hamma konteyner `stack-net` tarmog'ida; **host portlari ochilmaydi** (faqat Caddy 80/443).
- Fayllar brauzer/ilovaga **imzolangan havola** bilan `https://minio.hihi.uz` orqali beriladi (bucket yopiq).
- Lokal ishlab chiqish uchun `docker-compose.yml` (o'z postgres+minio bilan) qoladi;
  serverda **`docker-compose.server.yml`** ishlatiladi.

## Papkalar ("portable via scp" qoidasi)

| Nima | Qayerda |
|---|---|
| Kod + compose | `/volumes/server-stack/arabify` |
| Maxfiy `.env` (chmod 600) | `/volumes/configs/arabify/.env` (`server-stack/arabify/.env` — symlink) |
| Ma'lumot | `/volumes/data/arabify` (bo'sh: hamma narsa postgres va MinIO'da) |
| Caddy sayti | `/volumes/configs/caddy/sites/arabify.hihi.uz.conf` |

## Birinchi o'rnatish

```bash
# 1. Kod
cd /volumes/server-stack
git clone https://github.com/overlordbyte/arabify.git arabify

# 2. Postgres: baza va rol (parolni o'zingiz yarating: openssl rand -hex 20)
docker exec postgres psql -U postgres \
  -c "CREATE ROLE arabify_app LOGIN PASSWORD '<DB_PASSWORD>'" \
  -c "CREATE DATABASE arabify_app OWNER arabify_app"

# 3. MinIO: bucket + faqat shu bucketga huquqli service account
cat > /tmp/arabify-rw.json <<'JSON'
{"Version":"2012-10-17","Statement":[{"Effect":"Allow","Action":["s3:*"],
 "Resource":["arn:aws:s3:::arabify","arn:aws:s3:::arabify/*"]}]}
JSON
docker cp /tmp/arabify-rw.json minio:/tmp/arabify-rw.json && rm /tmp/arabify-rw.json
. /volumes/configs/minio/.env
docker exec minio mc alias set local http://127.0.0.1:9000 "$MINIO_ROOT_USER" "$MINIO_ROOT_PASSWORD"
docker exec minio mc mb -p local/arabify
docker exec minio mc admin policy create local arabify-rw /tmp/arabify-rw.json
docker exec minio mc admin user add local arabify '<MINIO_SECRET_KEY>'
docker exec minio mc admin policy attach local arabify-rw --user arabify
docker exec minio rm /tmp/arabify-rw.json

# 4. .env (configs'da, git'ga kirmaydi) + symlink
mkdir -p /volumes/configs/arabify /volumes/data/arabify && chmod 700 /volumes/configs/arabify
cp /volumes/server-stack/arabify/.env.server.example /volumes/configs/arabify/.env
chmod 600 /volumes/configs/arabify/.env
$EDITOR /volumes/configs/arabify/.env      # hamma bo'sh qiymatni to'ldiring
ln -s /volumes/configs/arabify/.env /volumes/server-stack/arabify/.env

# 5. Ishga tushirish (Maven + npm build, ~3-5 daqiqa)
cd /volumes/server-stack/arabify
docker compose up -d --build
docker logs arabify-backend 2>&1 | grep -E "Started|ERROR"

# 6. Caddy: infra/caddy/*.conf (arabify.hihi.uz va arabify-web.hihi.uz) ni
#    /volumes/configs/caddy/sites/ ga nusxalang va
docker exec caddy caddy reload --config /etc/caddy/Caddyfile
```

`.env` dagi `COMPOSE_FILE=docker-compose.server.yml` oddiy `docker compose ...` buyruqlariga
server faylini tanlatadi — **serverda `-f docker-compose.yml` ishlatmang** (u o'z postgres/minio'sini
ko'taradi va portlarni ochadi).

Secretlarni yaratish: `JWT_SECRET` — `openssl rand -base64 48`; `TELEGRAM_WEBHOOK_SECRET` —
`openssl rand -hex 32`; `MINIO_SECRET_KEY` — `openssl rand -hex 24`.

## Yangilash (keyingi deploy'lar)

```bash
cd /volumes/server-stack/arabify
git pull origin main
docker compose up -d --build
docker logs arabify-backend 2>&1 | grep -E "Started|ERROR"
```

Baza migratsiyalarini backendning o'zi (Flyway) ishga tushishda qo'llaydi — alohida qadam yo'q.
Build paytida backend ~1 daqiqa 502 berishi mumkin. Orqaga qaytish: `git checkout <eski-commit>` + qayta build.

## Veb ilova — PWA (arabify-web.hihi.uz)

`frontend-web/` — React + Vite (TypeScript), konteyner `arabify-web`. Telefondagi ilova kabi ishlaydi:
- **O'rnatiladi:** `manifest.webmanifest` + ikonkalar (`public/icons`). Android/Chrome'da «O'rnatish» tugmasi (`beforeinstallprompt`),
  iPhone'da Safari uchun yo'riqnoma («Bosh ekranga qo'shish»). O'rnatilgan ilova to'liq ekranda (standalone) ochiladi.
- **Oflayn:** `public/sw.js` ilova qobig'i, hash'li fayllar, 3D model va katalogni keshlaydi. Shaxsiy API (`/api/app`, `/api/auth`) keshlanmaydi.
  Keshni yangilash uchun `sw.js` dagi `VERSION` ni oshiring. Yangi versiya chiqsa, ilova «Yangilash» xabarini ko'rsatadi.
- **Ekranlar:** Welcome, Yo'l (dars yo'li, progress), Alifbo + harf darsi, **3D talaffuz** (`public/head/`, Android'dagi bilan bir xil model),
  Lug'at, Kurslar (video, material, xarid so'rovi), harf o'yini, Telegram orqali kirish, Profil (mavzu, ovoz, o'rnatish).
- Progress (o'rganilgan harflar) va sozlamalar telefonning `localStorage` ida; kurslar/xaridlar serverda.
- `/api` ni Caddy backendga beradi (bir xil manba, CORS kerak emas). Faqat `web` ni yangilash: `docker compose up -d --build web`.
- Harf ovozlari: `ARABIFY_ADMIN_PASSWORD=... python3 -I infra/upload_letter_audio.py --url https://arabify.hihi.uz`.

## Telegram bot

1. @BotFather'da `/newbot`, tokenni `.env` dagi `TELEGRAM_BOT_TOKEN` ga, nomini `TELEGRAM_BOT_USERNAME` ga yozing.
2. `docker compose up -d` — backend ishga tushganda webhook'ni `PUBLIC_URL` (`https://arabify.hihi.uz`) ga o'zi o'rnatadi.
Token bo'lmasa ilova kirish (OTP) ishlamaydi, admin panel esa ishlayveradi.

## Tekshirish

```bash
docker ps --format 'table {{.Names}}\t{{.Status}}' | grep arabify      # ikkalasi Up, backend (healthy)
curl -s https://arabify.hihi.uz/api/catalog/letters | head -c 200
curl -sI https://arabify.hihi.uz/ | head -3                            # admin panel
```

Admin panel: `https://arabify.hihi.uz` — login `FIRST_ADMIN_USERNAME` / `FIRST_ADMIN_PASSWORD`
(faqat adminlar jadvali bo'sh bo'lganda bir marta yaratiladi; keyin parolni panel ichidan almashtiring).

## Eslatmalar / tuzoqlar

- `/api/*` ni Caddy **to'g'ridan-to'g'ri backendga** beradi (admin nginx orqali emas): IP bo'yicha
  cheklov `X-Forwarded-For` ga tayanadi va Caddy uni o'zi yozadi.
- `MINIO_PUBLIC_ENDPOINT` imzolangan havolalarga kiradi — u brauzerdan ochiladigan `https://minio.hihi.uz` bo'lishi shart
  (ichki `minio:9000` emas), aks holda yuklash/ko'rish ishlamaydi.
- Eski `arabify-talaffuz` (Next.js Mini App, baza `arabify`) shu domendan olib tashlangan; u to'xtatilgan, uning bazasi tegilmagan.
- Zaxira: `pg-backup` konteyneri `arabify_app` bazasini ham kunlik dump qiladi (u barcha bazalarni avtomatik aylanadi).
  MinIO'dagi fayllar zaxiralanmaydi.
