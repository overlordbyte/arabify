package uz.arabify.domain.model

/** Ilova mavzusi: tizimga qarab, doim yorug' yoki doim qorong'i. */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

/**
 * Foydalanuvchi haqidagi va uning sozlamalari.
 * Hozircha faqat telefon xotirasida (backend keyin ulanadi).
 */
data class UserProfile(
    val name: String = "",
    val dailyMinutes: Int = 10,
    val lessonDone: Boolean = false,
    val ownedCourseIds: Set<String> = setOf("alif"),
    val soundOn: Boolean = true,
    val remindersOn: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
) {
    /** Ism kiritilmagan bo'lsa, prototipdagi kabi "Aziza" ko'rinadi. */
    val displayName: String
        get() = name.trim().ifEmpty { "Aziza" }
}
