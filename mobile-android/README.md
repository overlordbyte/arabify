# Arabify: Android

Arabify'ning Android ilovasi. Kotlin + Jetpack Compose, clean architecture.
Barcha ekranlar `design/prototip/` dagi prototipdan olingan.

## Asosiy qoida: soddalik

Kod ataylab juda sodda yozilgan (1-10 shkalada 3-daraja). Kod biroz ko'payib
ketsa ham, har bir fayl yangi dasturchiga ham tushunarli bo'lishi kerak.
Shuning uchun quyidagilar **ishlatilmagan**:

| Odatda ishlatiladi | Bu yerda | Sababi |
|---|---|---|
| Hilt / Koin (DI) | `AppContainer` degan oddiy `object` | Annotatsiya va generatsiya qilingan kod yo'q |
| UseCase klasslari | ViewModel repository'ni to'g'ridan-to'g'ri chaqiradi | Har bir amal uchun alohida klass ortiqcha qatlam bo'lardi |
| `StateFlow` + `copy()` zanjirlari | `var uiState by mutableStateOf(...)` | O'qish va o'zgartirish bir qatorda |
| Modullarga bo'lish (`:core`, `:feature-x`) | Bitta `:app` moduli, papkalar bilan | Gradle sozlamasi sodda qoladi |

## Tuzilma

```
app/src/main/java/uz/arabify/
  domain/        Toza Kotlin: modellar (Letter, Word, Course...) va repository interfeyslari
  data/          Repository'larning hozirgi (lokal) amalga oshirilishi, ovoz pleyeri
  ui/
    theme/       Ranglar (yorug'/qorong'i), shriftlar, matn uslublari
    components/  Tugmalar, kartochkalar, yuqori panel, pastki menyu
    navigation/  Barcha yo'nalishlar (Routes) va NavHost
    screens/     Har bir ekran: XScreen.kt (UI) + XViewModel.kt
  AppContainer.kt  Barcha repository'lar shu yerda yaratiladi
```

Har bir ekran ikki qismdan iborat:

- `XScreen(...)` ViewModel'ni oladi va `XContent(...)` ga holatni beradi.
- `XContent(state, onClick...)` faqat chizadi. `@Preview` shu funksiyani ko'rsatadi.

Backend tayyor bo'lganda faqat `data/` papkasidagi `Local...Repository` lar
almashtiriladi (masalan `RemoteCourseRepository`). `ui/` va `domain/` o'zgarmaydi.

## Ekranlar

Kutib olish, onboarding (3 savol), kirish (telefon/email + kod), yo'l (bosh sahifa),
alifbo + harf kartochkasi, harf darsi, 3D talaffuz modeli, test, juftini topish,
dars yakuni, lug'at, kurslar (katalog / mening kurslarim / materiallar),
kurs sahifasi, to'lov, video dars, profil.

## Hozircha simulyatsiya qilinganlar

Prototipdagidek, bular hali haqiqiy emas:

- Ma'lumotlar (harflar, so'zlar, kurslar) kod ichida yozilgan (`data/*Data.kt`).
- To'lov: 1.5 soniya kutib, "muvaffaqiyatli" deydi. Narxlar hali `[NARX]`.
- "Aytib ko'ring": mikrofon ishlatilmaydi, 1.8 soniyadan keyin "eshitildi" deydi.
- Video dars: haqiqiy video yo'q, faqat taymer.
- Foydalanuvchi ma'lumoti xotirada, ilova yopilsa yo'qoladi.

Harf ovozlari `assets/audio/` da (prototipdagi mp3 lar). So'zlar Android'ning
arabcha TextToSpeech'i bilan o'qiladi.

## 3D model

`assets/head/` dagi `head.html` WebView ichida ochiladi va prototipdagi
`arabify-head-viewer.js` + `arabify_head.glb` ni ishlatadi. Kotlin tomondan
`head.setPose(...)`, `setView`, `setCut`, `setLayers` chaqiriladi
(`ui/screens/pronounce/HeadModelView.kt`).

## Ishga tushirish

Android Studio'da `mobile-android` papkasini oching va `app` ni ishga tushiring.
Yoki terminaldan:

```
./gradlew :app:assembleDebug
```

## Ekran rasmlari (skrinshot testlari)

Har bir ekranning rasmi telefonsiz, JVM'da (Robolectric + Roborazzi) chiziladi:

```
./gradlew :app:recordRoborazziDebug
```

Rasmlar `screenshots/` papkasiga tushadi. 3D model bu testlarda chizilmaydi
(o'rniga "3D model" yozuvi chiqadi), uni faqat haqiqiy qurilmada ko'rish mumkin.
