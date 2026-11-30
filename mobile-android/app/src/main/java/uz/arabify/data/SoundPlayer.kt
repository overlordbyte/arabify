package uz.arabify.data

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import java.util.Locale
import uz.arabify.domain.repository.UserRepository

/**
 * Ovoz chiqaruvchi yordamchi klass.
 *
 * - Harflar uchun: assets/audio/NN.mp3 fayllari (yozib olingan ovoz).
 * - So'zlar uchun: telefonning o'zidagi arabcha ovoz (TextToSpeech).
 */
class SoundPlayer(
    private val context: Context,
    private val userRepository: UserRepository,
) {

    private var mediaPlayer: MediaPlayer? = null
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false

    /** Harf ovozini chiqaradi. [slow] bo'lsa, sekinroq. */
    fun playLetter(letterIndex: Int, slow: Boolean = false) {
        // Profilda "Ovozli talaffuz" o'chirilgan bo'lsa, hech narsa qilmaymiz.
        if (!userRepository.user.value.soundOn) return
        stop()
        val fileName = "audio/" + letterIndex.toString().padStart(2, '0') + ".mp3"
        try {
            val file = context.assets.openFd(fileName)
            val player = MediaPlayer()
            player.setDataSource(file.fileDescriptor, file.startOffset, file.length)
            file.close()
            player.prepare()
            if (slow) {
                player.playbackParams = player.playbackParams.setSpeed(0.8f)
            }
            player.setOnCompletionListener { it.release() }
            player.start()
            mediaPlayer = player
        } catch (e: Exception) {
            // Fayl topilmasa yoki ovoz ishlamasa, ilova to'xtamasin.
        }
    }

    /** Arabcha matnni ovoz chiqarib o'qiydi. Harf nomi bo'lsa, yozib olingan ovozni ishlatadi. */
    fun speak(arabicText: String) {
        if (!userRepository.user.value.soundOn) return
        val letterIndex = LetterData.letters.indexOfFirst { it.arabicName == arabicText }
        if (letterIndex >= 0) {
            playLetter(letterIndex)
            return
        }

        val tts = textToSpeech
        if (tts == null) {
            // Birinchi marta: TextToSpeech tayyor bo'lgach, matnni o'qiymiz.
            textToSpeech = TextToSpeech(context) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) {
                    textToSpeech?.language = Locale("ar")
                    textToSpeech?.setSpeechRate(0.75f)
                    textToSpeech?.speak(arabicText, TextToSpeech.QUEUE_FLUSH, null, "word")
                }
            }
        } else if (ttsReady) {
            tts.speak(arabicText, TextToSpeech.QUEUE_FLUSH, null, "word")
        }
    }

    fun stop() {
        try {
            mediaPlayer?.release()
        } catch (e: Exception) {
            // e'tiborsiz qoldiramiz
        }
        mediaPlayer = null
    }
}
