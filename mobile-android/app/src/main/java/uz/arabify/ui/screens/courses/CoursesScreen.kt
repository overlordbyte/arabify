package uz.arabify.ui.screens.courses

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.arabify.data.LocalCourseRepository
import uz.arabify.domain.model.Course
import uz.arabify.domain.model.Material
import uz.arabify.ui.components.AppTextField
import uz.arabify.ui.components.ArabicText
import uz.arabify.ui.components.HorizontalLine
import uz.arabify.ui.components.PageHeader
import uz.arabify.ui.components.Pill
import uz.arabify.ui.components.ProgressLine
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/** "Kurslar": katalog, mening kurslarim va materiallar. */
@Composable
fun CoursesScreen(
    startTab: CoursesTab,
    onOpenCourse: (courseId: String) -> Unit,
    viewModel: CoursesViewModel = viewModel(key = "courses-$startTab") { CoursesViewModel(startTab) },
) {
    CoursesContent(
        state = viewModel.uiState,
        onTabClick = viewModel::onTabClick,
        onQueryChange = viewModel::onQueryChange,
        onCategoryClick = viewModel::onCategoryClick,
        onOpenCourse = { course -> onOpenCourse(course.id) },
        onMaterialClick = viewModel::onMaterialClick,
    )
}

@Composable
fun CoursesContent(
    state: CoursesUiState,
    onTabClick: (CoursesTab) -> Unit,
    onQueryChange: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    onOpenCourse: (Course) -> Unit,
    onMaterialClick: (Int) -> Unit,
) {
    val colors = AppTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
    ) {
        PageHeader(title = "Kurslar")
        TabSwitcher(selected = state.tab, onTabClick = onTabClick)
        HorizontalLine(modifier = Modifier.padding(top = 12.dp))

        when (state.tab) {
            CoursesTab.CATALOG -> CatalogTab(state, onQueryChange, onCategoryClick, onOpenCourse)
            CoursesTab.MINE -> MyCoursesTab(state, onOpenCourse, onGoToCatalog = { onTabClick(CoursesTab.CATALOG) })
            CoursesTab.MATERIALS -> MaterialsTab(state, onMaterialClick)
        }
    }
}

/** Uchta tabni almashtiruvchi kulrang panel. */
@Composable
private fun TabSwitcher(selected: CoursesTab, onTabClick: (CoursesTab) -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(colors.muted)
            .padding(4.dp),
    ) {
        for (tab in CoursesTab.entries) {
            val isSelected = tab == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) colors.card else colors.muted)
                    .clickable { onTabClick(tab) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tab.title,
                    style = TextStyles.caption.copy(fontWeight = FontWeight(800), lineHeight = 15.sp),
                    color = if (isSelected) colors.text else colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Katalog: qidiruv, filtrlar va kurslar ro'yxati. */
@Composable
private fun CatalogTab(
    state: CoursesUiState,
    onQueryChange: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    onOpenCourse: (Course) -> Unit,
) {
    val colors = AppTheme.colors
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            AppTextField(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = "Kurs qidirish",
                leadingSearchIcon = true,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
            )
        }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(courseCategories) { (key, name) ->
                    Pill(text = name, selected = state.category == key, onClick = { onCategoryClick(key) })
                }
            }
        }
        val courses = state.visibleCourses
        if (courses.isEmpty()) {
            item {
                Text(
                    text = "Hech narsa topilmadi. Boshqa so'z bilan qidirib ko'ring.",
                    style = TextStyles.small,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
        items(courses) { course ->
            CourseRow(course = course, priceText = state.priceText(course), highlightPrice = state.isOwned(course) || course.price == null, onClick = { onOpenCourse(course) })
            HorizontalLine()
        }
    }
}

/** Katalogdagi bitta kurs. */
@Composable
private fun CourseRow(course: Course, priceText: String, highlightPrice: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CourseTile(course = course, size = 56)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
        ) {
            Text(text = course.title, style = TextStyles.bodyBold, color = colors.text)
            Text(text = course.subtitle, style = TextStyles.caption, color = colors.textSecondary)
            Text(text = "${course.lessonCount} dars · ${course.level}", style = TextStyles.mono.copy(fontSize = 11.sp), color = colors.textSecondary)
        }
        Text(
            text = priceText,
            style = TextStyles.caption.copy(fontWeight = FontWeight(800)),
            color = if (highlightPrice) colors.primaryText else colors.text,
        )
    }
}

/** Kursning rangli kvadrat rasmi (ichida arabcha yozuv). */
@Composable
fun CourseTile(course: Course, size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(course.color)),
        contentAlignment = Alignment.Center,
    ) {
        ArabicText(text = course.glyph, size = (size / 3.5).sp, color = Color.White)
    }
}

/** Mening kurslarim: sotib olingan kurslar va progress. */
@Composable
private fun MyCoursesTab(state: CoursesUiState, onOpenCourse: (Course) -> Unit, onGoToCatalog: () -> Unit) {
    val colors = AppTheme.colors
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(state.ownedCourses) { course ->
            val progress = state.progressOf(course)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenCourse(course) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CourseTile(course = course, size = 52)
                Column(modifier = Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = course.title, style = TextStyles.bodyBold, color = colors.text)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressLine(progress = progress, height = 6.dp, modifier = Modifier.weight(1f))
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = TextStyles.mono.copy(fontSize = 12.sp),
                            color = colors.textSecondary,
                            modifier = Modifier.padding(start = 10.dp),
                        )
                    }
                }
            }
            HorizontalLine()
        }
        item {
            Text(
                text = buildAnnotatedString {
                    append("Yangi kurslarni ")
                    withStyle(SpanStyle(color = colors.primaryText, fontWeight = FontWeight(800), textDecoration = TextDecoration.Underline)) {
                        append("katalogdan")
                    }
                    append(" tanlang.")
                },
                style = TextStyles.small,
                color = colors.textSecondary,
                modifier = Modifier
                    .clickable { onGoToCatalog() }
                    .padding(16.dp),
            )
        }
    }
}

/** Materiallar: PDF va MP3 fayllar. */
@Composable
private fun MaterialsTab(state: CoursesUiState, onMaterialClick: (Int) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        itemsIndexed(state.materials) { index, material ->
            MaterialRow(
                material = material,
                downloaded = index in state.downloaded,
                onClick = { onMaterialClick(index) },
            )
            HorizontalLine()
        }
    }
}

@Composable
private fun MaterialRow(material: Material, downloaded: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.card)
                .border(1.dp, colors.border, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = material.type, style = TextStyles.mono.copy(fontSize = 11.sp, fontWeight = FontWeight(700)), color = colors.textSecondary)
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(text = material.title, style = TextStyles.bodyBold, color = colors.text)
            Text(text = material.info, style = TextStyles.mono.copy(fontSize = 12.sp), color = colors.textSecondary)
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (downloaded) colors.primary else colors.card)
                .border(1.dp, if (downloaded) colors.primary else colors.border, CircleShape)
                .clickable { onClick() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (downloaded) Icons.Outlined.Check else Icons.Outlined.Download,
                contentDescription = if (downloaded) "${material.title}: yuklab olingan" else "${material.title}: yuklab olish",
                tint = if (downloaded) colors.white else colors.text,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun CoursesPreview() {
    val repository = LocalCourseRepository()
    ArabifyTheme {
        CoursesContent(
            state = CoursesUiState(allCourses = repository.getAllCourses(), ownedIds = setOf("alif"), materials = repository.getMaterials()),
            onTabClick = {}, onQueryChange = {}, onCategoryClick = {}, onOpenCourse = {}, onMaterialClick = {},
        )
    }
}
