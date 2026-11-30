package uz.arabify.ui.screens.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.arabify.data.LocalLetterRepository
import uz.arabify.ui.components.ArabicText
import uz.arabify.ui.components.ErrorButton
import uz.arabify.ui.components.Fanak
import uz.arabify.ui.components.LessonTopBar
import uz.arabify.ui.components.PrimaryButton
import uz.arabify.ui.components.RaisedBox
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/** "Eshiting va harfni tanlang" o'yini. */
@Composable
fun QuizScreen(
    onClose: () -> Unit,
    onFinished: (correctCount: Int) -> Unit,
    viewModel: QuizViewModel = viewModel(),
) {
    QuizContent(
        state = viewModel.uiState,
        onClose = onClose,
        onListen = viewModel::onListenClick,
        onOptionClick = viewModel::onOptionClick,
        onCheck = viewModel::onCheckClick,
        onNext = {
            val finished = viewModel.onNextClick()
            if (finished) onFinished(viewModel.uiState.correctCount)
        },
    )
}

@Composable
fun QuizContent(
    state: QuizUiState,
    onClose: () -> Unit,
    onListen: () -> Unit,
    onOptionClick: (String) -> Unit,
    onCheck: () -> Unit,
    onNext: () -> Unit,
) {
    val colors = AppTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
    ) {
        LessonTopBar(
            progress = state.progress,
            counter = "${state.current + 1}/${state.questions.size}",
            onClose = onClose,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Text(text = "Eshiting va harfni tanlang", style = TextStyles.heading, color = colors.text)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Fanak(size = 72.dp)
                PrimaryButton(
                    text = "Tovushni eshitish",
                    icon = Icons.AutoMirrored.Outlined.VolumeUp,
                    onClick = onListen,
                    modifier = Modifier.padding(start = 16.dp),
                    height = 60.dp,
                )
            }

            // 2 x 2 javob variantlari
            val options = state.question.options
            for (row in 0 until 2) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (column in 0 until 2) {
                        val option = options[row * 2 + column]
                        OptionCard(
                            glyph = option,
                            state = state,
                            onClick = { onOptionClick(option) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Text(
                text = "Nuqtalarga e'tibor bering: ular harflarni farqlaydi.",
                style = TextStyles.caption,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (state.checked) {
            FeedbackPanel(state = state, onNext = onNext)
        } else {
            PrimaryButton(
                text = "Tekshirish",
                onClick = onCheck,
                enabled = state.picked != null,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(20.dp),
            )
        }
    }
}

/** Bitta javob kartochkasi. Rangi holatga qarab o'zgaradi. */
@Composable
private fun OptionCard(glyph: String, state: QuizUiState, onClick: () -> Unit, modifier: Modifier) {
    val colors = AppTheme.colors
    val isPicked = state.picked == glyph
    val isAnswer = glyph == state.question.answer

    // Kartochka ranglari: oddiy, tanlangan, to'g'ri yoki noto'g'ri.
    var background = colors.card
    var border = colors.border
    if (!state.checked && isPicked) {
        background = colors.primarySoft
        border = colors.primary
    }
    if (state.checked && isAnswer) {
        background = colors.primarySoft
        border = colors.primary
    }
    if (state.checked && isPicked && !isAnswer) {
        background = colors.errorSoft
        border = colors.error
    }

    RaisedBox(
        color = background,
        bottomColor = border,
        borderColor = border,
        borderWidth = 2.dp,
        bottomDepth = 5.dp,
        modifier = modifier.height(110.dp),
        onClick = onClick,
    ) {
        ArabicText(text = glyph, size = 44.sp)
    }
}

/** Tekshirilgandan keyin pastdagi yashil yoki qizil panel. */
@Composable
private fun FeedbackPanel(state: QuizUiState, onNext: () -> Unit) {
    val colors = AppTheme.colors
    val correct = state.isCorrect
    val textColor = if (correct) colors.primaryOnSoft else colors.errorText
    val title = if (correct) "Barakalla!" else "Deyarli topdingiz"
    val text = if (correct) state.question.explanation else "To'g'ri javob: ${state.question.answer}. ${state.question.explanation}"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (correct) colors.primarySoft else colors.errorSoft)
            .navigationBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (correct) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
                contentDescription = null,
                tint = textColor,
            )
            Text(
                text = title,
                style = TextStyles.heading.copy(fontSize = 20.sp),
                color = textColor,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        Text(text = text, style = TextStyles.small, color = textColor)
        if (correct) {
            PrimaryButton(text = "Davom etish", onClick = onNext)
        } else {
            ErrorButton(text = "Davom etish", onClick = onNext)
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun QuizPreview() {
    ArabifyTheme {
        QuizContent(
            state = QuizUiState(questions = LocalLetterRepository().getQuizQuestions(), picked = "ث", checked = true),
            onClose = {}, onListen = {}, onOptionClick = {}, onCheck = {}, onNext = {},
        )
    }
}
