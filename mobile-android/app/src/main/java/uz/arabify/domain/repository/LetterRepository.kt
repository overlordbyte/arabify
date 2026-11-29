package uz.arabify.domain.repository

import uz.arabify.domain.model.ExampleWord
import uz.arabify.domain.model.Letter
import uz.arabify.domain.model.LetterForm
import uz.arabify.domain.model.MatchPair
import uz.arabify.domain.model.Pronunciation
import uz.arabify.domain.model.QuizQuestion

/** Harflar, ularning talaffuzi va harf o'yinlari uchun ma'lumot manbai. */
interface LetterRepository {
    fun getAllLetters(): List<Letter>
    fun getLetter(index: Int): Letter

    /** Harfning 4 shakli: alohida, boshida, o'rtada, oxirida. */
    fun getForms(index: Int): List<LetterForm>

    /** Har bir shakl uchun bittadan misol so'z. Misol yo'q bo'lsa bo'sh ro'yxat. */
    fun getExamples(index: Int): List<ExampleWord>

    /** Fanak maslahati. */
    fun getTip(index: Int): String

    /** Xalqaro fonetik belgi (masalan "/θ/"). Yo'q bo'lsa bo'sh matn. */
    fun getIpa(index: Int): String

    /** 28 ta harfning talaffuz ma'lumoti (3D model uchun). */
    fun getAllPronunciations(): List<Pronunciation>

    fun getQuizQuestions(): List<QuizQuestion>
    fun getMatchPairs(): List<MatchPair>
}
