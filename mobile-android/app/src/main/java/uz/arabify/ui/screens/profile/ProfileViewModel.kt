package uz.arabify.ui.screens.profile

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow
import uz.arabify.AppContainer
import uz.arabify.domain.model.ThemeMode
import uz.arabify.domain.model.UserProfile
import uz.arabify.domain.repository.UserRepository

/**
 * Profil mantig'i.
 * Bu ekran faqat foydalanuvchi ma'lumotini ko'rsatadi va o'zgartiradi,
 * shuning uchun alohida UiState o'rniga [user] ning o'zi ishlatiladi.
 */
class ProfileViewModel(
    private val userRepository: UserRepository = AppContainer.userRepository,
) : ViewModel() {

    val user: StateFlow<UserProfile> = userRepository.user

    fun onSoundToggle(on: Boolean) {
        userRepository.setSoundOn(on)
    }

    fun onRemindersToggle(on: Boolean) {
        userRepository.setRemindersOn(on)
    }

    fun onThemeClick(mode: ThemeMode) {
        userRepository.setThemeMode(mode)
    }

    fun onLogOut() {
        AppContainer.authRepository.logOut()
        userRepository.logOut()
    }
}
