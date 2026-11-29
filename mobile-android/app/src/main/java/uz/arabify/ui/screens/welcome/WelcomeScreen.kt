package uz.arabify.ui.screens.welcome

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.arabify.ui.components.ArabicText
import uz.arabify.ui.components.Fanak
import uz.arabify.ui.components.Logo
import uz.arabify.ui.components.PrimaryButton
import uz.arabify.ui.components.SecondaryButton
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/**
 * Birinchi ekran: ilova haqida qisqa gap va ikkita tugma.
 * Bu ekranda saqlanadigan holat yo'q, shuning uchun ViewModel kerak emas.
 */
@Composable
fun WelcomeScreen(
    onStart: () -> Unit,
    onHaveAccount: () -> Unit,
) {
    val colors = AppTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        BackgroundLetters()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 32.dp),
        ) {
            // Logotip va nom
            Row(verticalAlignment = Alignment.CenterVertically) {
                Logo(size = 40.dp)
                Text(
                    text = "Arabify",
                    style = TextStyles.heading,
                    color = colors.text,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }

            // O'rtadagi tulki va matn
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FloatingFanak()
                ArabicText(text = "أَهْلاً", size = 32.sp, color = colors.primaryText)
                Text(
                    text = "Arab harflarini taning va to'g'ri talaffuz qiling",
                    style = TextStyles.title,
                    color = colors.text,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Fanak bilan qisqa darslar: 28 harf, til va jag' harakati, keyin kundalik so'zlar.",
                    style = TextStyles.body,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }

            // Pastdagi tugmalar
            PrimaryButton(text = "Boshlash", onClick = onStart)
            SecondaryButton(
                text = "Menda akkaunt bor",
                onClick = onHaveAccount,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

/** Tulki sekin tepaga-pastga suzib turadi. */
@Composable
private fun FloatingFanak() {
    val transition = rememberInfiniteTransition(label = "float")
    val offsetY by transition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(animation = tween(1500), repeatMode = RepeatMode.Reverse),
        label = "offsetY",
    )
    Fanak(
        size = 168.dp,
        modifier = Modifier.graphicsLayer { translationY = offsetY * density },
    )
}

/** Fonda och rangdagi katta arabcha harflar (bezak). */
@Composable
private fun BackgroundLetters() {
    val color = AppTheme.colors.arabicWatermark
    Box(modifier = Modifier.fillMaxSize()) {
        ArabicText("ب", size = 120.sp, color = color, modifier = Modifier.align(Alignment.TopEnd).offset(x = (-18).dp, y = 40.dp))
        ArabicText("ج", size = 120.sp, color = color, modifier = Modifier.offset(x = 6.dp, y = 210.dp))
        ArabicText("ق", size = 120.sp, color = color, modifier = Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = 450.dp))
        ArabicText("ث", size = 80.sp, color = color, modifier = Modifier.offset(x = 150.dp, y = 120.dp))
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun WelcomeScreenPreview() {
    ArabifyTheme {
        WelcomeScreen(onStart = {}, onHaveAccount = {})
    }
}
