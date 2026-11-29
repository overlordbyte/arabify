package uz.arabify.domain.model

/**
 * "Eshiting va harfni tanlang" o'yinidagi bitta savol.
 *
 * @param soundArabic Ovoz chiqariladigan matn (harfning arabcha nomi).
 * @param answer      To'g'ri javob (harf).
 * @param options     Tanlash uchun 4 ta harf.
 * @param explanation Javobdan keyin ko'rsatiladigan izoh.
 */
data class QuizQuestion(
    val soundArabic: String,
    val answer: String,
    val options: List<String>,
    val explanation: String,
)

/** "Juftini toping" o'yinidagi bitta juftlik: harf va uning tovushi. */
data class MatchPair(
    val letterIndex: Int,
    val glyph: String,
    val sound: String,
)
