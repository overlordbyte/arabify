package uz.arabify.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterNone
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.TextStyles

/** Pastki menyudagi 4 ta bo'lim. */
enum class Tab(val title: String) {
    PATH("Yo'l"),
    LETTERS("Harflar"),
    DICTIONARY("Lug'at"),
    COURSES("Kurslar"),
}

/** Ekranning pastidagi 4 ta tugmali menyu. */
@Composable
fun BottomTabBar(
    selected: Tab,
    onSelect: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
            .navigationBarsPadding(),
    ) {
        HorizontalLine()
        Row(modifier = Modifier.fillMaxWidth().height(64.dp)) {
            for (tab in Tab.entries) {
                TabItem(
                    tab = tab,
                    selected = tab == selected,
                    onClick = { onSelect(tab) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TabItem(tab: Tab, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = AppTheme.colors
    val color = if (selected) colors.primaryText else colors.textSecondary

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Tanlangan bo'lim tepasida kichik yashil chiziq.
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(bottomStart = 2.dp, bottomEnd = 2.dp))
                .background(if (selected) colors.primaryText else Color.Transparent),
        )
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TabIcon(tab = tab, color = color)
            Text(
                text = tab.title,
                style = TextStyles.caption.copy(fontSize = 12.sp),
                color = color,
            )
        }
    }
}

@Composable
private fun TabIcon(tab: Tab, color: Color) {
    // "Harflar" bo'limi uchun belgi o'rniga arabcha "ب" harfi.
    if (tab == Tab.LETTERS) {
        Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            ArabicText(text = "ب", size = 18.sp, color = color, bold = true)
        }
        return
    }
    val icon: ImageVector = when (tab) {
        Tab.PATH -> Icons.Outlined.Route
        Tab.DICTIONARY -> Icons.Outlined.FilterNone
        else -> Icons.Outlined.SmartDisplay
    }
    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
}
