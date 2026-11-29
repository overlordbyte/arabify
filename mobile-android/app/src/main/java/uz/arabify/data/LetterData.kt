package uz.arabify.data

import uz.arabify.domain.model.ExampleWord
import uz.arabify.domain.model.Letter
import uz.arabify.domain.model.MatchPair
import uz.arabify.domain.model.Pronunciation
import uz.arabify.domain.model.QuizQuestion

/**
 * Harflar haqidagi barcha tayyor ma'lumot.
 * Hozircha ilova ichida yozilgan. Keyinchalik backend'dan keladi.
 */
object LetterData {

    val letters = listOf(
        Letter(index = 0, glyph = "ا", name = "Alif", sound = "ā", joinsLeft = false, arabicName = "ألف"),
        Letter(index = 1, glyph = "ب", name = "Bā", sound = "b", joinsLeft = true, arabicName = "باء"),
        Letter(index = 2, glyph = "ت", name = "Tā", sound = "t", joinsLeft = true, arabicName = "تاء"),
        Letter(index = 3, glyph = "ث", name = "Sā", sound = "s (th)", joinsLeft = true, arabicName = "ثاء"),
        Letter(index = 4, glyph = "ج", name = "Jīm", sound = "j", joinsLeft = true, arabicName = "جيم"),
        Letter(index = 5, glyph = "ح", name = "Ḥā", sound = "ḥ", joinsLeft = true, arabicName = "حاء"),
        Letter(index = 6, glyph = "خ", name = "Xā", sound = "x", joinsLeft = true, arabicName = "خاء"),
        Letter(index = 7, glyph = "د", name = "Dāl", sound = "d", joinsLeft = false, arabicName = "دال"),
        Letter(index = 8, glyph = "ذ", name = "Zāl", sound = "z (dh)", joinsLeft = false, arabicName = "ذال"),
        Letter(index = 9, glyph = "ر", name = "Rā", sound = "r", joinsLeft = false, arabicName = "راء"),
        Letter(index = 10, glyph = "ز", name = "Zāy", sound = "z", joinsLeft = false, arabicName = "زاي"),
        Letter(index = 11, glyph = "س", name = "Sīn", sound = "s", joinsLeft = true, arabicName = "سين"),
        Letter(index = 12, glyph = "ش", name = "Shīn", sound = "sh", joinsLeft = true, arabicName = "شين"),
        Letter(index = 13, glyph = "ص", name = "Ṣād", sound = "ṣ", joinsLeft = true, arabicName = "صاد"),
        Letter(index = 14, glyph = "ض", name = "Ḍād", sound = "ḍ", joinsLeft = true, arabicName = "ضاد"),
        Letter(index = 15, glyph = "ط", name = "Ṭā", sound = "ṭ", joinsLeft = true, arabicName = "طاء"),
        Letter(index = 16, glyph = "ظ", name = "Ẓā", sound = "ẓ", joinsLeft = true, arabicName = "ظاء"),
        Letter(index = 17, glyph = "ع", name = "ʿAyn", sound = "ʿ", joinsLeft = true, arabicName = "عين"),
        Letter(index = 18, glyph = "غ", name = "Gʻayn", sound = "gʻ", joinsLeft = true, arabicName = "غين"),
        Letter(index = 19, glyph = "ف", name = "Fā", sound = "f", joinsLeft = true, arabicName = "فاء"),
        Letter(index = 20, glyph = "ق", name = "Qāf", sound = "q", joinsLeft = true, arabicName = "قاف"),
        Letter(index = 21, glyph = "ك", name = "Kāf", sound = "k", joinsLeft = true, arabicName = "كاف"),
        Letter(index = 22, glyph = "ل", name = "Lām", sound = "l", joinsLeft = true, arabicName = "لام"),
        Letter(index = 23, glyph = "م", name = "Mīm", sound = "m", joinsLeft = true, arabicName = "ميم"),
        Letter(index = 24, glyph = "ن", name = "Nūn", sound = "n", joinsLeft = true, arabicName = "نون"),
        Letter(index = 25, glyph = "ه", name = "Hā", sound = "h", joinsLeft = true, arabicName = "هاء"),
        Letter(index = 26, glyph = "و", name = "Vāv", sound = "v (w)", joinsLeft = false, arabicName = "واو"),
        Letter(index = 27, glyph = "ي", name = "Yā", sound = "y", joinsLeft = true, arabicName = "ياء"),
    )

    /** Kalit: harf raqami. Qiymat: 4 shakl uchun 4 ta misol so'z. */
    val examples = mapOf(
        1 to listOf(
            ExampleWord(arabic = "بَاب", transliteration = "bāb", meaning = "eshik"),
            ExampleWord(arabic = "بَيْت", transliteration = "bayt", meaning = "uy"),
            ExampleWord(arabic = "كَبِير", transliteration = "kabīr", meaning = "katta"),
            ExampleWord(arabic = "قَلْب", transliteration = "qalb", meaning = "yurak"),
        ),
        3 to listOf(
            ExampleWord(arabic = "ثَلَاث", transliteration = "thalāth", meaning = "uch"),
            ExampleWord(arabic = "ثَلْج", transliteration = "thalj", meaning = "qor"),
            ExampleWord(arabic = "مِثَال", transliteration = "mithāl", meaning = "misol"),
            ExampleWord(arabic = "بَحْث", transliteration = "baḥth", meaning = "tadqiqot"),
        ),
    )

    /** Kalit: harf raqami. Qiymat: Fanak maslahati. */
    val tips = mapOf(
        1 to "Ikki lab yopilib, keyin ochiladi. O'zbekcha b ga o'xshaydi, lekin p bo'lib ketmasin.",
        3 to "Til uchini yuqori va pastki tishlar orasiga chiqaring. Inglizcha think so'zidagi th tovushi.",
    )

    /** Kalit: harf raqami. Qiymat: xalqaro fonetik belgi. */
    val ipa = mapOf(
        0 to "/aː/",
        1 to "/b/",
        2 to "/t/",
        3 to "/θ/",
        5 to "/ħ/",
        14 to "/dˤ/",
        17 to "/ʕ/",
        20 to "/q/",
    )

    val pronunciations = listOf(
        Pronunciation(
            letterIndex = 0,
            pose = "open",
            hint = "Uzun a tovushi. Og'iz keng ochiq, til og'iz tubida yassi yotadi.",
            steps = listOf(
                "Lablar erkin, til tinch.",
                "Jag' pastga tushadi, til og'iz tubida yassi yotadi.",
                "Ovoz cho'zib aytiladi: ā.",
            ),
        ),
        Pronunciation(
            letterIndex = 1,
            pose = "bilabial",
            hint = "Lab tovushi. O'zbekcha b ga yaqin, lekin hech qachon p bo'lib ketmaydi.",
            steps = listOf(
                "Lablar erkin, jag' biroz ochiq.",
                "Ikki lab to'liq yopiladi, og'izda havo to'planadi.",
                "Lablar ochiladi, ovoz paychalari titraydi: ba.",
            ),
        ),
        Pronunciation(
            letterIndex = 2,
            pose = "alveolar",
            hint = "Til uchi yuqori tishlar ortidagi milkka tegadi. Yumshoq, ovozsiz t.",
            steps = listOf(
                "Til erkin, jag' biroz ochiq.",
                "Til uchi yuqori tish milkiga tegib, havoni to'sadi.",
                "Til tushadi, havo chiqadi: ta.",
            ),
        ),
        Pronunciation(
            letterIndex = 3,
            pose = "interdental",
            hint = "Til uchi tishlar orasida. Inglizcha think so'zidagi th tovushi.",
            steps = listOf(
                "Til yassi, jag' biroz ochiq.",
                "Til uchi yuqori va pastki tishlar orasiga chiqadi.",
                "Havo til ustidan sizib chiqadi: sa (tha).",
            ),
        ),
        Pronunciation(
            letterIndex = 4,
            pose = "postalveolar",
            hint = "Til old qismi tish milkining orqasiga ko'tariladi. O'zbekcha j ga yaqin.",
            steps = listOf(
                "Til erkin.",
                "Til old qismi milk ortiga tegadi, lablar biroz oldinga cho'ziladi.",
                "Til sekin ajraladi, ovoz bilan: ja.",
            ),
        ),
        Pronunciation(
            letterIndex = 5,
            pose = "pharyngeal",
            hint = "Bo'g'izdan chiqadigan kuchli, shivirli h. O'zbekcha h dan chuqurroq.",
            steps = listOf(
                "Og'iz ochiq, til pastda.",
                "Til ildizi orqaga tortiladi, halqum torayadi.",
                "Havo ishqalanib chiqadi, ovozsiz: ḥa.",
            ),
        ),
        Pronunciation(
            letterIndex = 6,
            pose = "uvular",
            hint = "Til orqasi kichik tilga yaqinlashadi, lekin tegmaydi. O'zbekcha x tovushi.",
            steps = listOf(
                "Til erkin.",
                "Til orqasi kichik tilga yaqinlashib, tor yo'l qoldiradi.",
                "Havo shu tor yo'ldan ishqalanib chiqadi: xa.",
            ),
        ),
        Pronunciation(
            letterIndex = 7,
            pose = "alveolar",
            hint = "Ta bilan bir joyda aytiladi, faqat ovoz bilan. O'zbekcha d.",
            steps = listOf(
                "Til erkin.",
                "Til uchi yuqori tish milkiga tegadi.",
                "Til tushadi, ovoz paychalari titraydi: da.",
            ),
        ),
        Pronunciation(
            letterIndex = 8,
            pose = "interdental",
            hint = "Sā bilan bir xil holat, faqat ovozli. Inglizcha this so'zidagi th.",
            steps = listOf(
                "Til yassi, jag' biroz ochiq.",
                "Til uchi tishlar orasiga chiqadi.",
                "Havo ovoz bilan sizib chiqadi: za (dha).",
            ),
        ),
        Pronunciation(
            letterIndex = 9,
            pose = "trill",
            hint = "Til uchi milk yonida titraydi. O'zbekcha r ga yaqin.",
            steps = listOf(
                "Til erkin.",
                "Til uchi yuqori milkka yaqin turadi.",
                "Havo til uchini bir-ikki marta titratadi: ra.",
            ),
        ),
        Pronunciation(
            letterIndex = 10,
            pose = "sibilant",
            hint = "Sīn bilan bir xil holat, faqat ovozli. O'zbekcha z.",
            steps = listOf(
                "Tishlar deyarli yopiq.",
                "Til uchi milk ortida, tor yo'l qoladi.",
                "Havo ovoz bilan hushtak chalib chiqadi: za.",
            ),
        ),
        Pronunciation(
            letterIndex = 11,
            pose = "sibilant",
            hint = "Hushtakli s. Til uchi milk ortida, tishlar deyarli yopiq.",
            steps = listOf(
                "Tishlar deyarli yopiq, lablar yoyilgan.",
                "Til uchi milkka juda yaqin, lekin tegmaydi.",
                "Havo tor yo'ldan hushtak chalib chiqadi: sa.",
            ),
        ),
        Pronunciation(
            letterIndex = 12,
            pose = "postalveolar",
            hint = "Jīm bilan bir joy, lekin to'xtamasdan, shivirlab. O'zbekcha sh.",
            steps = listOf(
                "Til erkin.",
                "Til old qismi milk ortiga yaqinlashadi, lablar oldinga.",
                "Havo keng shivirlab chiqadi: sha.",
            ),
        ),
        Pronunciation(
            letterIndex = 13,
            pose = "sibilant_emph",
            hint = "Qalin s. Til uchi Sīn joyida, til ildizi esa orqaga tortiladi.",
            steps = listOf(
                "Til erkin.",
                "Til uchi milk ortida, til tanasi pastga va orqaga tortiladi.",
                "Qalin, to'q s chiqadi: ṣa.",
            ),
        ),
        Pronunciation(
            letterIndex = 14,
            pose = "alveolar_emph",
            hint = "Qalin d. Til uchi tish milkiga tegadi, til ildizi orqaga tortiladi.",
            steps = listOf(
                "Til erkin.",
                "Til uchi yuqori tish milkiga tegadi, til tanasi pastga va orqaga tortiladi.",
                "Qalin, chuqur d chiqadi: ḍa.",
            ),
        ),
        Pronunciation(
            letterIndex = 15,
            pose = "alveolar_emph",
            hint = "Qalin t. Tā joyida, lekin til tanasi pastga va orqaga tortiladi.",
            steps = listOf(
                "Til erkin.",
                "Til uchi milkka tegadi, til ildizi orqaga tortiladi.",
                "Qalin, to'q t chiqadi: ṭa.",
            ),
        ),
        Pronunciation(
            letterIndex = 16,
            pose = "interdental_emph",
            hint = "Qalin dh. Til uchi tishlar orasida, til ildizi orqaga tortiladi.",
            steps = listOf(
                "Til yassi.",
                "Til uchi tishlar orasida, til tanasi orqaga tortiladi.",
                "Qalin, ovozli tovush chiqadi: ẓa.",
            ),
        ),
        Pronunciation(
            letterIndex = 17,
            pose = "pharyngeal",
            hint = "Halqum siqiladi va ovozli tovush chiqadi. O'zbek tilida o'xshashi yo'q.",
            steps = listOf(
                "Og'iz ochiq, til pastda.",
                "Halqum mushaklari siqiladi, til ildizi orqada.",
                "Siqilgan halqumdan ovoz chiqadi: ʿa.",
            ),
        ),
        Pronunciation(
            letterIndex = 18,
            pose = "uvular",
            hint = "Xā bilan bir joyda, faqat ovozli. O'zbekcha g' tovushi.",
            steps = listOf(
                "Til erkin.",
                "Til orqasi kichik tilga yaqinlashadi.",
                "Havo ovoz bilan ishqalanib chiqadi: g'a.",
            ),
        ),
        Pronunciation(
            letterIndex = 19,
            pose = "labiodental",
            hint = "Pastki lab yuqori tishlarga tegadi. O'zbekcha f.",
            steps = listOf(
                "Lablar erkin.",
                "Pastki lab yuqori tishlar uchiga yengil tegadi.",
                "Havo lab va tish orasidan chiqadi: fa.",
            ),
        ),
        Pronunciation(
            letterIndex = 20,
            pose = "uvular",
            hint = "Til orqasi kichik tilga tegadi. O'zbekcha q ga juda yaqin.",
            steps = listOf(
                "Til erkin.",
                "Til orqasi kichik tilga tegib, havoni to'sadi.",
                "To'siq ochiladi: qa.",
            ),
        ),
        Pronunciation(
            letterIndex = 21,
            pose = "velar",
            hint = "Til orqasi yumshoq tanglayga tegadi. O'zbekcha k.",
            steps = listOf(
                "Til erkin, uchi pastki tishlar ortida.",
                "Til orqasi yumshoq tanglayga tegib, havoni to'sadi.",
                "To'siq ochiladi: ka.",
            ),
        ),
        Pronunciation(
            letterIndex = 22,
            pose = "lateral",
            hint = "Til uchi milkka tegadi, havo tilning ikki yonidan chiqadi. O'zbekcha l.",
            steps = listOf(
                "Til erkin.",
                "Til uchi milkka tegadi, til yonlari pastga tushadi.",
                "Ovoz til yonlaridan oqib chiqadi: la.",
            ),
        ),
        Pronunciation(
            letterIndex = 23,
            pose = "bilabial",
            hint = "Lablar yopiq, havo burundan chiqadi. O'zbekcha m.",
            steps = listOf(
                "Lablar erkin.",
                "Ikki lab yopiladi, ovoz burundan chiqadi.",
                "Lablar ochiladi: ma.",
            ),
        ),
        Pronunciation(
            letterIndex = 24,
            pose = "alveolar",
            hint = "Tā joyida, lekin havo burundan chiqadi. O'zbekcha n.",
            steps = listOf(
                "Til erkin.",
                "Til uchi milkka tegadi, ovoz burundan chiqadi.",
                "Til tushadi: na.",
            ),
        ),
        Pronunciation(
            letterIndex = 25,
            pose = "open",
            hint = "Yengil, ovozsiz h. Og'iz ochiq, havo bo'g'izdan erkin chiqadi.",
            steps = listOf(
                "Og'iz biroz ochiq.",
                "Til pastda, halqum ochiq, havo erkin o'tadi.",
                "Yengil nafas bilan: ha.",
            ),
        ),
        Pronunciation(
            letterIndex = 26,
            pose = "rounded",
            hint = "Lablar dumaloq bo'lib oldinga cho'ziladi. Inglizcha w tovushi.",
            steps = listOf(
                "Lablar erkin.",
                "Lablar dumaloqlanib oldinga chiqadi, til orqasi biroz ko'tariladi.",
                "Lablar ochiladi: wa.",
            ),
        ),
        Pronunciation(
            letterIndex = 27,
            pose = "palatal",
            hint = "Til o'rtasi qattiq tanglayga ko'tariladi. O'zbekcha y.",
            steps = listOf(
                "Til erkin, uchi pastki tishlar ortida.",
                "Til o'rtasi qattiq tanglayga yaqinlashadi, lablar yoyiladi.",
                "Til tushadi: ya.",
            ),
        ),
    )

    val quizQuestions = listOf(
        QuizQuestion(
            soundArabic = "ثاء",
            answer = "ث",
            options = listOf("ت", "ث", "ب", "ن"),
            explanation = "Bu Sā: ustida uchta nuqta, til uchi tishlar orasida.",
        ),
        QuizQuestion(
            soundArabic = "تاء",
            answer = "ت",
            options = listOf("ث", "ن", "ت", "ي"),
            explanation = "Bu Tā: ustida ikkita nuqta.",
        ),
        QuizQuestion(
            soundArabic = "باء",
            answer = "ب",
            options = listOf("ن", "ب", "ي", "ت"),
            explanation = "Bu Bā: ostida bitta nuqta.",
        ),
    )

    val matchPairs = listOf(
        MatchPair(letterIndex = 1, glyph = "ب", sound = "b"),
        MatchPair(letterIndex = 2, glyph = "ت", sound = "t"),
        MatchPair(letterIndex = 3, glyph = "ث", sound = "s (th)"),
        MatchPair(letterIndex = 24, glyph = "ن", sound = "n"),
        MatchPair(letterIndex = 27, glyph = "ي", sound = "y"),
    )
}
