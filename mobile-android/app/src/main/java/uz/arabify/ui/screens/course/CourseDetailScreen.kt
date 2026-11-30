package uz.arabify.ui.screens.course

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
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
import uz.arabify.ui.components.SectionLabel
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/** Bitta kurs haqida to'liq ma'lumot va "Sotib olish" tugmasi. */
@Composable
fun CourseDetailScreen(
    courseId: String,
    onBack: () -> Unit,
    onOpenVideo: () -> Unit,
    onBuy: () -> Unit,
    viewModel: CourseDetailViewModel = viewModel(key = "course-$courseId") { CourseDetailViewModel(courseId) },
) {
    CourseDetailContent(
        state = viewModel.uiState,
        onBack = onBack,
        onModuleClick = { index ->
            if (viewModel.uiState.isModuleOpen(index)) onOpenVideo() else onBuy()
        },
        onContinue = onOpenVideo,
        onBuy = onBuy,
    )
}

@Composable
fun CourseDetailContent(
    state: CourseDetailUiState,
    onBack: () -> Unit,
    onModuleClick: (Int) -> Unit,
    onContinue: () -> Unit,
    onBuy: () -> Unit,
) {
    val colors = AppTheme.colors
    val course = state.course

    Column(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            // Rangli sarlavha: katta arabcha yozuv
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(course.color))
                    .statusBarsPadding()
                    .height(240.dp),
                contentAlignment = Alignment.Center,
            ) {
                ArabicText(text = course.glyph, size = 64.sp, color = Color.White)
                BackButton(
                    onClick = onBack,
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(Color(0x33FFFFFF)),
                )
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionLabel(course.level)
                Text(text = course.title, style = TextStyles.title, color = colors.text)
                Text(text = course.description, style = TextStyles.body, color = colors.textSecondary)

                HorizontalLine()
                Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                    StatCell(value = course.lessonCount.toString(), label = "video dars", modifier = Modifier.weight(1f))
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(colors.border))
                    StatCell(value = course.gameCount.toString(), label = "mashq va o'yin", modifier = Modifier.weight(1f))
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(colors.border))
                    StatCell(value = course.materialCount.toString(), label = "material", modifier = Modifier.weight(1f))
                }
                HorizontalLine()

                SectionLabel("Nimalarni o'rganasiz")
                for (item in course.whatYouLearn) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.Check, contentDescription = null, tint = colors.primaryText, modifier = Modifier.size(20.dp))
                        Text(text = item, style = TextStyles.body, color = colors.text, modifier = Modifier.padding(start = 10.dp))
                    }
                }

                SectionLabel("Dastur")
                state.modules.forEachIndexed { index, module ->
                    ModuleRow(
                        number = "0${index + 1}",
                        title = module.title,
                        meta = "${module.lessonCount} dars",
                        tag = state.moduleTag(index),
                        tagHighlighted = state.isModuleOpen(index),
                        onClick = { onModuleClick(index) },
                    )
                    HorizontalLine()
                }

                // O'qituvchi (hali belgilanmagan)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(colors.muted))
                    Column(modifier = Modifier.padding(start = 12.dp)) {
                        Text(text = "[O'qituvchi ismi]", style = TextStyles.bodyBold, color = colors.text)
                        Text(text = "Arab tili o'qituvchisi", style = TextStyles.caption, color = colors.textSecondary)
                    }
                }
            }
        }

        BottomBuyBar(state = state, onContinue = onContinue, onBuy = onBuy)
    }
}

@Composable
private fun StatCell(value: String, label: String, modifier: Modifier) {
    Column(modifier = modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
        Text(text = value, style = TextStyles.heading.copy(fontSize = 20.sp), color = AppTheme.colors.text)
        Text(text = label, style = TextStyles.caption.copy(fontSize = 12.sp), color = AppTheme.colors.textSecondary)
    }
}

@Composable
private fun ModuleRow(number: String, title: String, meta: String, tag: String, tagHighlighted: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = number, style = TextStyles.mono, color = colors.textSecondary)
        Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Text(text = title, style = TextStyles.bodyBold, color = colors.text)
            Text(text = meta, style = TextStyles.caption, color = colors.textSecondary)
        }
        Text(
            text = tag,
            style = TextStyles.caption.copy(fontWeight = FontWeight(800)),
            color = if (tagHighlighted) colors.primaryText else colors.textTertiary,
        )
    }
}

/** Pastdagi panel: sotib olinmagan bo'lsa narx va "Sotib olish", aks holda "Davom etish". */
@Composable
private fun BottomBuyBar(state: CourseDetailUiState, onContinue: () -> Unit, onBuy: () -> Unit) {
    val colors = AppTheme.colors
    Column(modifier = Modifier.background(colors.background).navigationBarsPadding()) {
        HorizontalLine()
        if (state.owned) {
            PrimaryButton(text = "Davom etish", onClick = onContinue, modifier = Modifier.padding(16.dp))
        } else {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Bir martalik to'lov", style = TextStyles.caption.copy(fontSize = 12.sp), color = colors.textSecondary)
                    Text(
                        text = (state.course.price ?: "0") + " so'm",
                        style = TextStyles.mono.copy(fontSize = 18.sp, fontWeight = FontWeight(700)),
                        color = colors.text,
                    )
                }
                PrimaryButton(text = "Sotib olish", onClick = onBuy, modifier = Modifier.weight(1.2f))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun CourseDetailPreview() {
    val repository = LocalCourseRepository()
    ArabifyTheme {
        CourseDetailContent(
            state = CourseDetailUiState(course = repository.getCourse("talaffuz"), modules = repository.getModules("talaffuz")),
            onBack = {}, onModuleClick = {}, onContinue = {}, onBuy = {},
        )
    }
}
