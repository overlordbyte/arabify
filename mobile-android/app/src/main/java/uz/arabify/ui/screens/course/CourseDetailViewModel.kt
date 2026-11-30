package uz.arabify.ui.screens.course

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import uz.arabify.AppContainer
import uz.arabify.domain.model.Course
import uz.arabify.domain.model.CourseModule
import uz.arabify.domain.repository.CourseRepository
import uz.arabify.domain.repository.UserRepository

data class CourseDetailUiState(
    val course: Course,
    val modules: List<CourseModule>,
    val owned: Boolean = false,
) {
    /** Bo'limni ochish mumkinmi: birinchi bo'lim doim bepul, qolganlari sotib olingandan keyin. */
    fun isModuleOpen(index: Int): Boolean = index == 0 || owned

    /** Bo'lim yonidagi yozuv: "Ochiq", "1-dars bepul" yoki "Yopiq". */
    fun moduleTag(index: Int): String {
        return when {
            owned -> "Ochiq"
            index == 0 -> "1-dars bepul"
            else -> "Yopiq"
        }
    }
}

/** Kurs sahifasi mantig'i. */
class CourseDetailViewModel(
    courseId: String,
    private val courseRepository: CourseRepository = AppContainer.courseRepository,
    private val userRepository: UserRepository = AppContainer.userRepository,
) : ViewModel() {

    var uiState by mutableStateOf(
        CourseDetailUiState(
            course = courseRepository.getCourse(courseId),
            modules = courseRepository.getModules(courseId),
        ),
    )
        private set

    init {
        // Sotib olingandan keyin orqaga qaytilsa, sahifa "Davom etish" holatiga o'tadi.
        viewModelScope.launch {
            userRepository.user.collect { user ->
                uiState = uiState.copy(owned = courseId in user.ownedCourseIds)
            }
        }
    }
}
