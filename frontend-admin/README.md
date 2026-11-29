# Arabify: Admin panel

Kontent va foydalanuvchilarni boshqarish. React 18, TypeScript, Ant Design, Vite.

## Ishga tushirish

```bash
npm install
npm run dev        # http://localhost:5173, /api so'rovlari localhost:8080 ga boradi
npm run build      # tayyor fayllar dist/ papkasida
```

Docker'da (repo ildizidan): `docker compose up -d --build`, keyin http://localhost:8081.
U yerda nginx tayyor fayllarni beradi va `/api` ni backendga uzatadi.

Birinchi kirish: `.env` dagi `FIRST_ADMIN_USERNAME` va `FIRST_ADMIN_PASSWORD`. Kirgach parolni "Profil" bo'limida almashtiring.

## Bo'limlar

| Bo'lim | Kim ko'radi | Nima qiladi |
|---|---|---|
| Bosh sahifa | hamma | Foydalanuvchilar, kurslar, tushum, 30 kunlik grafiklar |
| Kurslar | hamma | Kurs, narx, muqova; darslar va video yuklash; materiallar |
| Harflar | hamma | 28 harf: nomi, talaffuz qadamlari, 3D poza, ovoz |
| Lug'at | hamma | So'zlarni qidirish, qo'shish, tahrirlash |
| Foydalanuvchilar | Admin | Qidirish, bloklash, kursni qo'lda ochib berish |
| Xaridlar | Admin | To'lovni tasdiqlash, bekor qilish, pulni qaytarish |
| Adminlar | Admin | Xodim qo'shish, rol (Admin yoki Muharrir), parol |
| O'zgarishlar tarixi | Admin | Kim, qachon, nimani o'zgartirgani |

Muharrir (EDITOR) faqat kontent bilan ishlaydi: foydalanuvchilar, pul va adminlar unga yopiq (backend ham tekshiradi).

## Kod tuzilishi

- `src/api.ts`: backendga so'rov va MinIO'ga fayl yuklash
- `src/auth.tsx`: joriy admin
- `src/pages/`: har bir bo'lim bitta fayl
- `src/components/`: menyu, sarlavha, fayl yuklash maydoni
