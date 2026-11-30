package uz.arabify.ui.screens.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.arabify.ui.components.ArabicText
import uz.arabify.ui.components.BackButton
import uz.arabify.ui.components.Fanak
import uz.arabify.ui.components.PrimaryButton
import uz.arabify.ui.components.ProgressLine
import uz.arabify.ui.components.card
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/** 3 ta savol: nima uchun, qanchalik bilasiz, kuniga qancha vaqt. */
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    onExit: () -> Unit,
    viewModel: OnboardingViewModel = viewModel(),
) {
    val goBack = {
        val shouldExit = viewModel.onBackClick()
        if (shouldExit) onExit()
    }
    // Telefonning "orqaga" tugmasi ham oldingi savolga qaytarsin.
    BackHandler { goBack() }

    OnboardingContent(
        state = viewModel.uiState,
        onOptionClick = viewModel::onOptionClick,
        onNextClick = {
            val finished = viewModel.onNextClick()
            if (finished) onFinished()
        },
        onBackClick = goBack,
    )
}

@Composable
fun OnboardingContent(
    state: OnboardingUiState,
    onOptionClick: (Int) -> Unit,
    onNextClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val total = onboardingQuestions.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .systemBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        // Orqaga, progress va "1/3"
        Row(verticalAlignment = Alignment.CenterVertically) {
            BackButton(onClick = onBackClick)
            ProgressLine(
                progress = (state.step + 1f) / total,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            )
            Text(text = "${state.step + 1}/$total", style = TextStyles.mono, color = colors.textSecondary)
        }

        // Fanak savol beradi
        Row(verticalAlignment = Alignment.Bottom) {
            Fanak(size = 72.dp)
            Text(
                text = state.question.question,
                style = TextStyles.bodyBold.copy(fontSize = 18.sp, lineHeight = 24.sp),
                color = colors.text,
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f)
                    .card()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }

        // Variantlar
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            state.question.options.forEachIndexed { index, option ->
                OptionRow(
                    option = option,
                    selected = state.selected == index,
                    onClick = { onOptionClick(index) },
                )
            }
        }

        val buttonText = if (state.isLastStep) "Rejamni yaratish" else "Davom etish"
        PrimaryButton(text = buttonText, onClick = onNextClick, enabled = state.selected != null)
    }
}

/** Bitta javob varianti. Tanlanganida yashil chegara va belgi. */
@Composable
private fun OptionRow(option: OnboardingOption, selected: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(if (selected) colors.primarySoft else colors.card)
            .border(2.dp, if (selected) colors.primary else colors.border, shape)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.soft),
            contentAlignment = Alignment.Center,
        ) {
            ArabicText(text = option.glyph, size = 20.sp)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
        ) {
            Text(text = option.title, style = TextStyles.body.copy(fontWeight = FontWeight(800)), color = colors.text)
            Text(text = option.subtitle, style = TextStyles.caption, color = colors.textSecondary)
        }
        if (selected) {
            Icon(Icons.Outlined.Check, contentDescription = "Tanlangan", tint = colors.primary)
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun OnboardingPreview() {
    ArabifyTheme {
        OnboardingContent(
            state = OnboardingUiState(answers = listOf(0, null, null)),
            onOptionClick = {},
            onNextClick = {},
            onBackClick = {},
        )
    }
}
