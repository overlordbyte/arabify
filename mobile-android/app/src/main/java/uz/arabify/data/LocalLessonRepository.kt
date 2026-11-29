package uz.arabify.data

import uz.arabify.domain.model.LessonState
import uz.arabify.domain.model.PathLesson
import uz.arabify.domain.repository.LessonRepository

/** Dars yo'li. Hozircha birinchi bo'limning 7 ta darsi. */
class LocalLessonRepository : LessonRepository {

    override fun getPath(lessonDone: Boolean): List<PathLesson> {
        // "Tā va Sā" tugatilsa, u DONE bo'ladi va keyingi dars ochiladi.
        val thirdState = if (lessonDone) LessonState.DONE else LessonState.CURRENT
        val fourthState = if (lessonDone) LessonState.CURRENT else LessonState.LOCKED

        return listOf(
            PathLesson(
                id = "alif",
                title = "Alif",
                description = "Tugatilgan. O'yin bilan takrorlashingiz mumkin.",
                glyph = "ا",
                state = LessonState.DONE,
                offsetX = 0,
                letterIndex = 0,
            ),
            PathLesson(
                id = "ba",
                title = "Bā",
                description = "Tugatilgan. Lablar yopilib ochiladi.",
                glyph = "ب",
                state = LessonState.DONE,
                offsetX = -64,
                letterIndex = 1,
            ),
            PathLesson(
                id = "ta-sa",
                title = "Tā va Sā",
                description = "Yangi dars: 2 harf, til va jag' modeli, 2 ta o'yin. Taxminan 6 daqiqa.",
                glyph = "ت ث",
                state = thirdState,
                offsetX = -88,
                letterIndex = 3,
            ),
            PathLesson(
                id = "jim",
                title = "Jīm, Ḥā, Xā",
                description = "Uchta o'xshash harf: nuqta qayerda turishiga qarang.",
                glyph = "ج",
                state = fourthState,
                offsetX = -32,
                letterIndex = 5,
            ),
            PathLesson(
                id = "match",
                title = "Juftini top",
                description = "Avval oldingi darsni tugating.",
                glyph = "",
                state = LessonState.LOCKED,
                offsetX = 40,
                letterIndex = null,
            ),
            PathLesson(
                id = "dal",
                title = "Dāl va Zāl",
                description = "Avval oldingi darsni tugating.",
                glyph = "",
                state = LessonState.LOCKED,
                offsetX = 80,
                letterIndex = null,
            ),
            PathLesson(
                id = "test",
                title = "Bo'lim testi",
                description = "7 harfni tanib, to'g'ri aytib bering.",
                glyph = "",
                state = LessonState.LOCKED,
                offsetX = 32,
                letterIndex = null,
            ),
        )
    }
}
