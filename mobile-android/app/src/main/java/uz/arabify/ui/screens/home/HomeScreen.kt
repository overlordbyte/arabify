package uz.arabify.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lock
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
import uz.arabify.data.LocalLessonRepository
import uz.arabify.domain.model.LessonState
import uz.arabify.domain.model.PathLesson
import uz.arabify.ui.components.ArabicText
import uz.arabify.ui.components.HorizontalLine
import uz.arabify.ui.components.Logo
import uz.arabify.ui.components.PrimaryButton
import uz.arabify.ui.components.ProgressLine
import uz.arabify.ui.components.card
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/**
 * Bosh sahifa ("Yo'l"): joriy bo'lim kartochkasi va darslar yo'li.
 * Bu funksiya ViewModel'ni oladi va oddiy [HomeContent]ga ma'lumot uzatadi.
 */
@Composable
fun HomeScreen(
    onOpenLesson: (PathLesson) -> Unit,
    onOpenCourses: () -> Unit,
    onOpenAlphabet: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: HomeViewModel = viewModel(),
) {
    HomeContent(
        state = viewModel.uiState,
        onLessonClick = viewModel::onLessonClick,
        onOpenLesson = onOpenLesson,
        onOpenCourses = onOpenCourses,
        onOpenAlphabet = onOpenAlphabet,
        onOpenProfile = onOpenProfile,
    )
}

/** Bosh sahifaning ko'rinishi. Faqat ma'lumot oladi, o'zi hech narsa saqlamaydi. */
@Composable
fun HomeContent(
    state: HomeUiState,
    onLessonClick: (Int) -> Unit,
    onOpenLesson: (PathLesson) -> Unit,
    onOpenCourses: () -> Unit,
    onOpenAlphabet: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val colors = AppTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
    ) {
        HomeHeader(
            initial = state.userInitial,
            onCourseClick = onOpenCourses,
            onProfileClick = onOpenProfile,
        )
        HorizontalLine()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
        ) {
            SectionCard(
                doneCount = state.doneCount,
                totalCount = state.totalCount,
                onAlphabetClick = onOpenAlphabet,
            )

            // Darslar yo'li
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                state.lessons.forEachIndexed { index, lesson ->
                    PathNode(
                        lesson = lesson,
                        isOpen = state.selectedIndex == index,
                        onClick = { onLessonClick(index) },
                        onStart = { onOpenLesson(lesson) },
                    )
                }
            }

            NextSectionDivider()
        }
    }
}

/** Tepadagi panel: joriy kurs nomi va profil doirachasi. */
@Composable
private fun HomeHeader(initial: String, onCourseClick: () -> Unit, onProfileClick: () -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clickable { onCourseClick() },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Logo(size = 34.dp)
            Column(modifier = Modifier.padding(start = 10.dp)) {
                Text(text = "Joriy kurs", style = TextStyles.caption.copy(fontSize = 12.sp, fontWeight = FontWeight(700)), color = colors.textSecondary)
                Text(text = "Alifbo asoslari", style = TextStyles.bodyBold, color = colors.text)
            }
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.avatar)
                .clickable { onProfileClick() },
            contentAlignment = Alignment.Center,
        ) {
            Text(text = initial, style = TextStyles.bodyBold, color = uz.arabify.ui.theme.LightColors.text)
        }
    }
}

/** Qora kartochka: "1-BO'LIM · NUQTALI OILA" va progress. */
@Composable
private fun SectionCard(doneCount: Int, totalCount: Int, onAlphabetClick: () -> Unit) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.inkCard)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "1-BO'LIM · NUQTALI OILA", style = TextStyles.label.copy(fontSize = 11.sp), color = colors.onInkCardMuted)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Harflar: ", style = TextStyles.bodyBold.copy(fontSize = 18.sp), color = colors.onInkCard)
                    ArabicText(text = "ا ب ت ث", size = 22.sp, color = colors.onInkCard)
                }
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, colors.inkCardBorder, RoundedCornerShape(8.dp))
                    .clickable { onAlphabetClick() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = Icons.Outlined.GridView, contentDescription = "Alifbo jadvali", tint = colors.onInkCard)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressLine(
                progress = doneCount.toFloat() / totalCount,
                height = 6.dp,
                color = colors.primaryBright,
                trackColor = colors.inkCardTrack,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "$doneCount/$totalCount",
                style = TextStyles.mono.copy(fontSize = 12.sp),
                color = colors.onInkCardMuted,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

/** Yo'ldagi bitta dumaloq tugun, uning nomi va (ochiq bo'lsa) kartochkasi. */
@Composable
private fun PathNode(
    lesson: PathLesson,
    isOpen: Boolean,
    onClick: () -> Unit,
    onStart: () -> Unit,
) {
    val colors = AppTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Tugun va nomi zig-zag bo'lib chapga/o'ngga suriladi.
        Column(
            modifier = Modifier.offset(x = lesson.offsetX.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NodeCircle(lesson = lesson, onClick = onClick)
            Text(
                text = lesson.title,
                style = TextStyles.caption.copy(fontWeight = FontWeight(800)),
                color = if (lesson.state == LessonState.LOCKED) colors.textTertiary else colors.text,
            )
        }
        // Kartochka esa doim o'rtada turadi, ekrandan chiqib ketmaydi.
        if (isOpen) {
            LessonPopup(lesson = lesson, onStart = onStart)
        }
    }
}

/** Tugunning o'zi: tugatilgan (yashil, belgi), joriy (qora, harf) yoki yopiq (kulrang, qulf). */
@Composable
private fun NodeCircle(lesson: PathLesson, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val ringModifier = if (lesson.state == LessonState.CURRENT) {
        // Joriy dars atrofida och yashil halqa.
        Modifier
            .border(6.dp, colors.primaryRing, CircleShape)
            .padding(9.dp)
    } else {
        Modifier.padding(9.dp)
    }

    Box(modifier = ringModifier) {
        // Pastki "soya" (6dp) uchun ikki qavatli doira.
        val bottomColor = when (lesson.state) {
            LessonState.DONE -> colors.primaryDark
            LessonState.CURRENT -> colors.nodeCurrentShadow
            LessonState.LOCKED -> colors.nodeLockedShadow
        }
        val topColor = when (lesson.state) {
            LessonState.DONE -> colors.primary
            LessonState.CURRENT -> colors.nodeCurrent
            LessonState.LOCKED -> colors.muted
        }
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(bottomColor)
                .clickable { onClick() },
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .padding(bottom = 6.dp)
                    .clip(CircleShape)
                    .background(topColor),
                contentAlignment = Alignment.Center,
            ) {
                when (lesson.state) {
                    LessonState.DONE -> Icon(Icons.Outlined.Check, contentDescription = "Tugatilgan", tint = colors.white, modifier = Modifier.size(34.dp))
                    LessonState.CURRENT -> ArabicText(text = lesson.glyph, size = 26.sp, color = colors.nodeCurrentText)
                    LessonState.LOCKED -> Icon(Icons.Outlined.Lock, contentDescription = "Yopiq", tint = colors.textTertiary, modifier = Modifier.size(26.dp))
                }
            }
        }
    }
}

/** Tugun ostidagi kartochka: dars nomi, izoh va "Darsni boshlash" tugmasi. */
@Composable
private fun LessonPopup(lesson: PathLesson, onStart: () -> Unit) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .width(280.dp)
            .card()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = lesson.title, style = TextStyles.bodyBold, color = colors.text)
        Text(text = lesson.description, style = TextStyles.caption, color = colors.textSecondary)
        if (lesson.state != LessonState.LOCKED) {
            val buttonText = if (lesson.state == LessonState.DONE) "Qayta ko'rish" else "Darsni boshlash"
            PrimaryButton(text = buttonText, onClick = onStart, height = 48.dp)
        }
    }
}

/** Yo'l oxiridagi "2-BO'LIM: HARAKATLAR" ajratgichi. */
@Composable
private fun NextSectionDivider() {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f).height(1.dp).background(colors.border))
        Text(
            text = "2-BO'LIM: HARAKATLAR",
            style = TextStyles.label.copy(fontSize = 11.sp),
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        Box(modifier = Modifier.weight(1f).height(1.dp).background(colors.border))
    }
    Spacer(modifier = Modifier.height(8.dp))
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun HomePreview() {
    ArabifyTheme {
        HomeContent(
            state = HomeUiState(lessons = LocalLessonRepository().getPath(lessonDone = false)),
            onLessonClick = {},
            onOpenLesson = {},
            onOpenCourses = {},
            onOpenAlphabet = {},
            onOpenProfile = {},
        )
    }
}
