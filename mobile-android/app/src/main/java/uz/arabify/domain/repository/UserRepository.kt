package uz.arabify.domain.repository

import kotlinx.coroutines.flow.StateFlow
import uz.arabify.domain.model.ThemeMode
import uz.arabify.domain.model.UserProfile

/**
 * Foydalanuvchi ma'lumotlari va sozlamalari.
 * [user] o'zgarganda, unga qaragan barcha ekranlar o'zi yangilanadi.
 */
interface UserRepository {
    val user: StateFlow<UserProfile>

    fun setName(name: String)
    fun setDailyMinutes(minutes: Int)
    fun markLessonDone()
    fun buyCourse(courseId: String)
    fun setSoundOn(on: Boolean)
    fun setRemindersOn(on: Boolean)
    fun setThemeMode(mode: ThemeMode)
    fun logOut()
}
