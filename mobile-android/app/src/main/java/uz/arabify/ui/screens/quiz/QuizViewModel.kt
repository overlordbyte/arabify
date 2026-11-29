package uz.arabify.ui.screens.quiz

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import uz.arabify.AppContainer
import uz.arabify.data.SoundPlayer
import uz.arabify.domain.model.QuizQuestion
import uz.arabify.domain.repository.LetterRepository

data class QuizUiState(
    val questions: List<QuizQuestion>,
    val current: Int = 0,           // nechanchi savol
    val picked: String? = null,     // tanlangan harf
    val checked: Boolean = false,   // "Tekshirish" bosilganmi
    val correctCount: Int = 0,
) {
    val question: QuizQuestion get() = questions[current]
    val isCorrect: Boolean get() = picked == question.answer
    val isLastQuestion: Boolean get() = current == questions.size - 1

    /** Progress: tekshirilgan savollar soni / jami. */
    val progress: Float
        get() {
            val done = if (checked) current + 1 else current
            return done.toFloat() / questions.size
        }
}

/** "Eshiting va harfni tanlang" o'yini mantig'i. */
class QuizViewModel(
    private val letterRepository: LetterRepository = AppContainer.letterRepository,
    private val soundPlayer: SoundPlayer = AppContainer.soundPlayer,
) : ViewModel() {

    var uiState by mutableStateOf(QuizUiState(questions = letterRepository.getQuizQuestions()))
        private set

    fun onListenClick() {
        soundPlayer.speak(uiState.question.soundArabic)
    }

    fun onOptionClick(option: String) {
        if (uiState.checked) return // tekshirilgandan keyin javobni o'zgartirib bo'lmaydi
        uiState = uiState.copy(picked = option)
    }

    fun onCheckClick() {
        if (uiState.picked == null) return
        val newCorrect = if (uiState.isCorrect) uiState.correctCount + 1 else uiState.correctCount
        uiState = uiState.copy(checked = true, correctCount = newCorrect)
    }

    /**
     * "Davom etish": keyingi savolga o'tadi.
     * @return true bo'lsa, savollar tugadi.
     */
    fun onNextClick(): Boolean {
        if (uiState.isLastQuestion) return true
        uiState = uiState.copy(current = uiState.current + 1, picked = null, checked = false)
        return false
    }
}
