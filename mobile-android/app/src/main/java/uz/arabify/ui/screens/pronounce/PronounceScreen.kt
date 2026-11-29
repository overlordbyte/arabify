package uz.arabify.ui.screens.pronounce

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.arabify.data.LocalLetterRepository
import uz.arabify.ui.components.ArabicText
import uz.arabify.ui.components.BackTopBar
import uz.arabify.ui.components.Pill
import uz.arabify.ui.components.SectionLabel
import uz.arabify.ui.components.SoundButton
import uz.arabify.ui.components.card
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/** "Til va jag' modeli": 3D boshda har bir harf qanday aytilishini ko'rsatadi. */
@Composable
fun PronounceScreen(
    letterIndex: Int,
    onBack: () -> Unit,
    viewModel: PronounceViewModel = viewModel(key = "pronounce-$letterIndex") { PronounceViewModel(letterIndex) },
) {
    PronounceContent(
        state = viewModel.uiState,
        onBack = onBack,
        onSound = viewModel::onSoundClick,
        onLetterClick = viewModel::onLetterClick,
        onPlay = viewModel::onPlayClick,
        onPhaseClick = viewModel::onPhaseClick,
        onViewClick = viewModel::onViewClick,
        onSkinClick = viewModel::onSkinClick,
        onBoneClick = viewModel::onBoneClick,
        onTeethClick = viewModel::onTeethClick,
        onCutClick = viewModel::onCutClick,
        onSlowClick = viewModel::onSlowClick,
    )
}

@Composable
fun PronounceContent(
    state: PronounceUiState,
    onBack: () -> Unit,
    onSound: () -> Unit,
    onLetterClick: (Int) -> Unit,
    onPlay: () -> Unit,
    onPhaseClick: (Int) -> Unit,
    onViewClick: (String) -> Unit,
    onSkinClick: () -> Unit,
    onBoneClick: () -> Unit,
    onTeethClick: () -> Unit,
    onCutClick: () -> Unit,
    onSlowClick: () -> Unit,
) {
    val colors = AppTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        BackTopBar(title = "Til va jag' modeli", onBack = onBack) {
            SoundButton(onClick = onSound, size = 44.dp, modifier = Modifier.padding(end = 8.dp))
        }
        LetterChips(state = state, onLetterClick = onLetterClick)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ModelCard(state = state, onViewClick = onViewClick)
            PhaseRow(state = state, onPlay = onPlay, onPhaseClick = onPhaseClick)

            // Joriy qadam izohi
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .card()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val title = "${state.phase + 1}-QADAM · ${phaseNames[state.phase].uppercase()}"
                Text(text = title, style = TextStyles.label.copy(fontSize = 11.sp), color = colors.textSecondary)
                Text(
                    text = state.pronunciation.steps[state.phase],
                    style = TextStyles.body.copy(fontWeight = androidx.compose.ui.text.font.FontWeight(700)),
                    color = colors.text,
                )
            }

            // Qatlamlar
            SectionLabel("Qatlamlar")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToggleButton("Teri", state.showSkin, onSkinClick, Modifier.weight(1f), onColor = colors.primary)
                ToggleButton("Suyak", state.showBone, onBoneClick, Modifier.weight(1f), onColor = colors.primary)
                ToggleButton("Tishlar", state.showTeeth, onTeethClick, Modifier.weight(1f), onColor = colors.primary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToggleButton("Yon kesim", state.cut, onCutClick, Modifier.weight(1f), onColor = colors.text)
                ToggleButton("Sekin rejim", state.slow, onSlowClick, Modifier.weight(1f), onColor = colors.text)
            }

            Text(
                text = state.letter.name + ". " + state.pronunciation.hint,
                style = TextStyles.small,
                color = colors.textSecondary,
            )
        }
    }
}

/** 28 ta harf - gorizontal aylantiriladigan qator (o'ngdan chapga). */
@Composable
private fun LetterChips(state: PronounceUiState, onLetterClick: (Int) -> Unit) {
    val colors = AppTheme.colors
    val listState = rememberLazyListState()
    // Tanlangan harf ko'rinib tursin.
    LaunchedEffect(state.selected) {
        listState.animateScrollToItem(maxOf(0, state.selected - 3))
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(state.letters) { index, letter ->
                val selected = index == state.selected
                val shape = RoundedCornerShape(10.dp)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(shape)
                        .background(if (selected) colors.text else colors.card)
                        .border(1.dp, if (selected) colors.text else colors.border, shape)
                        .clickable { onLetterClick(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    ArabicText(text = letter.glyph, size = 22.sp, color = if (selected) colors.background else colors.text)
                }
            }
        }
    }
}

/** 3D model kartochkasi: model, harf, ko'rinish tugmalari va bosqich raqami. */
@Composable
private fun ModelCard(state: PronounceUiState, onViewClick: (String) -> Unit) {
    val colors = AppTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .card(cornerRadius = 14.dp)
            .background(Brush.verticalGradient(listOf(colors.soft, colors.card))),
    ) {
        HeadModelView(
            pose = state.pose,
            slow = state.slow,
            view = state.view,
            cut = state.cut,
            skin = state.showSkin,
            bone = state.showBone,
            teeth = state.showTeeth,
            modifier = Modifier.fillMaxSize(),
        )

        Text(
            text = "3D · AYLANTIRING",
            style = TextStyles.label.copy(fontSize = 10.sp),
            color = colors.textSecondary,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(colors.card)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        )
        ArabicText(
            text = state.letter.glyph,
            size = 24.sp,
            color = colors.primaryText,
            modifier = Modifier.align(Alignment.TopEnd).padding(horizontal = 14.dp, vertical = 6.dp),
        )
        Row(
            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for ((key, name) in cameraViews) {
                Pill(text = name, selected = state.view == key, onClick = { onViewClick(key) }, height = 32.dp, fontSize = 13.sp)
            }
        }
        Text(
            text = "${state.phase + 1}/3",
            style = TextStyles.mono.copy(fontSize = 12.sp),
            color = colors.textSecondary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        )
    }
}

/** Katta "ijro" tugmasi va uchta bosqich tugmasi. */
@Composable
private fun PhaseRow(state: PronounceUiState, onPlay: () -> Unit, onPhaseClick: (Int) -> Unit) {
    val colors = AppTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(colors.text)
                .clickable { onPlay() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (state.playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                contentDescription = if (state.playing) "To'xtatish" else "Harakatni ko'rsatish",
                tint = colors.background,
                modifier = Modifier.size(30.dp),
            )
        }
        phaseNames.forEachIndexed { index, name ->
            ToggleButton(
                text = name,
                on = state.phase == index,
                onClick = { onPhaseClick(index) },
                modifier = Modifier.weight(1f),
                onColor = colors.primary,
                height = 56.dp,
            )
        }
    }
}

/** Yoqib-o'chiriladigan to'rtburchak tugma. Yoqilganda [onColor] fonda. */
@Composable
private fun ToggleButton(
    text: String,
    on: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onColor: androidx.compose.ui.graphics.Color,
    height: androidx.compose.ui.unit.Dp = 44.dp,
) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(10.dp)
    var box = modifier
        .height(height)
        .clip(shape)
    box = if (on) box.background(onColor) else box.background(colors.card).border(1.dp, colors.border, shape)

    Box(
        modifier = box
            .clickable { onClick() }
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        val textColor = if (!on) colors.text else if (onColor == colors.text) colors.background else colors.white
        Text(
            text = text,
            style = TextStyles.smallBold.copy(fontSize = 13.sp, lineHeight = 16.sp),
            color = textColor,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun PronouncePreview() {
    val repository = LocalLetterRepository()
    ArabifyTheme {
        PronounceContent(
            state = PronounceUiState(
                letters = repository.getAllLetters(),
                pronunciations = repository.getAllPronunciations(),
                selected = 3,
                phase = 1,
            ),
            onBack = {}, onSound = {}, onLetterClick = {}, onPlay = {}, onPhaseClick = {}, onViewClick = {},
            onSkinClick = {}, onBoneClick = {}, onTeethClick = {}, onCutClick = {}, onSlowClick = {},
        )
    }
}
