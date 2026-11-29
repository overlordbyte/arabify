package uz.arabify.ui.screens.video

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.arabify.data.LocalCourseRepository
import uz.arabify.ui.components.ArabicText
import uz.arabify.ui.components.BackButton
import uz.arabify.ui.components.HorizontalLine
import uz.arabify.ui.components.PrimaryButton
import uz.arabify.ui.components.ProgressLine
import uz.arabify.ui.components.SectionLabel
import uz.arabify.ui.components.card
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/** Kursdagi video dars: video, bo'limlar va materiallar. */
@Composable
fun VideoLessonScreen(
    onBack: () -> Unit,
    onPractice: () -> Unit,
    viewModel: VideoLessonViewModel = viewModel(),
) {
    VideoLessonContent(
        state = viewModel.uiState,
        onBack = onBack,
        onPlayPause = viewModel::onPlayPauseClick,
        onChapterClick = { index -> viewModel.onChapterClick(viewModel.uiState.chapters[index]) },
        onPractice = onPractice,
    )
}

@Composable
fun VideoLessonContent(
    state: VideoLessonUiState,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onChapterClick: (Int) -> Unit,
    onPractice: () -> Unit,
) {
    val colors = AppTheme.colors

    Column(modifier = Modifier.fillMaxSize().background(colors.background)) {
        VideoPlayer(state = state, onBack = onBack, onPlayPause = onPlayPause)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionLabel("Talaffuz ustaxonasi · 3-dars")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Bo'g'iz tovushlari: ", style = TextStyles.heading, color = colors.text)
                ArabicText(text = "ح", size = 22.sp, bold = true)
                Text(text = " va ", style = TextStyles.heading, color = colors.text)
                ArabicText(text = "ع", size = 22.sp, bold = true)
            }
            Text(text = "[O'qituvchi ismi]", style = TextStyles.small, color = colors.textSecondary)

            SectionLabel("Bo'limlar")
            state.chapters.forEachIndexed { index, chapter ->
                val current = index == state.currentChapter
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onChapterClick(index) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = chapter.time,
                        style = TextStyles.mono,
                        color = if (current) colors.primaryText else colors.textSecondary,
                        modifier = Modifier.width(64.dp),
                    )
                    Text(
                        text = chapter.title,
                        style = TextStyles.body.copy(fontWeight = FontWeight(if (current) 800 else 700)),
                        color = if (current) colors.primaryText else colors.text,
                    )
                }
                HorizontalLine()
            }

            SectionLabel("Dars materiallari")
            MaterialLine(type = "PDF", title = "Bo'g'iz tovushlari: mashq varag'i", info = "1.2 MB")
            MaterialLine(type = "MP3", title = "ح va ه farqi: 20 ta juftlik", info = "3:40")
        }

        PrimaryButton(
            text = "Modelda mashq qilish",
            icon = Icons.Outlined.ViewInAr,
            onClick = onPractice,
            modifier = Modifier
                .navigationBarsPadding()
                .padding(16.dp),
        )
    }
}

/** Video maydoni (hozircha videoning o'rnida bezak va vaqt chizig'i). */
@Composable
private fun VideoPlayer(state: VideoLessonUiState, onBack: () -> Unit, onPlayPause: () -> Unit) {
    val dark = Color(0xFF1C1B19)
    Column(modifier = Modifier.background(dark).statusBarsPadding()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 8f),
            contentAlignment = Alignment.Center,
        ) {
            ArabicText(text = "ح ع", size = 90.sp, color = Color(0x33FFFFFF))
            BackButton(onClick = onBack, tint = Color.White, modifier = Modifier.align(Alignment.TopStart).padding(8.dp))
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF3EEE6).copy(alpha = if (state.playing) 0.35f else 1f))
                    .clickable { onPlayPause() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (state.playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                    contentDescription = if (state.playing) "Pauza" else "Ijro etish",
                    tint = dark,
                    modifier = Modifier.size(34.dp),
                )
            }
        }
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = formatTime(state.seconds), style = TextStyles.mono.copy(fontSize = 12.sp), color = Color(0xFFCFC7B8))
            ProgressLine(
                progress = state.seconds.toFloat() / VIDEO_LENGTH_SECONDS,
                height = 4.dp,
                color = Color(0xFF5FC4B2),
                trackColor = Color(0xFF3A3833),
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            )
            Text(text = formatTime(VIDEO_LENGTH_SECONDS), style = TextStyles.mono.copy(fontSize = 12.sp), color = Color(0xFFCFC7B8))
        }
    }
}

@Composable
private fun MaterialLine(type: String, title: String, info: String) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .card()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = type, style = TextStyles.mono.copy(fontSize = 11.sp), color = colors.textSecondary)
        Text(
            text = title,
            style = TextStyles.smallBold,
            color = colors.text,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
        )
        Text(text = info, style = TextStyles.mono.copy(fontSize = 12.sp), color = colors.textSecondary)
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun VideoPreview() {
    ArabifyTheme {
        VideoLessonContent(
            state = VideoLessonUiState(chapters = LocalCourseRepository().getVideoChapters()),
            onBack = {}, onPlayPause = {}, onChapterClick = {}, onPractice = {},
        )
    }
}
