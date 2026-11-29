package uz.arabify.ui.screens.alphabet

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import uz.arabify.AppContainer
import uz.arabify.data.SoundPlayer
import uz.arabify.domain.model.Letter
import uz.arabify.domain.model.LetterForm
import uz.arabify.domain.repository.LetterRepository
import uz.arabify.domain.repository.UserRepository

data class AlphabetUiState(
    val letters: List<Letter> = emptyList(),
    val progress: List<Float> = emptyList(), // har bir harf uchun 0..1
    val learnedCount: Int = 2,
    val selected: Letter? = null,            // pastdan chiqqan oynadagi harf
    val selectedForms: List<LetterForm> = emptyList(),
)

/** Alifbo jadvali mantig'i. */
class AlphabetViewModel(
    private val letterRepository: LetterRepository = AppContainer.letterRepository,
    private val userRepository: UserRepository = AppContainer.userRepository,
    private val soundPlayer: SoundPlayer = AppContainer.soundPlayer,
) : ViewModel() {

    var uiState by mutableStateOf(AlphabetUiState(letters = letterRepository.getAllLetters()))
        private set

    init {
        viewModelScope.launch {
            userRepository.user.collect { user ->
                uiState = uiState.copy(
                    progress = calculateProgress(user.lessonDone),
                    learnedCount = if (user.lessonDone) 4 else 2,
                )
            }
        }
    }

    /**
     * Har bir harf qanchalik o'rganilgani (prototipdagi kabi):
     * Alif va Bā - to'liq, Tā va Sā - dars tugaganda to'liq, aks holda 40%.
     */
    private fun calculateProgress(lessonDone: Boolean): List<Float> {
        return uiState.letters.map { letter ->
            when {
                letter.index < 2 -> 1f
                letter.index < 4 -> if (lessonDone) 1f else 0.4f
                else -> 0f
            }
        }
    }

    fun onLetterClick(letter: Letter) {
        uiState = uiState.copy(
            selected = letter,
            selectedForms = letterRepository.getForms(letter.index),
        )
        playSound(letter)
    }

    fun onSoundClick() {
        val letter = uiState.selected ?: return
        playSound(letter)
    }

    fun onCloseSheet() {
        uiState = uiState.copy(selected = null)
    }

    private fun playSound(letter: Letter) {
        soundPlayer.playLetter(letter.index)
    }
}
