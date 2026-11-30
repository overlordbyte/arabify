package uz.arabify.ui.screens.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import uz.arabify.AppContainer
import uz.arabify.domain.model.LessonState
import uz.arabify.domain.model.PathLesson
import uz.arabify.domain.repository.LessonRepository
import uz.arabify.domain.repository.UserRepository

/** Bosh sahifada ko'rinadigan hamma narsa. */
data class HomeUiState(
    val userInitial: String = "A",
    val lessons: List<PathLesson> = emptyList(),
    val selectedIndex: Int = 2,   // qaysi tugunning kartochkasi ochiq (-1 = hech biri)
    val doneCount: Int = 2,
    val totalCount: Int = 7,
)

/**
 * Bosh sahifa mantig'i.
 * Foydalanuvchi ma'lumoti o'zgarsa (masalan dars tugatilsa), yo'l avtomatik yangilanadi.
 */
class HomeViewModel(
    private val lessonRepository: LessonRepository = AppContainer.lessonRepository,
    private val userRepository: UserRepository = AppContainer.userRepository,
) : ViewModel() {

    var uiState by mutableStateOf(HomeUiState())
        private set

    init {
        viewModelScope.launch {
            userRepository.user.collect { user ->
                val lessons = lessonRepository.getPath(user.lessonDone)
                // Tugatilgan darslar + "Tā va Sā" ichidagi 2 harf hisobga olinadi (prototipdagi kabi).
                val doneCount = if (user.lessonDone) 4 else 2
                uiState = uiState.copy(
                    userInitial = user.displayName.take(1).uppercase(),
                    lessons = lessons,
                    doneCount = doneCount,
                )
            }
        }
    }

    /** Tugunni bosganda: kartochkani ochadi yoki yopadi. */
    fun onLessonClick(index: Int) {
        val newIndex = if (uiState.selectedIndex == index) -1 else index
        uiState = uiState.copy(selectedIndex = newIndex)
    }

    /** Tugun ochiq (yopilmagan) bo'lsa, unga kirish mumkin. */
    fun canOpen(lesson: PathLesson): Boolean {
        return lesson.state != LessonState.LOCKED
    }
}
