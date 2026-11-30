package uz.arabify.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.TextStyles

/** 44x44 o'lchamli belgi-tugma (orqaga, yopish). */
@Composable
fun IconTapTarget(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = AppTheme.colors.textSecondary,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = description, tint = tint, modifier = Modifier.size(22.dp))
    }
}

/** "Orqaga" tugmasi. */
@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = AppTheme.colors.textSecondary) {
    IconTapTarget(
        icon = Icons.AutoMirrored.Outlined.ArrowBackIos,
        description = "Orqaga",
        onClick = onClick,
        modifier = modifier,
        tint = tint,
    )
}

/** Orqaga tugmasi va sarlavhali tepa panel: "Profil", "To'lov". */
@Composable
fun BackTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        BackButton(onClick = onBack)
        Text(
            text = title,
            style = TextStyles.topBar,
            color = AppTheme.colors.text,
            modifier = Modifier.weight(1f),
        )
        action()
    }
}

/**
 * Dars va o'yinlar tepasidagi panel: yopish (X), progress chizig'i va "1/3" kabi hisob.
 * @param progress 0 dan 1 gacha.
 */
@Composable
fun LessonTopBar(
    progress: Float,
    counter: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IconTapTarget(icon = Icons.Outlined.Close, description = "Yopish", onClick = onClose)
        ProgressLine(progress = progress, modifier = Modifier.weight(1f))
        Text(text = counter, style = TextStyles.mono, color = AppTheme.colors.textSecondary)
    }
}

/** Ekranning tepasidagi "Alifbo", "Kurslar" kabi katta sarlavha va izoh. */
@Composable
fun PageHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = TextStyles.pageTitle, color = AppTheme.colors.text)
            if (subtitle != null) {
                Text(text = subtitle, style = TextStyles.caption, color = AppTheme.colors.textSecondary)
            }
        }
        trailing()
    }
}
