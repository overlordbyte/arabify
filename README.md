# Arabify

Arabify loyihasining monoreposi. Har bir qism alohida papkada joylashgan.

| Papka | Vazifasi |
|---|---|
| [`mobile-android/`](mobile-android) | Android mobil ilova |
| [`mobile-ios/`](mobile-ios) | iOS mobil ilova |
| [`backend/`](backend) | Server tomoni va API |
| [`scheduler-job/`](scheduler-job) | Rejalashtirilgan fon vazifalari (scheduler job) |
| [`frontend-web/`](frontend-web) | Foydalanuvchilar uchun veb ilova |
| [`frontend-admin/`](frontend-admin) | Administratorlar paneli |
| [`design/`](design) | UI/UX dizayn va brend materiallari |

Har bir papkadagi `README.md` faylida o'sha qismni ishga tushirish va rivojlantirish bo'yicha ma'lumot bo'ladi.

## Hammasini ishga tushirish

Backend, admin panel, PostgreSQL va MinIO bitta buyruq bilan ko'tariladi (Docker kerak):

```bash
cp .env.example .env          # parollar va kalitlarni o'zingiznikiga almashtiring
docker compose up -d --build
```

| Xizmat | Manzil |
|---|---|
| Admin panel | http://localhost:8081 |
| Backend API | http://localhost:8080 (hujjat: `API_DOCS_ENABLED=true` bo'lsa `/swagger-ui.html`) |
| MinIO konsoli | http://localhost:9001 |

Tafsilotlar: [`backend/README.md`](backend/README.md), [`frontend-admin/README.md`](frontend-admin/README.md).
