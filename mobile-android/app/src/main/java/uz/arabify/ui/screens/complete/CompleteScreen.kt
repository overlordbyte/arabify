package uz.arabify.ui.screens.complete

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.arabify.ui.components.ArabicText
import uz.arabify.ui.components.Fanak
import uz.arabify.ui.components.PrimaryButton
import uz.arabify.ui.components.SecondaryButton
import uz.arabify.ui.components.card
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/**
 * Dars tugaganini ko'rsatadi.
 * Bu ekranda o'zgaradigan holat yo'q, shuning uchun ViewModel kerak emas.
 *
 * @param accuracyPercent Aniqlik foizi (o'yin natijasidan hisoblanadi).
 */
@Composable
fun CompleteScreen(
    accuracyPercent: Int,
    onBackToPath: () -> Unit,
    onPracticeAgain: () -> Unit,
) {
    val colors = AppTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .systemBarsPadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Fanak(size = 150.dp, happy = true)
            Text(text = "Dars tugadi!", style = TextStyles.title, color = colors.text, modifier = Modifier.padding(top = 16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                Text(text = "Endi ", style = TextStyles.body, color = colors.textSecondary)
                ArabicText(text = "ت", size = 18.sp, color = colors.textSecondary)
                Text(text = " va ", style = TextStyles.body, color = colors.textSecondary)
                ArabicText(text = "ث", size = 18.sp, color = colors.textSecondary)
                Text(text = " harflarini tanib, farqlay olasiz.", style = TextStyles.body, color = colors.textSecondary)
            }

            // Natijalar: aniqlik, vaqt, harflar
            Row(
                modifier = Modifier
                    .padding(top = 24.dp)
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .card(),
            ) {
                ResultCell(value = "$accuracyPercent%", label = "Aniqlik", modifier = Modifier.weight(1f))
                VerticalLine()
                ResultCell(value = "4:12", label = "Vaqt", modifier = Modifier.weight(1f))
                VerticalLine()
                ResultCell(value = "4/28", label = "Harflar", modifier = Modifier.weight(1f))
            }

            Row(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.muted)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(text = "Keyingi dars", style = TextStyles.small, color = colors.textSecondary, modifier = Modifier.weight(1f))
                Text(text = "Jīm, Ḥā, Xā", style = TextStyles.smallBold.copy(fontWeight = FontWeight(800)), color = colors.text)
            }
        }

        PrimaryButton(text = "Dars yo'liga qaytish", onClick = onBackToPath)
        SecondaryButton(text = "Yana mashq qilish", onClick = onPracticeAgain, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun ResultCell(value: String, label: String, modifier: Modifier) {
    Column(
        modifier = modifier.padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = value, style = TextStyles.heading, color = AppTheme.colors.text, textAlign = TextAlign.Center)
        Text(text = label, style = TextStyles.caption.copy(fontSize = 12.sp), color = AppTheme.colors.textSecondary)
    }
}

@Composable
private fun VerticalLine() {
    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(AppTheme.colors.border))
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun CompletePreview() {
    ArabifyTheme {
        CompleteScreen(accuracyPercent = 63, onBackToPath = {}, onPracticeAgain = {})
    }
}
