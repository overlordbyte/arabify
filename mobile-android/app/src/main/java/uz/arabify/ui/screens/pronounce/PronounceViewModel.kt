package uz.arabify.ui.screens.pronounce

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uz.arabify.AppContainer
import uz.arabify.data.SoundPlayer
import uz.arabify.domain.model.Letter
import uz.arabify.domain.model.Pronunciation
import uz.arabify.domain.repository.LetterRepository

/** Talaffuzning uch bosqichi nomlari. */
val phaseNames = listOf("Tayyorlanish", "Talaffuz nuqtasi", "Qo'yib yuborish")

/** Kamera ko'rinishlari: kalit (JavaScript uchun) va nom (ekranda). */
val cameraViews = listOf(
    "front" to "Old",
    "mouth" to "Og'iz",
    "side" to "Yon",
)

data class PronounceUiState(
    val letters: List<Letter>,
    val pronunciations: List<Pronunciation>,
    val selected: Int,          // tanlangan harf raqami
    val phase: Int = 0,         // 0, 1 yoki 2
    val playing: Boolean = false,
    val view: String = "front",
    val cut: Boolean = false,
    val slow: Boolean = false,
    val showSkin: Boolean = true,
    val showBone: Boolean = true,
    val showTeeth: Boolean = true,
) {
    val letter: Letter get() = letters[selected]
    val pronunciation: Pronunciation get() = pronunciations[selected]

    /** 3D modelga beriladigan holat nomi. */
    val pose: String
        get() = when (phase) {
            1 -> pronunciation.pose
            2 -> "release"
            else -> "rest"
        }
}

/** "Til va jag' modeli" ekrani mantig'i. */
class PronounceViewModel(
    letterIndex: Int,
    private val letterRepository: LetterRepository = AppContainer.letterRepository,
    private val soundPlayer: SoundPlayer = AppContainer.soundPlayer,
) : ViewModel() {

    var uiState by mutableStateOf(
        PronounceUiState(
            letters = letterRepository.getAllLetters(),
            pronunciations = letterRepository.getAllPronunciations(),
            selected = letterIndex,
        ),
    )
        private set

    private var playJob: Job? = null

    fun onLetterClick(index: Int) {
        stopPlaying()
        uiState = uiState.copy(selected = index, phase = 0)
    }

    fun onPhaseClick(phase: Int) {
        stopPlaying()
        uiState = uiState.copy(phase = phase)
    }

    /**
     * Harakatni boshidan oxirigacha ko'rsatadi:
     * tayyorlanish -> talaffuz nuqtasi -> qo'yib yuborish (shu payt ovoz chiqadi) -> yana tayyorlanish.
     * Ikkinchi marta bosilsa, to'xtaydi.
     */
    fun onPlayClick() {
        if (uiState.playing) {
            stopPlaying()
            return
        }
        val step = if (uiState.slow) 1600L else 900L
        playJob = viewModelScope.launch {
            uiState = uiState.copy(playing = true, phase = 0)
            delay(step * 6 / 10)
            uiState = uiState.copy(phase = 1)
            delay(step)
            uiState = uiState.copy(phase = 2)
            soundPlayer.playLetter(uiState.letter.index, slow = uiState.slow)
            delay(step * 12 / 10)
            uiState = uiState.copy(phase = 0, playing = false)
        }
    }

    private fun stopPlaying() {
        playJob?.cancel()
        playJob = null
        uiState = uiState.copy(playing = false)
    }

    fun onSoundClick() {
        soundPlayer.playLetter(uiState.letter.index, slow = uiState.slow)
    }

    fun onViewClick(view: String) {
        uiState = uiState.copy(view = view)
    }

    /** Yon kesim yoqilsa, kamera avtomatik yon tomonga o'tadi. */
    fun onCutClick() {
        val newCut = !uiState.cut
        val newView = if (newCut) "side" else uiState.view
        uiState = uiState.copy(cut = newCut, view = newView)
    }

    fun onSlowClick() {
        uiState = uiState.copy(slow = !uiState.slow)
    }

    fun onSkinClick() {
        uiState = uiState.copy(showSkin = !uiState.showSkin)
    }

    fun onBoneClick() {
        uiState = uiState.copy(showBone = !uiState.showBone)
    }

    fun onTeethClick() {
        uiState = uiState.copy(showTeeth = !uiState.showTeeth)
    }
}
