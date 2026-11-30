package uz.arabify.ui.screens.match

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.arabify.data.LocalLetterRepository
import uz.arabify.ui.components.ArabicText
import uz.arabify.ui.components.LessonTopBar
import uz.arabify.ui.components.PrimaryButton
import uz.arabify.ui.components.RaisedBox
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/** "Juftini toping": har bir harfni uning tovushi bilan juftlash. */
@Composable
fun MatchScreen(
    onClose: () -> Unit,
    onFinished: () -> Unit,
    viewModel: MatchViewModel = viewModel(),
) {
    MatchContent(
        state = viewModel.uiState,
        onClose = onClose,
        onLetterClick = viewModel::onLetterClick,
        onSoundClick = viewModel::onSoundClick,
        onFinished = onFinished,
    )
}

@Composable
fun MatchContent(
    state: MatchUiState,
    onClose: () -> Unit,
    onLetterClick: (Int) -> Unit,
    onSoundClick: (Int) -> Unit,
    onFinished: () -> Unit,
) {
    val colors = AppTheme.colors
    val total = state.pairs.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
    ) {
        LessonTopBar(
            progress = state.matched.size.toFloat() / total,
            counter = "${state.matched.size}/$total",
            onClose = onClose,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column {
                Text(text = "Juftini toping", style = TextStyles.heading, color = colors.text)
                Text(text = "Harfni bosing, keyin uning tovushini tanlang.", style = TextStyles.small, color = colors.textSecondary)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Chap ustun: tovushlar (aralash tartibda)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (index in state.soundColumn) {
                        MatchCard(
                            done = index in state.matched,
                            selected = state.selectedSound == index,
                            wrong = state.wrongSound == index,
                            onClick = { onSoundClick(index) },
                        ) { textColor ->
                            Text(
                                text = state.pairs[index].sound,
                                style = TextStyles.mono.copy(fontSize = 17.sp, fontWeight = FontWeight(700)),
                                color = textColor,
                            )
                        }
                    }
                }
                // O'ng ustun: harflar
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    state.pairs.forEachIndexed { index, pair ->
                        MatchCard(
                            done = index in state.matched,
                            selected = state.selectedLetter == index,
                            wrong = state.wrongLetter == index,
                            onClick = { onLetterClick(index) },
                        ) { textColor ->
                            ArabicText(text = pair.glyph, size = 28.sp, color = textColor)
                        }
                    }
                }
            }
        }

        if (state.isFinished) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.primarySoft)
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(text = "Hammasi juftlandi!", style = TextStyles.heading.copy(fontSize = 20.sp), color = colors.primaryOnSoft)
                PrimaryButton(text = "Darsni yakunlash", onClick = onFinished)
            }
        }
    }
}

/** Bitta kartochka: oddiy, tanlangan, xato yoki topilgan (xira). */
@Composable
private fun MatchCard(
    done: Boolean,
    selected: Boolean,
    wrong: Boolean,
    onClick: () -> Unit,
    content: @Composable (textColor: Color) -> Unit,
) {
    val colors = AppTheme.colors
    var background = colors.card
    var border = colors.border
    var textColor = colors.text
    when {
        done -> {
            background = colors.doneSoft
            border = colors.doneBorder
            textColor = colors.doneText
        }
        wrong -> {
            background = colors.errorSoft
            border = colors.error
        }
        selected -> {
            background = colors.primarySoft
            border = colors.primary
        }
    }

    RaisedBox(
        color = background,
        bottomColor = border,
        borderColor = border,
        borderWidth = 2.dp,
        bottomDepth = if (done) 2.dp else 4.dp,
        modifier = Modifier.fillMaxWidth().height(60.dp),
        onClick = if (done) null else onClick,
    ) {
        content(textColor)
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun MatchPreview() {
    ArabifyTheme {
        MatchContent(
            state = MatchUiState(pairs = LocalLetterRepository().getMatchPairs(), matched = setOf(1), selectedLetter = 0),
            onClose = {}, onLetterClick = {}, onSoundClick = {}, onFinished = {},
        )
    }
}
