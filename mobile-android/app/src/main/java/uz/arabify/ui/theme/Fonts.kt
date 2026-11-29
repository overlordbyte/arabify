package uz.arabify.ui.theme

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import uz.arabify.R

/**
 * Ilovada uchta shrift ishlatiladi (prototipdagi kabi):
 * - Manrope: oddiy matn
 * - Noto Naskh Arabic: arabcha harflar
 * - JetBrains Mono: kichik "texnik" yozuvlar (masalan "1/3", "2-QADAM")
 *
 * Shrift fayllari res/font papkasida. Har biri bitta fayl, qalinligi sozlanadi.
 */
@OptIn(ExperimentalTextApi::class)
private fun weighted(fontRes: Int, weight: Int): Font {
    return Font(
        resId = fontRes,
        weight = FontWeight(weight),
        variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
    )
}

val Manrope = FontFamily(
    weighted(R.font.manrope, 500),
    weighted(R.font.manrope, 700),
    weighted(R.font.manrope, 800),
)

val NaskhArabic = FontFamily(
    weighted(R.font.noto_naskh_arabic, 400),
    weighted(R.font.noto_naskh_arabic, 600),
    weighted(R.font.noto_naskh_arabic, 700),
)

val JetBrainsMono = FontFamily(
    weighted(R.font.jetbrains_mono, 500),
    weighted(R.font.jetbrains_mono, 700),
)
