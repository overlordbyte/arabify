package uz.arabify.ui.screens.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uz.arabify.AppContainer
import uz.arabify.data.ApiException
import uz.arabify.domain.repository.UserRepository

data class LoginUiState(
    val showCodeStep: Boolean = false, // false: forma, true: kodni kiritish
    val name: String = "",
    val phone: String = "",
    val code: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val botUrl: String? = null,        // kod bosqichida: Telegram botni ochish havolasi
)

/**
 * Kirish mantig'i: telefon -> Telegram bot -> 6 xonali kod.
 * SMS yo'q: kodni bot yuboradi, raqamni "kontakt" sifatida ulashgandan keyin.
 */
class LoginViewModel(
    private val userRepository: UserRepository = AppContainer.userRepository,
) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onNameChange(value: String) {
        uiState = uiState.copy(name = value, error = null)
    }

    fun onPhoneChange(value: String) {
        uiState = uiState.copy(phone = value, error = null)
    }

    /** Kod faqat 6 ta raqamdan iborat bo'lishi mumkin. */
    fun onCodeChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(6)
        uiState = uiState.copy(code = digits, error = null)
    }

    /** "Telegram orqali kod olish": telefonni serverga yuboramiz, bot havolasini olamiz. */
    fun onGetCodeClick() {
        if (uiState.loading) return
        val phone = "+998" + uiState.phone.filter { it.isDigit() }.removePrefix("998")
        if (phone.length < 13) {
            uiState = uiState.copy(error = "Telefon raqamni to'liq kiriting")
            return
        }
        userRepository.setName(uiState.name)
        uiState = uiState.copy(loading = true, error = null)
        viewModelScope.launch {
            uiState = try {
                val r = withContext(Dispatchers.IO) { AppContainer.authRepository.start(phone) }
                uiState.copy(loading = false, showCodeStep = true, botUrl = r.botUrl)
            } catch (e: Exception) {
                uiState.copy(loading = false, error = message(e))
            }
        }
    }

    /** Kodni tasdiqlaymiz. Muvaffaqiyatli bo'lsa [onDone] chaqiriladi. */
    fun onConfirmClick(onDone: () -> Unit) {
        if (uiState.loading) return
        if (uiState.code.length != 6) {
            uiState = uiState.copy(error = "6 xonali kodni kiriting")
            return
        }
        uiState = uiState.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { AppContainer.authRepository.verify(uiState.code, uiState.name) }
                uiState = uiState.copy(loading = false)
                onDone()
            } catch (e: Exception) {
                uiState = uiState.copy(loading = false, error = message(e))
            }
        }
    }

    private fun message(e: Exception): String =
        if (e is ApiException) e.message else "Serverga ulanib bo'lmadi. Internetni tekshiring."

    /**
     * Orqaga bosilganda.
     * @return true bo'lsa, ekrandan chiqish kerak.
     */
    fun onBackClick(): Boolean {
        if (uiState.showCodeStep) {
            uiState = uiState.copy(showCodeStep = false, code = "", error = null)
            return false
        }
        return true
    }
}
