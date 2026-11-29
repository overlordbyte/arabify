package uz.arabify.domain.model

/**
 * Katalogdagi bitta kurs.
 *
 * @param price Narx matni. Bepul kurs uchun null.
 * @param color Kurs rasmi foni (ARGB son, masalan 0xFF0E6E62).
 */
data class Course(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val glyph: String,
    val color: Long,
    val lessonCount: Int,
    val gameCount: Int,
    val materialCount: Int,
    val level: String,
    val price: String?,
    val description: String,
    val whatYouLearn: List<String>,
)

/** Kurs dasturidagi bitta bo'lim (modul). */
data class CourseModule(
    val title: String,
    val lessonCount: Int,
)

/** Yuklab olinadigan material: PDF yoki MP3. */
data class Material(
    val type: String,
    val title: String,
    val info: String,
)

/** Video darsdagi bitta bo'lim (vaqt belgisi). */
data class VideoChapter(
    val time: String,
    val title: String,
    val seconds: Int,
)
