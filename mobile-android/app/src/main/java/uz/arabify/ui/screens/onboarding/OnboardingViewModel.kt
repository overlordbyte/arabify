package uz.arabify.ui.screens.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import uz.arabify.AppContainer
import uz.arabify.domain.repository.UserRepository

/** Savoldagi bitta javob varianti. */
data class OnboardingOption(
    val glyph: String,
    val title: String,
    val subtitle: String,
)

/** Bitta savol va uning variantlari. */
data class OnboardingQuestion(
    val question: String,
    val options: List<OnboardingOption>,
)

/** Uchta savol (prototipdagi kabi). */
val onboardingQuestions = listOf(
    OnboardingQuestion(
        question = "Arab tilini nima uchun o'rganmoqchisiz?",
        options = listOf(
            OnboardingOption("س", "Sayohat", "Arab davlatlarida yo'l topish va gaplashish"),
            OnboardingOption("ع", "O'qish va ish", "Universitet, ish yoki biznes uchun"),
            OnboardingOption("ث", "Madaniyat va qiziqish", "Kitoblar, filmlar, yangi til"),
            OnboardingOption("؟", "Boshqa sabab", "Shunchaki sinab ko'rmoqchiman"),
        ),
    ),
    OnboardingQuestion(
        question = "Arab harflarini qanchalik bilasiz?",
        options = listOf(
            OnboardingOption("ا", "Umuman bilmayman", "Alifdan boshlaymiz"),
            OnboardingOption("ب", "Bir nechtasini taniyman", "Qisqa test bilan darajangizni aniqlaymiz"),
            OnboardingOption("ج", "O'qiy olaman", "Talaffuzni tuzatishga e'tibor beramiz"),
        ),
    ),
    OnboardingQuestion(
        question = "Kuniga qancha vaqt ajratasiz?",
        options = listOf(
            OnboardingOption("٥", "5 daqiqa", "Yengil: bitta qisqa dars"),
            OnboardingOption("١٠", "10 daqiqa", "Oddiy: dars va takrorlash"),
            OnboardingOption("١٥", "15 daqiqa", "Jiddiy: dars, o'yin va so'zlar"),
            OnboardingOption("٢٠", "20 daqiqa", "Kuchli: hamma mashqlar"),
        ),
    ),
)

/** Har bir variantga mos kunlik daqiqalar (3-savol uchun). */
private val minutesForOption = listOf(5, 10, 15, 20)

data class OnboardingUiState(
    val step: Int = 0,                                  // 0, 1 yoki 2
    val answers: List<Int?> = listOf(null, null, null), // har bir savolga tanlangan variant
) {
    val question: OnboardingQuestion get() = onboardingQuestions[step]
    val selected: Int? get() = answers[step]
    val isLastStep: Boolean get() = step == onboardingQuestions.size - 1
}

/** "Siz haqingizda" savollari mantig'i. */
class OnboardingViewModel(
    private val userRepository: UserRepository = AppContainer.userRepository,
) : ViewModel() {

    var uiState by mutableStateOf(OnboardingUiState())
        private set

    fun onOptionClick(optionIndex: Int) {
        val newAnswers = uiState.answers.toMutableList()
        newAnswers[uiState.step] = optionIndex
        uiState = uiState.copy(answers = newAnswers)
    }

    /**
     * "Davom etish" bosilganda.
     * @return true bo'lsa, savollar tugadi va keyingi ekranga o'tish kerak.
     */
    fun onNextClick(): Boolean {
        val selected = uiState.selected ?: return false
        if (uiState.isLastStep) {
            userRepository.setDailyMinutes(minutesForOption[selected])
            return true
        }
        uiState = uiState.copy(step = uiState.step + 1)
        return false
    }

    /**
     * Orqaga bosilganda.
     * @return true bo'lsa, birinchi savolda edik va ekrandan chiqish kerak.
     */
    fun onBackClick(): Boolean {
        if (uiState.step == 0) return true
        uiState = uiState.copy(step = uiState.step - 1)
        return false
    }
}
