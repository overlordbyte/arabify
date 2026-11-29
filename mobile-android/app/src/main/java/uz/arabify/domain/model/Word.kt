package uz.arabify.domain.model

/**
 * Lug'atdagi bitta so'z.
 *
 * @param arabic          Arabcha yozilishi (harakatlari bilan).
 * @param transliteration Lotincha o'qilishi.
 * @param meaning         O'zbekcha ma'nosi.
 * @param category        Bo'lim: "uy", "ovqat", "shahar", "tabiat" yoki "raqam".
 * @param exampleArabic   Shu so'z ishlatilgan qisqa ibora.
 * @param exampleMeaning  Iboraning tarjimasi.
 */
data class Word(
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val category: String,
    val exampleArabic: String,
    val exampleMeaning: String,
)
