package uz.arabify.data

import uz.arabify.domain.model.Course
import uz.arabify.domain.model.CourseModule
import uz.arabify.domain.model.Material
import uz.arabify.domain.model.VideoChapter
import uz.arabify.domain.repository.CourseRepository

/** [CourseRepository]ning ilova ichidagi ma'lumotlardan ishlaydigan varianti. */
class LocalCourseRepository : CourseRepository {

    override fun getAllCourses(): List<Course> {
        return CourseData.courses
    }

    override fun getCourse(id: String): Course {
        return CourseData.courses.first { it.id == id }
    }

    override fun getModules(courseId: String): List<CourseModule> {
        // Darslarni 4 bo'limga taxminan teng bo'lamiz (prototipdagi kabi).
        val course = getCourse(courseId)
        val perModule = course.lessonCount / 4
        return CourseData.moduleTitles.mapIndexed { i, title ->
            val isLast = i == CourseData.moduleTitles.size - 1
            val count = if (isLast) course.lessonCount - perModule * 3 else perModule
            CourseModule(title = title, lessonCount = count)
        }
    }

    override fun getMaterials(): List<Material> {
        return CourseData.materials
    }

    override fun getVideoChapters(): List<VideoChapter> {
        return CourseData.videoChapters
    }
}
