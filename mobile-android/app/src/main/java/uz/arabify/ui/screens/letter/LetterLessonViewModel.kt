package uz.arabify.ui.screens.letter

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uz.arabify.AppContainer
import uz.arabify.data.SoundPlayer
import uz.arabify.domain.model.ExampleWord
import uz.arabify.domain.model.Letter
import uz.arabify.domain.model.LetterForm
import uz.arabify.domain.repository.LetterRepository

/** "Aytib ko'ring" mashqining holati. */
enum class RecordingState {
    IDLE,       // hali bosilmagan
    LISTENING,  // "Tinglayapman..."
    HEARD,      // natija ko'rsatilgan
}

data class LetterLessonUiState(
    val letter: Letter,
    val ipa: String,
    val tip: String,
    val forms: List<LetterForm>,
    val examples: List<ExampleWord>,
    val selectedForm: Int = 0,
    val recording: RecordingState = RecordingState.IDLE,
) {
    /** Tanlangan shaklga mos misol so'z (bo'lmasa null). */
    val currentExample: ExampleWord? get() = examples.getOrNull(selectedForm)
}

/**
 * Bitta harf darsi mantig'i.
 * @param letterIndex Qaysi harf darsi ochilgani.
 */
class LetterLessonViewModel(
    letterIndex: Int,
    private val letterRepository: LetterRepository = AppContainer.letterRepository,
    private val soundPlayer: SoundPlayer = AppContainer.soundPlayer,
) : ViewModel() {

    var uiState by mutableStateOf(
        LetterLessonUiState(
            letter = letterRepository.getLetter(letterIndex),
            ipa = letterRepository.getIpa(letterIndex),
            tip = letterRepository.getTip(letterIndex),
            forms = letterRepository.getForms(letterIndex),
            examples = letterRepository.getExamples(letterIndex),
        ),
    )
        private set

    fun onFormClick(index: Int) {
        uiState = uiState.copy(selectedForm = index)
    }

    fun onListenClick() {
        soundPlayer.playLetter(uiState.letter.index)
    }

    fun onExampleSoundClick() {
        val example = uiState.currentExample ?: return
        soundPlayer.speak(example.arabic)
    }

    /**
     * "Aytib ko'ring": hozircha talaffuzni tekshirish taqlid qilinadi (prototipdagi kabi).
     * Haqiqiy tekshiruv backend'dagi nutqni aniqlash xizmatiga ulanadi.
     */
    fun onRecordClick() {
        if (uiState.recording == RecordingState.LISTENING) return
        uiState = uiState.copy(recording = RecordingState.LISTENING)
        viewModelScope.launch {
            delay(1800)
            uiState = uiState.copy(recording = RecordingState.HEARD)
        }
    }
}
