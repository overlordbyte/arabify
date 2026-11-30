package uz.arabify.ui.screens.dictionary

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import uz.arabify.AppContainer
import uz.arabify.data.SoundPlayer
import uz.arabify.domain.model.Word
import uz.arabify.domain.repository.WordRepository

/** Lug'at bo'limlari: kalit (ma'lumotdagi) va nom (ekrandagi). */
val wordCategories = listOf(
    "all" to "Hammasi",
    "uy" to "Uy",
    "ovqat" to "Ovqat",
    "shahar" to "Shahar",
    "tabiat" to "Tabiat",
    "raqam" to "Raqamlar",
)

/** Bo'lim kalitidan uning nomini topadi: "uy" -> "Uy". */
fun categoryName(key: String): String {
    return wordCategories.firstOrNull { it.first == key }?.second ?: ""
}

data class DictionaryUiState(
    val allWords: List<Word>,
    val query: String = "",
    val category: String = "all",
    val openWord: Word? = null, // ochilgan (misoli ko'rinadigan) so'z
) {
    /** Qidiruv va bo'limga mos so'zlar. */
    val visibleWords: List<Word>
        get() {
            val search = removeVowelMarks(query.trim()).lowercase()
            return allWords.filter { word ->
                val categoryMatches = category == "all" || word.category == category
                val searchMatches = search.isEmpty() ||
                    removeVowelMarks(word.arabic).contains(search) ||
                    word.transliteration.lowercase().contains(search) ||
                    word.meaning.lowercase().contains(search)
                categoryMatches && searchMatches
            }
        }
}

/**
 * Arabcha harakat belgilarini (fatha, kasra va h.k.) olib tashlaydi.
 * Shunda "كتاب" deb qidirilsa ham "كِتَاب" topiladi.
 */
fun removeVowelMarks(text: String): String {
    return text.filter { char -> char !in 'ً'..'ْ' && char != 'ٰ' }
}

/** Lug'at mantig'i. */
class DictionaryViewModel(
    private val wordRepository: WordRepository = AppContainer.wordRepository,
    private val soundPlayer: SoundPlayer = AppContainer.soundPlayer,
) : ViewModel() {

    var uiState by mutableStateOf(DictionaryUiState(allWords = wordRepository.getAllWords()))
        private set

    fun onQueryChange(query: String) {
        uiState = uiState.copy(query = query, openWord = null)
    }

    fun onCategoryClick(category: String) {
        uiState = uiState.copy(category = category, openWord = null)
    }

    fun onWordClick(word: Word) {
        val newOpen = if (uiState.openWord == word) null else word
        uiState = uiState.copy(openWord = newOpen)
    }

    fun onSoundClick(word: Word) {
        soundPlayer.speak(word.arabic)
    }

    fun onResetClick() {
        uiState = uiState.copy(query = "", category = "all")
    }
}
