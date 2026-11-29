package uz.arabify.domain.repository

import uz.arabify.domain.model.Word

/** Lug'at so'zlari. */
interface WordRepository {
    fun getAllWords(): List<Word>
}
