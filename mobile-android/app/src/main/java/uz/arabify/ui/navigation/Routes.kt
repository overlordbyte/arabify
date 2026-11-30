package uz.arabify.ui.navigation

/**
 * Ilovadagi barcha ekranlar manzili (route).
 * Parametrli manzillar uchun yordamchi funksiyalar bor, masalan [letter].
 */
object Routes {
    const val WELCOME = "welcome"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"

    // Pastki menyudagi 4 ta bo'lim
    const val HOME = "home"
    const val ALPHABET = "alphabet"
    const val DICTIONARY = "dictionary"
    const val COURSES = "courses?tab={tab}"

    const val LETTER = "letter/{index}"
    const val PRONOUNCE = "pronounce/{index}"
    const val QUIZ = "quiz"
    const val MATCH = "match?correct={correct}"
    const val COMPLETE = "complete?correct={correct}"

    const val COURSE = "course/{id}"
    const val CHECKOUT = "checkout/{id}"
    const val VIDEO = "video"
    const val PROFILE = "profile"

    fun letter(index: Int) = "letter/$index"
    fun pronounce(letterIndex: Int) = "pronounce/$letterIndex"
    fun courses(tab: String = "catalog") = "courses?tab=$tab"
    fun course(id: String) = "course/$id"
    fun checkout(id: String) = "checkout/$id"
    fun match(correct: Int) = "match?correct=$correct"
    fun complete(correct: Int) = "complete?correct=$correct"
}
