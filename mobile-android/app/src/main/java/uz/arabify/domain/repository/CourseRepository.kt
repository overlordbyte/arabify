package uz.arabify.domain.repository

import uz.arabify.domain.model.Course
import uz.arabify.domain.model.CourseModule
import uz.arabify.domain.model.Material
import uz.arabify.domain.model.VideoChapter

/** Kurslar katalogi va kurs ichidagi narsalar. */
interface CourseRepository {
    fun getAllCourses(): List<Course>
    fun getCourse(id: String): Course
    fun getModules(courseId: String): List<CourseModule>
    fun getMaterials(): List<Material>
    fun getVideoChapters(): List<VideoChapter>
}
