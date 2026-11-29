package uz.arabify.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import uz.arabify.domain.model.ThemeMode

/** Hozirgi ranglar to'plami. Ekranlarda `AppTheme.colors.primary` kabi ishlatiladi. */
private val LocalAppColors = staticCompositionLocalOf { LightColors }

object AppTheme {
    val colors: AppColors
        @Composable
        get() = LocalAppColors.current
}

/**
 * Butun ilovani o'raydigan mavzu.
 * [themeMode] ga qarab yorug' yoki qorong'i ranglarni tanlaydi.
 */
@Composable
fun ArabifyTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colors = if (dark) DarkColors else LightColors

    // Material komponentlari (Switch, TextField kursori va h.k.) ham shu ranglarni olsin.
    val material = if (dark) {
        darkColorScheme(primary = colors.primary, background = colors.background, surface = colors.card)
    } else {
        lightColorScheme(primary = colors.primary, background = colors.background, surface = colors.card)
    }

    CompositionLocalProvider(LocalAppColors provides colors) {
        MaterialTheme(
            colorScheme = material,
            typography = MaterialTheme.typography.copy(
                bodyLarge = TextStyle(fontFamily = Manrope),
            ),
            content = content,
        )
    }
}
