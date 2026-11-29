# Arabify: Design

UI/UX dizayn fayllari: maketlar, ikonkalar, ranglar va brend materiallari.

## Interaktiv prototip

Jonli manzil: **https://overlordbyte.github.io/arabify/**

Telefonda ochilganda ilova kabi butun ekranni egallaydi (ramkasiz). Talaffuz ovozi brauzerning arabcha nutq sintezi (Web Speech) orqali chiqadi, shuning uchun qurilmada arabcha ovoz o'rnatilgan bo'lishi kerak.

`prototip/` papkasida ilovaning bosiladigan prototipi turibdi. U oddiy statik sayt, hech qanday build talab qilmaydi:

- bosh sahifa (yo'l), alifbo, harf darsi, testlar, lug'at, kurslar katalogi va xarid, profil;
- **"Til va jag' modeli"** ekrani: 28 harfning har biri uchun alohida pozadagi aylantiriladigan 3D bosh. Talaffuz tugmasi bosilganda animatsiya bo'ladi (tayyorlanish → talaffuz nuqtasi → qo'yib yuborish). Teri, suyak va tishlar qatlamlarini yoqib-o'chirish, yon kesim va sekin rejim bor.

| Fayl | Nima |
| --- | --- |
| `prototip/index.html` | Prototip ekranlari va mantiqi |
| `prototip/support.js` | Prototipni ishga tushiruvchi runtime (React va Babel'ni CDN'dan yuklaydi) |
| `prototip/assets/arabify-head-viewer.js` | three.js asosidagi 3D ko'ruvchi |
| `prototip/3d/arabify_head.glb` | 3D bosh modeli (glTF). Sayt uni shu yerdan yuklaydi; Blender, three.js va boshqalarda ham ochiladi |
| `prototip/3d/poses.json` | Har bir talaffuz pozasi uchun morph qiymatlari |

3D model faqat Blender'da, MakeHuman (CC0) bazaviy mesh'i asosida yasalgan.

### Lokal ochish

```
cd design/prototip
python3 -m http.server 8000
```

So'ng brauzerda `http://localhost:8000` ni oching. Faylni to'g'ridan-to'g'ri ikki marta bosib ochish ishlamaydi, server kerak.

### Joylash

`main` shoxchasida `design/prototip/` o'zgarganda `.github/workflows/design-pages.yml` uni GitHub Pages'ga avtomatik chiqaradi.
