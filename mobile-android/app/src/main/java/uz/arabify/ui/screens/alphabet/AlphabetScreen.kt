package uz.arabify.ui.screens.alphabet

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.arabify.data.LocalLetterRepository
import uz.arabify.domain.model.Letter
import uz.arabify.ui.components.ArabicText
import uz.arabify.ui.components.HorizontalLine
import uz.arabify.ui.components.PageHeader
import uz.arabify.ui.components.PrimaryButton
import uz.arabify.ui.components.ProgressLine
import uz.arabify.ui.components.SecondaryButton
import uz.arabify.ui.components.SectionLabel
import uz.arabify.ui.components.SoundButton
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/** "Harflar" bo'limi: 28 harf jadvali. Harf bosilsa, pastdan oyna chiqadi. */
@Composable
fun AlphabetScreen(
    onOpenLesson: (letterIndex: Int) -> Unit,
    onOpenPronunciation: (letterIndex: Int) -> Unit,
    viewModel: AlphabetViewModel = viewModel(),
) {
    val state = viewModel.uiState
    // Oyna ochiq bo'lsa, "orqaga" tugmasi uni yopadi.
    BackHandler(enabled = state.selected != null) { viewModel.onCloseSheet() }

    AlphabetContent(
        state = state,
        onLetterClick = viewModel::onLetterClick,
        onCloseSheet = viewModel::onCloseSheet,
        onSoundClick = viewModel::onSoundClick,
        onOpenLesson = { letter ->
            viewModel.onCloseSheet()
            onOpenLesson(letter.index)
        },
        onOpenPronunciation = { letter ->
            viewModel.onCloseSheet()
            onOpenPronunciation(letter.index)
        },
    )
}

@Composable
fun AlphabetContent(
    state: AlphabetUiState,
    onLetterClick: (Letter) -> Unit,
    onCloseSheet: () -> Unit,
    onSoundClick: () -> Unit,
    onOpenLesson: (Letter) -> Unit,
    onOpenPronunciation: (Letter) -> Unit,
) {
    val colors = AppTheme.colors

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            PageHeader(
                title = "Alifbo",
                subtitle = "28 harf · ${state.learnedCount} tasi o'rganildi · o'ngdan chapga o'qiladi",
            )
            HorizontalLine()

            // Arab yozuvi o'ngdan chapga: shuning uchun jadval ham o'ngdan boshlanadi.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.letters) { letter ->
                        val progress = state.progress.getOrElse(letter.index) { 0f }
                        LetterCell(
                            letter = letter,
                            progress = progress,
                            selected = state.selected?.index == letter.index,
                            onClick = { onLetterClick(letter) },
                        )
                    }
                }
            }
        }

        val selected = state.selected
        if (selected != null) {
            LetterSheet(
                state = state,
                letter = selected,
                onClose = onCloseSheet,
                onSoundClick = onSoundClick,
                onOpenLesson = { onOpenLesson(selected) },
                onOpenPronunciation = { onOpenPronunciation(selected) },
            )
        }
    }
}

/** Jadvaldagi bitta harf: harf, nomi va pastida progress chizig'i. */
@Composable
private fun LetterCell(letter: Letter, progress: Float, selected: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = Modifier
            .aspectRatio(0.88f)
            .clip(shape)
            .background(if (selected) colors.primarySoft else colors.card)
            .border(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.border, shape)
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        ArabicText(text = letter.glyph, size = 28.sp)
        Text(text = letter.name, style = TextStyles.caption.copy(fontSize = 11.sp), color = colors.textSecondary)
        ProgressLine(
            progress = progress,
            height = 3.dp,
            modifier = Modifier
                .padding(top = 4.dp)
                .width(32.dp),
        )
    }
}

/** Pastdan chiqadigan oyna: harf, uning 4 shakli va ikki tugma. */
@Composable
private fun LetterSheet(
    state: AlphabetUiState,
    letter: Letter,
    onClose: () -> Unit,
    onSoundClick: () -> Unit,
    onOpenLesson: () -> Unit,
    onOpenPronunciation: () -> Unit,
) {
    val colors = AppTheme.colors

    Box(modifier = Modifier.fillMaxSize()) {
        // Orqa fonni qoraytirish. Bosilsa oyna yopiladi.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.scrim)
                .clickable { onClose() },
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(colors.background)
                .clickable(enabled = false) {} // oyna ichini bosganda yopilmasin
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Tepadagi kichik tutqich
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.borderStrong),
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.card)
                        .border(1.dp, colors.border, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    ArabicText(text = letter.glyph, size = 44.sp)
                }
                Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                    Text(text = letter.name, style = TextStyles.heading, color = colors.text)
                    Text(text = "tovush: ${letter.sound}", style = TextStyles.mono, color = colors.textSecondary)
                }
                SoundButton(onClick = onSoundClick, size = 52.dp, filled = true)
            }

            SectionLabel("So'zdagi shakllari")
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                        .background(colors.card),
                ) {
                    state.selectedForms.forEach { form ->
                        Column(
                            modifier = Modifier.weight(1f).padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            ArabicText(text = form.glyph, size = 24.sp)
                            Text(text = form.label, style = TextStyles.caption.copy(fontSize = 11.sp), color = colors.textSecondary)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryButton(
                    text = "Talaffuz",
                    icon = Icons.Outlined.ViewInAr,
                    onClick = onOpenPronunciation,
                    modifier = Modifier.weight(1f),
                    height = 52.dp,
                )
                PrimaryButton(
                    text = "Darsni ochish",
                    onClick = onOpenLesson,
                    modifier = Modifier.weight(1f),
                    height = 52.dp,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun AlphabetPreview() {
    val repository = LocalLetterRepository()
    ArabifyTheme {
        AlphabetContent(
            state = AlphabetUiState(
                letters = repository.getAllLetters(),
                progress = List(28) { if (it < 2) 1f else if (it < 4) 0.4f else 0f },
                selected = repository.getLetter(3),
                selectedForms = repository.getForms(3),
            ),
            onLetterClick = {}, onCloseSheet = {}, onSoundClick = {}, onOpenLesson = {}, onOpenPronunciation = {},
        )
    }
}
