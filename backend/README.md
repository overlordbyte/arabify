# Arabify: Backend

Mobil ilova va admin panel uchun API. Java 21, Spring Boot 3.5, PostgreSQL, MinIO.

## Ishga tushirish

Eng oson yo'li: repo ildizida hammasini birga ko'tarish (asosiy README ga qarang).

```bash
cp .env.example .env        # qiymatlarni to'ldiring
docker compose up -d --build
```

Faqat backendni o'z kompyuteringizda ishlatish uchun PostgreSQL va MinIO kerak:

```bash
docker compose up -d postgres minio
cd backend
export DB_PASSWORD=... JWT_SECRET=... TELEGRAM_WEBHOOK_SECRET=... MINIO_ACCESS_KEY=... MINIO_SECRET_KEY=...
mvn spring-boot:run
```

API hujjati: `API_DOCS_ENABLED=true` bo'lsa http://localhost:8080/swagger-ui.html (serverda o'chiq qoldiring).

## Testlar

Testlar haqiqiy PostgreSQL bilan ishlaydi (`arabify_test` bazasi), Telegram esa soxta:

```bash
docker compose up -d postgres
docker compose exec postgres createdb -U arabify arabify_test
TEST_DB_PASSWORD=<DB_PASSWORD> mvn test
```

## Kod tuzilishi

Har bir papka bitta mavzu. Murakkab abstraksiya yo'q: entity, repository, controller va kerak bo'lsa service.

| Papka | Nima bor |
|---|---|
| `auth` | Telefon orqali kirish, JWT va refresh tokenlar |
| `telegram` | Bot webhook'i va Telegram'ga xabar yuborish |
| `user` | Ilova foydalanuvchisi |
| `content` | Harflar, lug'at, ochiq katalog API |
| `course` | Kurslar, darslar, materiallar, xaridlar, progress |
| `storage` | MinIO: vaqtinchalik havolalar |
| `admin` | Admin panel API, rollar, o'zgarishlar tarixi |
| `config` | Xavfsizlik va sozlamalar |
| `common` | Xatolar, hash, telefon raqami |

Bazadagi jadvallar `src/main/resources/db/migration/` dagi Flyway fayllarida.

## Telegram orqali kirish

SMS o'rniga Telegram bot ishlatiladi.

```
Ilova                         Backend                          Telegram bot
  | POST /api/auth/start {phone} |                                  |
  |----------------------------->|                                  |
  |  {loginToken, botUrl}        |                                  |
  |<-----------------------------|                                  |
  | botUrl ni ochadi (t.me/<bot>?start=<id>)                        |
  |---------------------------------------------------------------->|
  |                              |  /start <id>   (webhook)         |
  |                              |<---------------------------------|
  |                              |  "Raqamni ulashish" tugmasi      |
  |                              |--------------------------------->|
  |                              |  kontakt (Telegram tasdiqlagan)  |
  |                              |<---------------------------------|
  |                              |  raqam mos -> 6 xonali kod       |
  |                              |--------------------------------->|
  | POST /api/auth/verify {loginToken, code}                        |
  |----------------------------->|                                  |
  |  {accessToken, refreshToken} |                                  |
  |<-----------------------------|                                  |
```

Nega kontakt kerak: ilova yuborgan raqamga ishonib bo'lmaydi. Telegram faqat akkaunt egasining o'z raqamini
"kontakt" sifatida yuboradi, backend esa kontakt shu akkauntniki ekanini (`contact.user_id == from.id`) tekshiradi.
Shu Telegram akkaunt bilan avval kirgan foydalanuvchidan kontakt qayta so'ralmaydi, kod darhol keladi.

Himoya:
- kod 5 daqiqa, kirish urinishi 10 daqiqa amal qiladi;
- 5 ta noto'g'ri kod: urinish bekor bo'ladi; bitta urinishga ko'pi bilan 3 ta kod;
- bitta raqamga 10 daqiqada 3 ta kod, bitta IP'ga 20 ta urinish (begona odam raqamni kiritib, egasini to'sib qo'ya olmaydi);
- Telegram akkaunt foydalanuvchiga faqat kontakt tekshiruvidan keyin bog'lanadi, havolani boshqa odam ochsa ham akkaunt unga o'tmaydi;
- webhook `X-Telegram-Bot-Api-Secret-Token` sarlavhasi bilan tekshiriladi;
- kod, login token va refresh token bazada faqat HMAC hash ko'rinishida;
- refresh token har safar yangilanadi, eskisi qayta ishlatilsa foydalanuvchining hamma sessiyalari yopiladi;
- bloklangan foydalanuvchi, o'chirilgan admin va paroli o'zgargan admin tokeni darhol ishlamay qoladi;
- `.env.example` dagi namunaviy qiymatlar qoldirilsa server ishga tushmaydi.

Ilova uchun API:

| Manzil | Tavsif |
|---|---|
| `POST /api/auth/start` | `{phone}` -> `{loginToken, botUrl, expiresInSeconds}` |
| `POST /api/auth/status` | `{loginToken}` -> `{status}`: `WAITING_CONTACT`, `CODE_SENT`, `USED`, `FAILED`, `EXPIRED` |
| `POST /api/auth/verify` | `{loginToken, code}` -> `{accessToken, refreshToken, expiresInSeconds, user}` |
| `POST /api/auth/refresh` | `{refreshToken}` -> yangi tokenlar |
| `POST /api/auth/logout` | `{refreshToken}` |

Ilova `loginToken` va `refreshToken` ni Android Keystore / EncryptedSharedPreferences kabi xavfsiz joyda saqlashi kerak.

## Kontent va kurslar

| Manzil | Kim | Tavsif |
|---|---|---|
| `GET /api/catalog/letters` | hamma | 28 harf, talaffuz qadamlari, 3D poza, audio havolasi |
| `GET /api/catalog/words?q=&category=&page=` | hamma | Lug'at |
| `GET /api/catalog/courses`, `/courses/{id}` | hamma | Katalog |
| `GET /api/app/me`, `PATCH /api/app/me` | foydalanuvchi | Profil |
| `GET /api/app/courses/{id}` | foydalanuvchi | Kurs, darslar, progress, kirish huquqi |
| `POST /api/app/courses/{id}/purchase` | foydalanuvchi | Xarid (PENDING) |
| `GET /api/app/lessons/{id}/video` | foydalanuvchi | 15 daqiqalik video havolasi |
| `POST /api/app/lessons/{id}/complete` | foydalanuvchi | Darsni tugatdi |
| `GET /api/app/materials/{id}/download` | foydalanuvchi | Fayl havolasi |

To'lov tizimi (Click, Payme) hali ulanmagan. Xarid `PENDING` holatida yaratiladi va admin panelda "Tasdiqlash"
bosilganda kurs ochiladi. To'lov tizimi ulanganda shu tasdiqlash uning webhook'idan chaqiriladi.

## Fayllar (MinIO)

Bucket yopiq. Fayllar papkalari: `videos/`, `materials/`, `covers/`, `audio/`.
Admin panel faylni backend orqali emas, imzolangan havola bilan to'g'ridan-to'g'ri MinIO'ga yuklaydi.

28 harf ovozini bir martada yuklash (prototipdagi `design/prototip/audio/harf/00.mp3 ... 27.mp3`):

```bash
python3 infra/upload_letter_audio.py --url http://localhost:8080 --user admin --folder design/prototip/audio/harf
```

Parol so'raladi. Keyin har bir harf ovozini admin paneldagi "Harflar" bo'limidan almashtirish mumkin.

## Muhit o'zgaruvchilari

To'liq ro'yxat va izohlar repo ildizidagi `.env.example` da. Majburiylari: `DB_PASSWORD`, `JWT_SECRET`,
`TELEGRAM_WEBHOOK_SECRET`, `MINIO_ACCESS_KEY`, `MINIO_SECRET_KEY`. Haqiqiy qiymatlarni hech qachon git'ga qo'shmang.

Telegram bot: @BotFather'da `/newbot` bilan o'zingiz yarating, tokenni `TELEGRAM_BOT_TOKEN` ga,
bot nomini `TELEGRAM_BOT_USERNAME` ga yozing. `PUBLIC_URL` (HTTPS) berilsa, backend ishga tushganda webhook'ni o'zi o'rnatadi.

Backend internetga HTTPS teskari proksi (nginx, Caddy) orqali chiqariladi. docker-compose 8080 portni faqat `127.0.0.1` ga ochadi.
Proksi `X-Forwarded-For` ni mijozning haqiqiy manzili bilan yozishi kerak: IP bo'yicha cheklov shunga tayanadi.
