package uz.arabify.data

import uz.arabify.domain.model.ExampleWord
import uz.arabify.domain.model.Letter
import uz.arabify.domain.model.LetterForm
import uz.arabify.domain.model.MatchPair
import uz.arabify.domain.model.Pronunciation
import uz.arabify.domain.model.QuizQuestion
import uz.arabify.domain.repository.LetterRepository

/** [LetterRepository]ning ilova ichidagi ma'lumotlardan ishlaydigan varianti. */
class LocalLetterRepository : LetterRepository {

    override fun getAllLetters(): List<Letter> {
        return LetterData.letters
    }

    override fun getLetter(index: Int): Letter {
        return LetterData.letters[index]
    }

    override fun getForms(index: Int): List<LetterForm> {
        val glyph = LetterData.letters[index].glyph
        val joinsLeft = LetterData.letters[index].joinsLeft
        // "ـ" (tatvil) belgisi harfning qaysi tomondan ulanishini ko'rsatadi.
        return if (joinsLeft) {
            listOf(
                LetterForm(label = "Alohida", glyph = glyph),
                LetterForm(label = "Boshida", glyph = glyph + "ـ"),
                LetterForm(label = "O'rtada", glyph = "ـ" + glyph + "ـ"),
                LetterForm(label = "Oxirida", glyph = "ـ" + glyph),
            )
        } else {
            // Bu harflar chapdagi harfga ulanmaydi, shuning uchun boshida ham alohida ko'rinadi.
            listOf(
                LetterForm(label = "Alohida", glyph = glyph),
                LetterForm(label = "Boshida", glyph = glyph),
                LetterForm(label = "O'rtada", glyph = "ـ" + glyph),
                LetterForm(label = "Oxirida", glyph = "ـ" + glyph),
            )
        }
    }

    override fun getExamples(index: Int): List<ExampleWord> {
        return LetterData.examples[index] ?: emptyList()
    }

    override fun getTip(index: Int): String {
        return LetterData.tips[index] ?: "Bu harf uchun batafsil dars tez orada qo'shiladi."
    }

    override fun getIpa(index: Int): String {
        return LetterData.ipa[index] ?: ""
    }

    override fun getAllPronunciations(): List<Pronunciation> {
        return LetterData.pronunciations
    }

    override fun getQuizQuestions(): List<QuizQuestion> {
        return LetterData.quizQuestions
    }

    override fun getMatchPairs(): List<MatchPair> {
        return LetterData.matchPairs
    }
}
