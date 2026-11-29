package uz.arabify.domain.model

/** Dars yo'lidagi darsning holati. */
enum class LessonState {
    DONE,
    CURRENT,
    LOCKED,
}

/**
 * Bosh sahifadagi "dars yo'li"dagi bitta tugun.
 *
 * @param glyph       Joriy dars tugunida ko'rinadigan harflar.
 * @param offsetX     Tugunning markazdan chapga/o'ngga siljishi (dp). Yo'l ilonizi ko'rinishi uchun.
 * @param letterIndex Bu dars qaysi harfdan boshlanadi (yo'q bo'lsa null).
 */
data class PathLesson(
    val id: String,
    val title: String,
    val description: String,
    val glyph: String,
    val state: LessonState,
    val offsetX: Int,
    val letterIndex: Int?,
)
