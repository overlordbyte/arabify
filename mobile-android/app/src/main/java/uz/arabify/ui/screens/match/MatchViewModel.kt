package uz.arabify.ui.screens.match

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uz.arabify.AppContainer
import uz.arabify.data.SoundPlayer
import uz.arabify.domain.model.MatchPair
import uz.arabify.domain.repository.LetterRepository
import uz.arabify.domain.repository.UserRepository

/** Tovushlar ustunida juftliklar qaysi tartibda turishi (aralashtirilgan). */
private val soundOrder = listOf(2, 4, 0, 3, 1)

data class MatchUiState(
    val pairs: List<MatchPair>,
    val selectedLetter: Int? = null,   // tanlangan harf (pairs ichidagi raqam)
    val selectedSound: Int? = null,    // tanlangan tovush (pairs ichidagi raqam)
    val matched: Set<Int> = emptySet(), // topilgan juftliklar
    val wrongLetter: Int? = null,      // xato bosilgan juftlik (qizil bo'lib turadi)
    val wrongSound: Int? = null,
) {
    /** Tovushlar ustuni tartibi. */
    val soundColumn: List<Int> get() = soundOrder
    val isFinished: Boolean get() = matched.size == pairs.size
}

/** "Juftini toping" o'yini mantig'i. */
class MatchViewModel(
    private val letterRepository: LetterRepository = AppContainer.letterRepository,
    private val soundPlayer: SoundPlayer = AppContainer.soundPlayer,
    private val userRepository: UserRepository = AppContainer.userRepository,
) : ViewModel() {

    var uiState by mutableStateOf(MatchUiState(pairs = letterRepository.getMatchPairs()))
        private set

    fun onLetterClick(index: Int) {
        if (index in uiState.matched) return
        val sound = uiState.selectedSound
        if (sound != null) {
            tryMatch(letter = index, sound = sound)
        } else {
            uiState = uiState.copy(selectedLetter = index)
        }
    }

    fun onSoundClick(index: Int) {
        if (index in uiState.matched) return
        val letter = uiState.selectedLetter
        if (letter != null) {
            tryMatch(letter = letter, sound = index)
        } else {
            uiState = uiState.copy(selectedSound = index)
        }
    }

    /** Harf va tovush bir juftlikdanmi? Ha bo'lsa - topildi, yo'q bo'lsa - qisqa vaqt qizil. */
    private fun tryMatch(letter: Int, sound: Int) {
        if (letter == sound) {
            uiState = uiState.copy(matched = uiState.matched + letter, selectedLetter = null, selectedSound = null)
            soundPlayer.playLetter(uiState.pairs[letter].letterIndex)
            // Oxirgi juftlik topilsa, dars tugadi: dars yo'lida keyingi dars ochiladi.
            if (uiState.isFinished) {
                userRepository.markLessonDone()
            }
        } else {
            uiState = uiState.copy(wrongLetter = letter, wrongSound = sound, selectedLetter = null, selectedSound = null)
            viewModelScope.launch {
                delay(600)
                uiState = uiState.copy(wrongLetter = null, wrongSound = null)
            }
        }
    }
}
