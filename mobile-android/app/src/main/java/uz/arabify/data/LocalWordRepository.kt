package uz.arabify.data

import uz.arabify.domain.model.Word
import uz.arabify.domain.repository.WordRepository

/** [WordRepository]ning ilova ichidagi ma'lumotlardan ishlaydigan varianti. */
class LocalWordRepository : WordRepository {

    override fun getAllWords(): List<Word> {
        return WordData.words
    }
}
