package uz.arabify.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.TextStyles

/**
 * Oddiy matn kiritish maydoni: oq fon, chegara va bo'sh paytdagi yozuv (placeholder).
 *
 * @param prefix Chap tomondagi qo'shimcha matn, masalan "+998".
 * @param leadingSearchIcon Chap tomonda qidiruv belgisi bo'lsinmi.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    prefix: String? = null,
    leadingSearchIcon: Boolean = false,
    height: Dp = 52.dp,
    textStyle: TextStyle = TextStyles.body,
) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(10.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(colors.card)
            .border(1.dp, colors.borderStrong, shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (prefix != null) {
            Text(
                text = prefix,
                style = TextStyles.body.copy(fontWeight = androidx.compose.ui.text.font.FontWeight(700)),
                color = colors.text,
                modifier = Modifier.padding(start = 16.dp, end = 12.dp),
            )
            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(colors.borderStrong))
        }
        if (leadingSearchIcon) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.padding(start = 14.dp).size(20.dp),
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text(text = placeholder, style = textStyle, color = colors.textTertiary)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = textStyle.copy(color = colors.text),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
