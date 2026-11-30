package uz.arabify.ui.screens.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import uz.arabify.AppContainer
import uz.arabify.domain.repository.UserRepository

data class LoginUiState(
    val showCodeStep: Boolean = false, // false: forma, true: SMS kodini kiritish
    val usePhone: Boolean = true,      // true: telefon, false: email
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val code: String = "",
)

/**
 * Akkaunt yaratish mantig'i.
 * Hozircha haqiqiy SMS yuborilmaydi: backend ulanganda shu yerga qo'shiladi.
 */
class LoginViewModel(
    private val userRepository: UserRepository = AppContainer.userRepository,
) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onUsePhone() {
        uiState = uiState.copy(usePhone = true)
    }

    fun onUseEmail() {
        uiState = uiState.copy(usePhone = false)
    }

    fun onNameChange(value: String) {
        uiState = uiState.copy(name = value)
    }

    fun onPhoneChange(value: String) {
        uiState = uiState.copy(phone = value)
    }

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value)
    }

    /** Kod faqat 4 ta raqamdan iborat bo'lishi mumkin. */
    fun onCodeChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(4)
        uiState = uiState.copy(code = digits)
    }

    /** "Kod olish": ismni saqlaymiz va kod kiritish bosqichiga o'tamiz. */
    fun onGetCodeClick() {
        userRepository.setName(uiState.name)
        uiState = uiState.copy(showCodeStep = true)
    }

    /** "Google bilan" yoki "Telegram bilan": ismni saqlaymiz (kirish keyin ulanadi). */
    fun onSocialLogin() {
        userRepository.setName(uiState.name)
    }

    /**
     * Orqaga bosilganda.
     * @return true bo'lsa, ekrandan chiqish kerak.
     */
    fun onBackClick(): Boolean {
        if (uiState.showCodeStep) {
            uiState = uiState.copy(showCodeStep = false)
            return false
        }
        return true
    }
}
