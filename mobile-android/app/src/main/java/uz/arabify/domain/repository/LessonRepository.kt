package uz.arabify.domain.repository

import uz.arabify.domain.model.PathLesson

/** Bosh sahifadagi dars yo'li. */
interface LessonRepository {
    /**
     * Dars yo'lidagi barcha tugunlar.
     * @param lessonDone "Tā va Sā" darsi tugatilganmi. Shunga qarab keyingi dars ochiladi.
     */
    fun getPath(lessonDone: Boolean): List<PathLesson>
}
