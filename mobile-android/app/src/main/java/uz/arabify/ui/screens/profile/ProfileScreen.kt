package uz.arabify.ui.screens.profile

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.arabify.domain.model.ThemeMode
import uz.arabify.domain.model.UserProfile
import uz.arabify.ui.components.BackTopBar
import uz.arabify.ui.components.HorizontalLine
import uz.arabify.ui.components.SecondaryButton
import uz.arabify.ui.components.SectionLabel
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.LightColors
import uz.arabify.ui.theme.TextStyles

/** Profil: statistika va sozlamalar. */
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onOpenMyCourses: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = viewModel(),
) {
    val user by viewModel.user.collectAsState()
    ProfileContent(
        user = user,
        onBack = onBack,
        onOpenMyCourses = onOpenMyCourses,
        onSoundToggle = viewModel::onSoundToggle,
        onRemindersToggle = viewModel::onRemindersToggle,
        onThemeClick = viewModel::onThemeClick,
        onLogOut = {
            viewModel.onLogOut()
            onLoggedOut()
        },
    )
}

@Composable
fun ProfileContent(
    user: UserProfile,
    onBack: () -> Unit,
    onOpenMyCourses: () -> Unit,
    onSoundToggle: (Boolean) -> Unit,
    onRemindersToggle: (Boolean) -> Unit,
    onThemeClick: (ThemeMode) -> Unit,
    onLogOut: () -> Unit,
) {
    val colors = AppTheme.colors
    val learnedLetters = if (user.lessonDone) 4 else 2
    val finishedLessons = if (user.lessonDone) 10 else 9

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        BackTopBar(title = "Profil", onBack = onBack)

        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            // Ism va kunlik maqsad
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(72.dp).clip(CircleShape).background(colors.avatar),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = user.displayName.take(1).uppercase(), style = TextStyles.title, color = LightColors.text)
                }
                Column(modifier = Modifier.padding(start = 16.dp)) {
                    Text(text = user.displayName, style = TextStyles.heading, color = colors.text)
                    Text(text = "Kunlik maqsad: ${user.dailyMinutes} daqiqa", style = TextStyles.small, color = colors.textSecondary)
                }
            }
            HorizontalLine()

            // 2 x 2 statistika
            Row {
                StatCell("$learnedLetters/28", "Harflar o'rganildi", Modifier.weight(1f))
                Box(modifier = Modifier.width(1.dp).height(84.dp).background(colors.border))
                StatCell("24", "So'z yodlandi", Modifier.weight(1f))
            }
            HorizontalLine()
            Row {
                StatCell("$finishedLessons", "Dars tugatildi", Modifier.weight(1f))
                Box(modifier = Modifier.width(1.dp).height(84.dp).background(colors.border))
                StatCell("${user.ownedCourseIds.size}", "Kurslar", Modifier.weight(1f))
            }
            HorizontalLine()

            SectionLabel("Sozlamalar", modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 8.dp))

            SettingRow(title = "Mening kurslarim", onClick = onOpenMyCourses) {
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = colors.textSecondary)
            }
            SettingRow(title = "Dars eslatmasi") {
                Text(text = "20:00", style = TextStyles.mono.copy(fontSize = 15.sp), color = colors.text)
            }
            SettingRow(title = "Ovozli talaffuz") {
                AppSwitch(checked = user.soundOn, onCheckedChange = onSoundToggle)
            }
            SettingRow(title = "Kunlik eslatma") {
                AppSwitch(checked = user.remindersOn, onCheckedChange = onRemindersToggle)
            }
            SettingRow(title = "Mavzu") {
                ThemePicker(selected = user.themeMode, onThemeClick = onThemeClick)
            }
            SettingRow(title = "Interfeys tili") {
                Text(text = "O'zbekcha", style = TextStyles.small, color = colors.textSecondary)
            }

            SecondaryButton(
                text = "Chiqish",
                onClick = onLogOut,
                textColor = colors.error,
                modifier = Modifier.padding(20.dp),
            )
        }
    }
}

@Composable
private fun StatCell(value: String, label: String, modifier: Modifier) {
    Column(modifier = modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
        Text(text = value, style = TextStyles.heading, color = AppTheme.colors.text)
        Text(text = label, style = TextStyles.caption, color = AppTheme.colors.textSecondary)
    }
}

/** Sozlamalar qatori: chapda nom, o'ngda [trailing]. */
@Composable
private fun SettingRow(
    title: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit,
) {
    var modifier = Modifier.fillMaxWidth()
    if (onClick != null) modifier = modifier.clickable { onClick() }
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .height(56.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = TextStyles.body.copy(fontWeight = FontWeight(700)),
                color = AppTheme.colors.text,
                modifier = Modifier.weight(1f),
            )
            trailing()
        }
        HorizontalLine()
    }
}

/** Yashil almashtirgich (switch). */
@Composable
private fun AppSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val colors = AppTheme.colors
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedTrackColor = colors.primary,
            checkedThumbColor = colors.white,
            uncheckedTrackColor = colors.borderStrong,
            uncheckedThumbColor = colors.white,
            uncheckedBorderColor = colors.borderStrong,
        ),
    )
}

/** Uch variantli mavzu tanlagich: Tizim, Yorug', Qorong'i. */
@Composable
private fun ThemePicker(selected: ThemeMode, onThemeClick: (ThemeMode) -> Unit) {
    val colors = AppTheme.colors
    val options = listOf(
        ThemeMode.SYSTEM to "Tizim",
        ThemeMode.LIGHT to "Yorug'",
        ThemeMode.DARK to "Qorong'i",
    )
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(colors.muted)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        for ((mode, name) in options) {
            val isSelected = mode == selected
            Text(
                text = name,
                style = TextStyles.caption.copy(fontWeight = FontWeight(700)),
                color = if (isSelected) colors.text else colors.textSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) colors.card else colors.muted)
                    .clickable { onThemeClick(mode) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun ProfilePreview() {
    ArabifyTheme {
        ProfileContent(
            user = UserProfile(),
            onBack = {}, onOpenMyCourses = {}, onSoundToggle = {}, onRemindersToggle = {}, onThemeClick = {}, onLogOut = {},
        )
    }
}
