package uz.arabify.data

import uz.arabify.domain.model.Course
import uz.arabify.domain.model.Material
import uz.arabify.domain.model.VideoChapter

/** Kurslar katalogi. Narxlar hali belgilanmagan, shuning uchun "[NARX]". */
object CourseData {

    val courses = listOf(
        Course(
            id = "alif",
            title = "Alifbo asoslari",
            subtitle = "28 harf, shakllari va talaffuzi",
            category = "harf",
            glyph = "ا ب ت",
            color = 0xFF0E6E62,
            lessonCount = 42,
            gameCount = 60,
            materialCount = 8,
            level = "Boshlang'ich",
            price = null,
            description = "Har bir harfni tanish, so'zdagi to'rt shaklini ajratish va to'g'ri talaffuz qilish. Ilovaning asosiy bepul kursi.",
            whatYouLearn = listOf(
                "28 harfni ko'rib tanish va eshitib ajratish",
                "Harfning so'z boshi, o'rtasi va oxiridagi shakllari",
                "Til, lab va jag' qayerda turishini 3D modelda ko'rish",
            ),
        ),
        Course(
            id = "talaffuz",
            title = "Talaffuz ustaxonasi",
            subtitle = "Bo'g'iz va qalin tovushlar",
            category = "talaffuz",
            glyph = "ح ع",
            color = 0xFF1C1B19,
            lessonCount = 24,
            gameCount = 36,
            materialCount = 6,
            level = "Boshlang'ich+",
            price = "[NARX]",
            description = "O'zbek tilida yo'q tovushlar: ح ع ق ض ظ غ. Har bir tovush video, model va ovozli mashq bilan.",
            whatYouLearn = listOf(
                "ح va ه, ع va ا farqini eshitish va aytish",
                "Qalin (ض ص ط ظ) va ingichka tovushlarni ajratish",
                "O'z ovozingizni yozib, namuna bilan solishtirish",
            ),
        ),
        Course(
            id = "harakat",
            title = "Harakatlar va birinchi o'qish",
            subtitle = "Fatha, kasra, damma, sukun, shadda",
            category = "harf",
            glyph = "بَ بِ بُ",
            color = 0xFF7A4E1E,
            lessonCount = 18,
            gameCount = 24,
            materialCount = 5,
            level = "Boshlang'ich",
            price = "[NARX]",
            description = "Qisqa unlilar belgilari bilan bo'g'in va oddiy so'zlarni o'qishni boshlaysiz.",
            whatYouLearn = listOf(
                "Uchta qisqa unli belgisi va cho'ziq unlilar",
                "Sukun va shaddani to'g'ri o'qish",
                "Kundalik so'zlarni harakatlari bilan o'qish",
            ),
        ),
        Course(
            id = "soz300",
            title = "Birinchi 300 so'z",
            subtitle = "Uy, ovqat, shahar, vaqt",
            category = "soz",
            glyph = "كِتَاب",
            color = 0xFF2F4A6B,
            lessonCount = 30,
            gameCount = 90,
            materialCount = 10,
            level = "O'rta",
            price = "[NARX]",
            description = "Eng ko'p ishlatiladigan kundalik so'zlar kartalar va takrorlash tizimi bilan.",
            whatYouLearn = listOf(
                "300 ta kundalik so'z, talaffuzi bilan",
                "Kartalar orqali oraliq takrorlash",
                "So'zlarni qisqa iboralarda ishlatish",
            ),
        ),
        Course(
            id = "safar",
            title = "Sayohat uchun arabcha",
            subtitle = "Aeroport, mehmonxona, bozor",
            category = "sayohat",
            glyph = "مَرْحَبًا",
            color = 0xFF5B3A5E,
            lessonCount = 20,
            gameCount = 30,
            materialCount = 4,
            level = "O'rta",
            price = "[NARX]",
            description = "Sayohatda kerak bo'ladigan iboralar: salomlashish, yo'l so'rash, xarid qilish.",
            whatYouLearn = listOf(
                "Salomlashish va tanishish iboralari",
                "Yo'l so'rash va transport",
                "Bozorda narx so'rash va savdolashish",
            ),
        ),
    )

    /** Har bir kurs dasturidagi bo'limlar nomi. */
    val moduleTitles = listOf("Kirish va tayyorgarlik", "Asosiy tovushlar", "Juft tovushlarni farqlash", "Yakuniy mashq va test")

    val materials = listOf(
        Material(type = "PDF", title = "Harflar jadvali (poster)", info = "A4 · 2 bet · 0.8 MB"),
        Material(type = "PDF", title = "Yozuv daftari: 28 harf", info = "A4 · 32 bet · 4.1 MB"),
        Material(type = "MP3", title = "28 harf talaffuzi", info = "audio · 6:20"),
        Material(type = "PDF", title = "Harakatlar bo'yicha qo'llanma", info = "A4 · 12 bet · 1.6 MB"),
        Material(type = "MP3", title = "Kundalik 100 so'z", info = "audio · 14:05"),
    )

    val videoChapters = listOf(
        VideoChapter(time = "00:00", title = "Kirish", seconds = 0),
        VideoChapter(time = "01:10", title = "ح qayerda hosil bo'ladi", seconds = 70),
        VideoChapter(time = "03:40", title = "ع: halqumni siqish", seconds = 220),
        VideoChapter(time = "06:20", title = "Farqlash mashqi", seconds = 380),
    )
}
