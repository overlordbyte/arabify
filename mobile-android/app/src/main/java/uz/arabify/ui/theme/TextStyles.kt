package uz.arabify.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Tez-tez ishlatiladigan matn uslublari.
 * Rang bu yerda berilmaydi: rangni Text(color = ...) orqali beramiz.
 */
object TextStyles {

    /** Katta sarlavha: "Natijalarni saqlash uchun akkaunt yarating". */
    val title = TextStyle(fontFamily = Manrope, fontWeight = FontWeight(800), fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.4).sp)

    /** Sahifa nomi: "Alifbo", "Kurslar". */
    val pageTitle = TextStyle(fontFamily = Manrope, fontWeight = FontWeight(800), fontSize = 26.sp, letterSpacing = (-0.3).sp)

    /** O'rta sarlavha: "Eshiting va harfni tanlang". */
    val heading = TextStyle(fontFamily = Manrope, fontWeight = FontWeight(800), fontSize = 22.sp, lineHeight = 28.sp)

    /** Tepa paneldagi sarlavha: "Til va jag' modeli". */
    val topBar = TextStyle(fontFamily = Manrope, fontWeight = FontWeight(800), fontSize = 18.sp)

    /** Qalin oddiy matn (16). */
    val bodyBold = TextStyle(fontFamily = Manrope, fontWeight = FontWeight(800), fontSize = 16.sp, lineHeight = 22.sp)

    /** Oddiy matn (16). */
    val body = TextStyle(fontFamily = Manrope, fontWeight = FontWeight(500), fontSize = 16.sp, lineHeight = 24.sp)

    /** Kichik matn (14). */
    val small = TextStyle(fontFamily = Manrope, fontWeight = FontWeight(500), fontSize = 14.sp, lineHeight = 20.sp)

    /** Kichik qalin matn (14). */
    val smallBold = TextStyle(fontFamily = Manrope, fontWeight = FontWeight(700), fontSize = 14.sp, lineHeight = 20.sp)

    /** Eng kichik matn (13). */
    val caption = TextStyle(fontFamily = Manrope, fontWeight = FontWeight(500), fontSize = 13.sp, lineHeight = 19.sp)

    /** Tugmadagi matn. */
    val button = TextStyle(fontFamily = Manrope, fontWeight = FontWeight(800), fontSize = 16.sp, letterSpacing = 0.3.sp)

    /** Kichik bosh harfli belgi: "YANGI HARF", "QATLAMLAR". */
    val label = TextStyle(fontFamily = JetBrainsMono, fontWeight = FontWeight(500), fontSize = 12.sp, letterSpacing = 1.6.sp)

    /** Mono shriftdagi raqamlar: "1/3", "02:14". */
    val mono = TextStyle(fontFamily = JetBrainsMono, fontWeight = FontWeight(500), fontSize = 13.sp)

    /** Arabcha matn uchun uslub. Hajmini o'zimiz beramiz. */
    fun arabic(size: TextUnit, bold: Boolean = false): TextStyle {
        return TextStyle(
            fontFamily = NaskhArabic,
            fontWeight = if (bold) FontWeight(700) else FontWeight(400),
            fontSize = size,
            lineHeight = 1.6.em,
        )
    }
}
