package uz.arabify.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import uz.arabify.domain.model.ThemeMode
import uz.arabify.domain.model.UserProfile
import uz.arabify.domain.repository.UserRepository

/**
 * Foydalanuvchi ma'lumotlarini xotirada saqlaydi.
 * Ilova yopilsa, ma'lumot yo'qoladi. Backend tayyor bo'lgach, shu klass almashtiriladi.
 */
class LocalUserRepository : UserRepository {

    private val _user = MutableStateFlow(UserProfile())
    override val user: StateFlow<UserProfile> = _user.asStateFlow()

    override fun setName(name: String) {
        _user.update { it.copy(name = name) }
    }

    override fun setDailyMinutes(minutes: Int) {
        _user.update { it.copy(dailyMinutes = minutes) }
    }

    override fun markLessonDone() {
        _user.update { it.copy(lessonDone = true) }
    }

    override fun buyCourse(courseId: String) {
        _user.update { it.copy(ownedCourseIds = it.ownedCourseIds + courseId) }
    }

    override fun setSoundOn(on: Boolean) {
        _user.update { it.copy(soundOn = on) }
    }

    override fun setRemindersOn(on: Boolean) {
        _user.update { it.copy(remindersOn = on) }
    }

    override fun setThemeMode(mode: ThemeMode) {
        _user.update { it.copy(themeMode = mode) }
    }

    override fun logOut() {
        _user.value = UserProfile()
    }
}
