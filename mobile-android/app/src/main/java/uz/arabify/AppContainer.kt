package uz.arabify

import android.content.Context
import uz.arabify.data.LocalCourseRepository
import uz.arabify.data.LocalLessonRepository
import uz.arabify.data.LocalLetterRepository
import uz.arabify.data.LocalUserRepository
import uz.arabify.data.LocalWordRepository
import uz.arabify.data.SoundPlayer
import uz.arabify.domain.repository.CourseRepository
import uz.arabify.domain.repository.LessonRepository
import uz.arabify.domain.repository.LetterRepository
import uz.arabify.domain.repository.UserRepository
import uz.arabify.domain.repository.WordRepository

/**
 * Ilovadagi barcha "manba"lar (repository) shu yerda bir marta yaratiladi.
 *
 * Bu - qo'lda yozilgan oddiy DI (bog'liqliklarni berish). Hilt yoki Koin ishlatilmagan,
 * chunki shu ko'rinish o'qishga osonroq. Backend tayyor bo'lganda, faqat shu faylda
 * "Local..." klasslarni "Remote..." klasslarga almashtirish kifoya.
 */
object AppContainer {

    val letterRepository: LetterRepository = LocalLetterRepository()
    val lessonRepository: LessonRepository = LocalLessonRepository()
    val wordRepository: WordRepository = LocalWordRepository()
    val courseRepository: CourseRepository = LocalCourseRepository()
    val userRepository: UserRepository = LocalUserRepository()

    /** Ovoz chiqaruvchi. [init] chaqirilgandan keyin ishlaydi. */
    lateinit var soundPlayer: SoundPlayer
        private set

    fun init(context: Context) {
        soundPlayer = SoundPlayer(context.applicationContext, userRepository)
    }
}
