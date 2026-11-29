package uz.arabify.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import uz.arabify.R
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.TextStyles

/** Arabcha matn: maxsus shrift va o'ngdan chapga yo'nalish bilan. */
@Composable
fun ArabicText(
    text: String,
    size: TextUnit,
    modifier: Modifier = Modifier,
    color: Color = AppTheme.colors.text,
    bold: Boolean = false,
    textAlign: TextAlign? = null,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            style = TextStyles.arabic(size, bold),
            color = color,
            modifier = modifier,
            textAlign = textAlign,
        )
    }
}

/** Kichik bosh harfli sarlavha: "YANGI HARF", "QATLAMLAR". */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = TextStyles.label,
        color = AppTheme.colors.textSecondary,
        modifier = modifier,
    )
}

/** Ilova maskoti - tulki Fanak. [happy] bo'lsa, ko'zlari kulib turadi. */
@Composable
fun Fanak(size: Dp, modifier: Modifier = Modifier, happy: Boolean = false) {
    val image = if (happy) R.drawable.fanak_happy else R.drawable.fanak
    Image(
        painter = painterResource(image),
        contentDescription = null,
        modifier = modifier.size(size),
    )
}

/** Arabify logotipi. */
@Composable
fun Logo(size: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.logo),
        contentDescription = "Arabify logotipi",
        modifier = modifier.size(size),
    )
}

/** Dumaloq "ovozni eshitish" tugmasi. [filled] bo'lsa yashil fonda. */
@Composable
fun SoundButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    filled: Boolean = false,
) {
    val colors = AppTheme.colors
    val background = if (filled) colors.primary else colors.primarySoft
    val tint = if (filled) colors.white else colors.primaryText
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
            contentDescription = "Eshitish",
            tint = tint,
            modifier = Modifier.size(size * 0.5f),
        )
    }
}

/** Oq kartochka foni va chegarasi uchun qisqa yo'l. */
@Composable
fun Modifier.card(cornerRadius: Dp = 10.dp): Modifier {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(colors.card)
        .border(1.dp, colors.border, shape)
}

/** Yupqa progress chizig'i. [progress] 0 dan 1 gacha. */
@Composable
fun ProgressLine(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    color: Color = AppTheme.colors.primary,
    trackColor: Color = AppTheme.colors.muted,
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(trackColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(height)
                .clip(RoundedCornerShape(height / 2))
                .background(color),
        )
    }
}

/**
 * Kichik "pill" tugma: filtrlar ("Hammasi", "Uy") va ko'rinishlar ("Old", "Yon").
 * Tanlanganida qora fonda bo'ladi.
 */
@Composable
fun Pill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 36.dp,
    fontSize: TextUnit = 14.sp,
) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(50)
    var box = modifier
        .height(height)
        .clip(shape)
    box = if (selected) {
        box.background(colors.text)
    } else {
        box.background(colors.card).border(1.dp, colors.border, shape)
    }
    Box(
        modifier = box
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = TextStyles.smallBold.copy(fontSize = fontSize),
            color = if (selected) colors.background else colors.text,
        )
    }
}

/** Gorizontal ingichka chiziq. */
@Composable
fun HorizontalLine(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(AppTheme.colors.border),
    )
}
