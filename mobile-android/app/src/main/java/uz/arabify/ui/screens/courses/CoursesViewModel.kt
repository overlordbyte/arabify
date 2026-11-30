package uz.arabify.ui.screens.courses

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import uz.arabify.AppContainer
import uz.arabify.domain.model.Course
import uz.arabify.domain.model.Material
import uz.arabify.domain.repository.CourseRepository
import uz.arabify.domain.repository.UserRepository

/** Kurslar ekranidagi uchta tab. */
enum class CoursesTab(val title: String) {
    CATALOG("Katalog"),
    MINE("Mening kurslarim"),
    MATERIALS("Materiallar"),
}

/** Katalog filtrlari: kalit va nom. */
val courseCategories = listOf(
    "all" to "Hammasi",
    "harf" to "Harflar",
    "talaffuz" to "Talaffuz",
    "soz" to "So'zlar",
    "sayohat" to "Sayohat",
)

data class CoursesUiState(
    val tab: CoursesTab = CoursesTab.CATALOG,
    val allCourses: List<Course> = emptyList(),
    val ownedIds: Set<String> = emptySet(),
    val query: String = "",
    val category: String = "all",
    val materials: List<Material> = emptyList(),
    val downloaded: Set<Int> = emptySet(), // yuklab olingan materiallar raqami
    val lessonDone: Boolean = false,
) {
    /** Qidiruv va filtrga mos kurslar. */
    val visibleCourses: List<Course>
        get() {
            val search = query.trim().lowercase()
            return allCourses.filter { course ->
                val categoryMatches = category == "all" || course.category == category
                val searchMatches = search.isEmpty() || (course.title + " " + course.subtitle).lowercase().contains(search)
                categoryMatches && searchMatches
            }
        }

    val ownedCourses: List<Course>
        get() = allCourses.filter { it.id in ownedIds }

    fun isOwned(course: Course): Boolean = course.id in ownedIds

    /** Kurs ro'yxatidagi o'ng tomondagi yozuv. */
    fun priceText(course: Course): String {
        return when {
            isOwned(course) -> "Sizda bor"
            course.price != null -> course.price + " so'm"
            else -> "Bepul"
        }
    }

    /** "Mening kurslarim"dagi progress (0..1). Hozircha faqat Alifbo asoslari uchun. */
    fun progressOf(course: Course): Float {
        if (course.id != "alif") return 0f
        return if (lessonDone) 0.14f else 0.10f
    }
}

/** Kurslar ekrani mantig'i. */
class CoursesViewModel(
    startTab: CoursesTab,
    private val courseRepository: CourseRepository = AppContainer.courseRepository,
    private val userRepository: UserRepository = AppContainer.userRepository,
) : ViewModel() {

    var uiState by mutableStateOf(
        CoursesUiState(
            tab = startTab,
            allCourses = courseRepository.getAllCourses(),
            materials = courseRepository.getMaterials(),
        ),
    )
        private set

    init {
        // Kurs sotib olinsa, "Sizda bor" yozuvi o'zi paydo bo'ladi.
        viewModelScope.launch {
            userRepository.user.collect { user ->
                uiState = uiState.copy(ownedIds = user.ownedCourseIds, lessonDone = user.lessonDone)
            }
        }
    }

    fun onTabClick(tab: CoursesTab) {
        uiState = uiState.copy(tab = tab)
    }

    fun onQueryChange(query: String) {
        uiState = uiState.copy(query = query)
    }

    fun onCategoryClick(category: String) {
        uiState = uiState.copy(category = category)
    }

    /** Materialni "yuklab olish" (hozircha faqat belgini almashtiradi). */
    fun onMaterialClick(index: Int) {
        val downloaded = uiState.downloaded
        val newSet = if (index in downloaded) downloaded - index else downloaded + index
        uiState = uiState.copy(downloaded = newSet)
    }
}
