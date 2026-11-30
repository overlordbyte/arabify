package uz.arabify.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.TextStyles

/**
 * "Bo'rtib turgan" quti: pastki qismi to'qroq rangda, xuddi tugma qalin bo'lgandek.
 * Prototipdagi barcha katta tugmalar va variant kartochkalari shunday ko'rinadi.
 *
 * @param color       Asosiy rang.
 * @param bottomColor Pastki "soya" rangi.
 * @param borderColor Atrofdagi ingichka chegara (kerak bo'lmasa null).
 * @param bottomDepth Pastki qalinlik.
 */
@Composable
fun RaisedBox(
    color: Color,
    bottomColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    bottomDepth: Dp = 4.dp,
    cornerRadius: Dp = 10.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    var outer = modifier
        .clip(shape)
        .background(bottomColor)
    if (onClick != null) {
        outer = outer.clickable { onClick() }
    }

    // Ichki quti pastdan [bottomDepth] qadar qisqaroq, shuning uchun pastda to'q chiziq ko'rinadi.
    var inner = Modifier
        .fillMaxSize()
        .padding(bottom = bottomDepth)
        .clip(shape)
        .background(color)
    if (borderColor != null) {
        inner = inner.border(borderWidth, borderColor, shape)
    }

    Box(modifier = outer) {
        Box(modifier = inner, contentAlignment = Alignment.Center, content = content)
    }
}

/** Asosiy yashil tugma: "Davom etish", "Darsni boshlash". */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    height: Dp = 56.dp,
) {
    val colors = AppTheme.colors
    if (enabled) {
        RaisedBox(
            color = colors.primary,
            bottomColor = colors.primaryDark,
            modifier = modifier.fillMaxWidth().height(height),
            onClick = onClick,
        ) {
            ButtonContent(text = text, icon = icon, color = colors.white)
        }
    } else {
        // O'chiq tugma: tekis kulrang, bosib bo'lmaydi.
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.muted),
            contentAlignment = Alignment.Center,
        ) {
            ButtonContent(text = text, icon = icon, color = colors.textTertiary)
        }
    }
}

/** Qizil tugma: noto'g'ri javobdan keyin "Davom etish". */
@Composable
fun ErrorButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    RaisedBox(
        color = colors.error,
        bottomColor = colors.errorDark,
        modifier = modifier.fillMaxWidth().height(56.dp),
        onClick = onClick,
    ) {
        ButtonContent(text = text, icon = null, color = colors.white)
    }
}

/** Oq tugma: "Menda akkaunt bor", "Mening kurslarim". */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    height: Dp = 56.dp,
    textColor: Color = AppTheme.colors.text,
) {
    val colors = AppTheme.colors
    RaisedBox(
        color = colors.card,
        bottomColor = colors.border,
        borderColor = colors.border,
        modifier = modifier.fillMaxWidth().height(height),
        onClick = onClick,
    ) {
        ButtonContent(text = text, icon = icon, color = textColor)
    }
}

/** Tugma ichidagi belgi va matn. */
@Composable
private fun ButtonContent(text: String, icon: ImageVector?, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.padding(horizontal = 12.dp),
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = text, style = TextStyles.button, color = color, maxLines = 1)
    }
}
