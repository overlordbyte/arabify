package uz.arabify.data

import uz.arabify.domain.model.Word

/** Lug'atdagi so'zlar. Keyinchalik backend'dan keladi. */
object WordData {

    val words = listOf(
        Word(arabic = "كِتَاب", transliteration = "kitāb", meaning = "kitob", category = "uy", exampleArabic = "كِتَابٌ جَدِيدٌ", exampleMeaning = "yangi kitob"),
        Word(arabic = "قَلَم", transliteration = "qalam", meaning = "ruchka", category = "uy", exampleArabic = "قَلَمٌ أَزْرَقُ", exampleMeaning = "ko'k ruchka"),
        Word(arabic = "بَيْت", transliteration = "bayt", meaning = "uy", category = "uy", exampleArabic = "بَيْتٌ كَبِيرٌ", exampleMeaning = "katta uy"),
        Word(arabic = "بَاب", transliteration = "bāb", meaning = "eshik", category = "uy", exampleArabic = "بَابٌ مَفْتُوحٌ", exampleMeaning = "ochiq eshik"),
        Word(arabic = "مِفْتَاح", transliteration = "miftāḥ", meaning = "kalit", category = "uy", exampleArabic = "مِفْتَاحٌ صَغِيرٌ", exampleMeaning = "kichkina kalit"),
        Word(arabic = "سَرِير", transliteration = "sarīr", meaning = "karavot", category = "uy", exampleArabic = "سَرِيرٌ مُرِيحٌ", exampleMeaning = "qulay karavot"),
        Word(arabic = "مَاء", transliteration = "māʾ", meaning = "suv", category = "ovqat", exampleArabic = "مَاءٌ بَارِدٌ", exampleMeaning = "sovuq suv"),
        Word(arabic = "خُبْز", transliteration = "xubz", meaning = "non", category = "ovqat", exampleArabic = "خُبْزٌ طَازَجٌ", exampleMeaning = "yangi non"),
        Word(arabic = "حَلِيب", transliteration = "ḥalīb", meaning = "sut", category = "ovqat", exampleArabic = "حَلِيبٌ سَاخِنٌ", exampleMeaning = "issiq sut"),
        Word(arabic = "تُفَّاح", transliteration = "tuffāḥ", meaning = "olma", category = "ovqat", exampleArabic = "تُفَّاحٌ أَحْمَرُ", exampleMeaning = "qizil olma"),
        Word(arabic = "شَاي", transliteration = "shāy", meaning = "choy", category = "ovqat", exampleArabic = "شَايٌ أَخْضَرُ", exampleMeaning = "ko'k choy"),
        Word(arabic = "سَيَّارَة", transliteration = "sayyāra", meaning = "mashina", category = "shahar", exampleArabic = "سَيَّارَةٌ سَرِيعَةٌ", exampleMeaning = "tez mashina"),
        Word(arabic = "طَائِرَة", transliteration = "ṭāʾira", meaning = "samolyot", category = "shahar", exampleArabic = "طَائِرَةٌ كَبِيرَةٌ", exampleMeaning = "katta samolyot"),
        Word(arabic = "فُنْدُق", transliteration = "funduq", meaning = "mehmonxona", category = "shahar", exampleArabic = "فُنْدُقٌ جَمِيلٌ", exampleMeaning = "chiroyli mehmonxona"),
        Word(arabic = "سُوق", transliteration = "sūq", meaning = "bozor", category = "shahar", exampleArabic = "سُوقٌ قَدِيمٌ", exampleMeaning = "eski bozor"),
        Word(arabic = "مَدْرَسَة", transliteration = "madrasa", meaning = "maktab", category = "shahar", exampleArabic = "مَدْرَسَةٌ قَرِيبَةٌ", exampleMeaning = "yaqin maktab"),
        Word(arabic = "شَمْس", transliteration = "shams", meaning = "quyosh", category = "tabiat", exampleArabic = "شَمْسٌ حَارَّةٌ", exampleMeaning = "issiq quyosh"),
        Word(arabic = "قَمَر", transliteration = "qamar", meaning = "oy", category = "tabiat", exampleArabic = "قَمَرٌ جَمِيلٌ", exampleMeaning = "chiroyli oy"),
        Word(arabic = "بَحْر", transliteration = "baḥr", meaning = "dengiz", category = "tabiat", exampleArabic = "بَحْرٌ أَزْرَقُ", exampleMeaning = "moviy dengiz"),
        Word(arabic = "شَجَرَة", transliteration = "shajara", meaning = "daraxt", category = "tabiat", exampleArabic = "شَجَرَةٌ طَوِيلَةٌ", exampleMeaning = "baland daraxt"),
        Word(arabic = "وَاحِد", transliteration = "vāḥid", meaning = "bir", category = "raqam", exampleArabic = "كِتَابٌ وَاحِدٌ", exampleMeaning = "bitta kitob"),
        Word(arabic = "اِثْنَان", transliteration = "ithnān", meaning = "ikki", category = "raqam", exampleArabic = "قَلَمَانِ اِثْنَانِ", exampleMeaning = "ikkita ruchka"),
        Word(arabic = "ثَلَاثَة", transliteration = "thalātha", meaning = "uch", category = "raqam", exampleArabic = "ثَلَاثَةُ بُيُوتٍ", exampleMeaning = "uchta uy"),
    )
}
