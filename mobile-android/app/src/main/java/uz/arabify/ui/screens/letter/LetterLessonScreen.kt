package uz.arabify.ui.screens.letter

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.arabify.data.LocalLetterRepository
import uz.arabify.ui.components.ArabicText
import uz.arabify.ui.components.Fanak
import uz.arabify.ui.components.LessonTopBar
import uz.arabify.ui.components.PrimaryButton
import uz.arabify.ui.components.SecondaryButton
import uz.arabify.ui.components.SectionLabel
import uz.arabify.ui.components.SoundButton
import uz.arabify.ui.components.card
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/** Yangi harf darsi: harf, uning 4 shakli, misol so'z va maslahat. */
@Composable
fun LetterLessonScreen(
    letterIndex: Int,
    onClose: () -> Unit,
    onOpenPronunciation: (letterIndex: Int) -> Unit,
    onContinue: () -> Unit,
    viewModel: LetterLessonViewModel = viewModel(key = "letter-$letterIndex") { LetterLessonViewModel(letterIndex) },
) {
    LetterLessonContent(
        state = viewModel.uiState,
        onClose = onClose,
        onListen = viewModel::onListenClick,
        onFormClick = viewModel::onFormClick,
        onExampleSound = viewModel::onExampleSoundClick,
        onOpenPronunciation = { onOpenPronunciation(letterIndex) },
        onRecord = viewModel::onRecordClick,
        onContinue = onContinue,
    )
}

@Composable
fun LetterLessonContent(
    state: LetterLessonUiState,
    onClose: () -> Unit,
    onListen: () -> Unit,
    onFormClick: (Int) -> Unit,
    onExampleSound: () -> Unit,
    onOpenPronunciation: () -> Unit,
    onRecord: () -> Unit,
    onContinue: () -> Unit,
) {
    val colors = AppTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        LessonTopBar(progress = 0.25f, counter = "1/4", onClose = onClose)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            SectionLabel("Yangi harf")
            LetterHeader(state = state, onListen = onListen)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel("Shaklini tanlang")
                FormPicker(state = state, onFormClick = onFormClick)
                val example = state.currentExample
                if (example != null) {
                    ExampleCard(
                        arabic = example.arabic,
                        transliteration = example.transliteration,
                        meaning = example.meaning,
                        onSound = onExampleSound,
                    )
                }
            }

            FanakTip(tip = state.tip)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryButton(
                    text = "Til va jag'",
                    icon = Icons.Outlined.ViewInAr,
                    onClick = onOpenPronunciation,
                    modifier = Modifier.weight(1f),
                    height = 52.dp,
                )
                SecondaryButton(
                    text = "Aytib ko'ring",
                    icon = Icons.Outlined.Mic,
                    onClick = onRecord,
                    modifier = Modifier.weight(1f),
                    height = 52.dp,
                )
            }

            RecordingResult(recording = state.recording)
        }

        PrimaryButton(
            text = "Davom etish",
            onClick = onContinue,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        )
    }
}

/** Katta harf, nomi, tovushi va "Tinglash" tugmasi. */
@Composable
private fun LetterHeader(state: LetterLessonUiState, onListen: () -> Unit) {
    val colors = AppTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(108.dp)
                .card(),
            contentAlignment = Alignment.Center,
        ) {
            ArabicText(text = state.letter.glyph, size = 56.sp)
        }
        Column(
            modifier = Modifier.padding(start = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(text = state.letter.name, style = TextStyles.title, color = colors.text)
            val soundLine = if (state.ipa.isEmpty()) state.letter.sound else "${state.ipa} · ${state.letter.sound}"
            Text(text = soundLine, style = TextStyles.mono, color = colors.textSecondary)
            // Kichik yashil "Tinglash" tugmasi
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.primary)
                    .clickable { onListen() }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.AutoMirrored.Outlined.VolumeUp, contentDescription = null, tint = colors.white, modifier = Modifier.size(16.dp))
                Text(
                    text = "Tinglash",
                    style = TextStyles.smallBold,
                    color = colors.white,
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
        }
    }
}

/** Harfning 4 shakli. O'ngdan chapga: Alohida, Boshida, O'rtada, Oxirida. */
@Composable
private fun FormPicker(state: LetterLessonUiState, onFormClick: (Int) -> Unit) {
    val colors = AppTheme.colors
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.forms.forEachIndexed { index, form ->
                val selected = index == state.selectedForm
                val shape = RoundedCornerShape(10.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(76.dp)
                        .clip(shape)
                        .background(if (selected) colors.primarySoft else colors.card)
                        .border(2.dp, if (selected) colors.primary else colors.border, shape)
                        .clickable { onFormClick(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    ArabicText(text = form.glyph, size = 24.sp)
                    Text(text = form.label, style = TextStyles.caption.copy(fontSize = 11.sp), color = colors.textSecondary)
                }
            }
        }
    }
}

/** Misol so'z kartochkasi. */
@Composable
private fun ExampleCard(arabic: String, transliteration: String, meaning: String, onSound: () -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .card()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ArabicText(text = arabic, size = 26.sp)
        Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Text(text = transliteration, style = TextStyles.mono, color = colors.textSecondary)
            Text(text = meaning, style = TextStyles.bodyBold, color = colors.text)
        }
        SoundButton(onClick = onSound)
    }
}

/** Fanakning maslahati (yashil pufakcha ichida). */
@Composable
private fun FanakTip(tip: String) {
    val colors = AppTheme.colors
    Row(verticalAlignment = Alignment.Top) {
        Fanak(size = 52.dp)
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight(800))) { append("Fanak maslahati: ") }
                append(tip)
            },
            style = TextStyles.small,
            color = colors.primaryOnSoft,
            modifier = Modifier
                .padding(start = 12.dp)
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.primarySoft)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        )
    }
}

/** "Aytib ko'ring" bosilgandan keyingi holat. */
@Composable
private fun RecordingResult(recording: RecordingState) {
    val colors = AppTheme.colors
    when (recording) {
        RecordingState.IDLE -> {}
        RecordingState.LISTENING -> {
            Row(
                modifier = Modifier.fillMaxWidth().card().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Oddiy "ovoz to'lqini" belgisi: har xil balandlikdagi 5 ta chiziq.
                for (barHeight in listOf(10, 20, 14, 24, 12)) {
                    Box(
                        modifier = Modifier
                            .padding(end = 3.dp)
                            .width(4.dp)
                            .height(barHeight.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(colors.primary),
                    )
                }
                Text(
                    text = "Tinglayapman...",
                    style = TextStyles.smallBold,
                    color = colors.text,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
        }
        RecordingState.HEARD -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.primarySoft)
                    .padding(16.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = colors.primaryText)
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight(800))) { append("Yaxshi chiqdi. ") }
                        append("Til uchi to'g'ri joyda. Havoni biroz uzoqroq chiqaring.")
                    },
                    style = TextStyles.small,
                    color = colors.primaryOnSoft,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun LetterLessonPreview() {
    val repository = LocalLetterRepository()
    ArabifyTheme {
        LetterLessonContent(
            state = LetterLessonUiState(
                letter = repository.getLetter(3),
                ipa = repository.getIpa(3),
                tip = repository.getTip(3),
                forms = repository.getForms(3),
                examples = repository.getExamples(3),
            ),
            onClose = {}, onListen = {}, onFormClick = {}, onExampleSound = {},
            onOpenPronunciation = {}, onRecord = {}, onContinue = {},
        )
    }
}
