package uz.arabify.ui.screens.video

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uz.arabify.AppContainer
import uz.arabify.domain.model.VideoChapter
import uz.arabify.domain.repository.CourseRepository

/** Video uzunligi (soniya): 8 daqiqa 30 soniya. */
const val VIDEO_LENGTH_SECONDS = 510

data class VideoLessonUiState(
    val chapters: List<VideoChapter>,
    val seconds: Int = 134, // hozirgi vaqt (prototipdagi kabi 02:14 dan)
    val playing: Boolean = false,
) {
    /** Hozir qaysi bo'lim ko'rsatilmoqda. */
    val currentChapter: Int
        get() = chapters.indexOfLast { seconds >= it.seconds }.coerceAtLeast(0)
}

/** Soniyalarni "02:14" ko'rinishiga o'tkazadi. */
fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return minutes.toString().padStart(2, '0') + ":" + seconds.toString().padStart(2, '0')
}

/**
 * Video dars mantig'i.
 * Hozircha haqiqiy video yo'q: vaqt hisoblagichi videoni taqlid qiladi.
 * Videolar backend'ga yuklangach, bu yerga ExoPlayer (Media3) ulanadi.
 */
class VideoLessonViewModel(
    private val courseRepository: CourseRepository = AppContainer.courseRepository,
) : ViewModel() {

    var uiState by mutableStateOf(VideoLessonUiState(chapters = courseRepository.getVideoChapters()))
        private set

    private var timerJob: Job? = null

    fun onPlayPauseClick() {
        if (uiState.playing) {
            pause()
            return
        }
        uiState = uiState.copy(playing = true)
        timerJob = viewModelScope.launch {
            // Har 250 millisoniyada 1 soniya oldinga (tezlashtirilgan ko'rinish).
            while (uiState.seconds < VIDEO_LENGTH_SECONDS) {
                delay(250)
                uiState = uiState.copy(seconds = uiState.seconds + 1)
            }
            uiState = uiState.copy(playing = false)
        }
    }

    fun onChapterClick(chapter: VideoChapter) {
        uiState = uiState.copy(seconds = chapter.seconds)
    }

    private fun pause() {
        timerJob?.cancel()
        timerJob = null
        uiState = uiState.copy(playing = false)
    }
}
