package uz.arabify.domain.model

/**
 * Arab alifbosidagi bitta harf.
 *
 * @param index      Harfning alifbodagi tartib raqami (0 dan 27 gacha).
 * @param glyph      Harfning o'zi, masalan "ب".
 * @param name       O'zbekcha nomi, masalan "Bā".
 * @param sound      Lotin harflarida qanday eshitilishi, masalan "b".
 * @param joinsLeft  Harf o'zidan keyingi harfga ulanadimi (ا, د, ر, و kabilar ulanmaydi).
 * @param arabicName Harfning arabcha nomi, masalan "باء". Ovoz chiqarish uchun kerak.
 */
data class Letter(
    val index: Int,
    val glyph: String,
    val name: String,
    val sound: String,
    val joinsLeft: Boolean,
    val arabicName: String,
)

/** Harfning so'z ichidagi bitta shakli: masalan "Boshida" -> "ثـ". */
data class LetterForm(
    val label: String,
    val glyph: String,
)

/** Harf darsidagi misol so'z. */
data class ExampleWord(
    val arabic: String,
    val transliteration: String,
    val meaning: String,
)
