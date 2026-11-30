package uz.arabify.ui.screens.login

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.arabify.ui.components.AppTextField
import uz.arabify.ui.components.BackButton
import uz.arabify.ui.components.PrimaryButton
import uz.arabify.ui.components.SecondaryButton
import uz.arabify.ui.components.SectionLabel
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.JetBrainsMono
import uz.arabify.ui.theme.TextStyles

/** Akkaunt yaratish: forma, keyin SMS kodi. */
@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onExit: () -> Unit,
    viewModel: LoginViewModel = viewModel(),
) {
    val goBack = {
        val shouldExit = viewModel.onBackClick()
        if (shouldExit) onExit()
    }
    BackHandler { goBack() }

    val uriHandler = LocalUriHandler.current
    LoginContent(
        state = viewModel.uiState,
        onBack = goBack,
        onNameChange = viewModel::onNameChange,
        onPhoneChange = viewModel::onPhoneChange,
        onCodeChange = viewModel::onCodeChange,
        onGetCode = viewModel::onGetCodeClick,
        onOpenBot = { viewModel.uiState.botUrl?.let { runCatching { uriHandler.openUri(it) } } },
        onConfirm = { viewModel.onConfirmClick(onLoggedIn) },
    )
}

@Composable
fun LoginContent(
    state: LoginUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onGetCode: () -> Unit,
    onOpenBot: () -> Unit,
    onConfirm: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .systemBarsPadding()
            .imePadding()
            .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        BackButton(onClick = onBack)

        if (state.showCodeStep) {
            CodeStep(state = state, onCodeChange = onCodeChange, onOpenBot = onOpenBot, onConfirm = onConfirm)
        } else {
            FormStep(
                state = state,
                onNameChange = onNameChange,
                onPhoneChange = onPhoneChange,
                onGetCode = onGetCode,
            )
        }
    }
}

/** 1-bosqich: ism va telefon. Kodni Telegram bot yuboradi. */
@Composable
private fun ColumnScope.FormStep(
    state: LoginUiState,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onGetCode: () -> Unit,
) {
    val colors = AppTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel("Rejangiz tayyor")
        Text(text = "Natijalarni saqlash uchun akkaunt yarating", style = TextStyles.title, color = colors.text)
        Text(
            text = "Tasdiqlash kodi Telegram bot orqali keladi",
            style = TextStyles.small,
            color = colors.textSecondary,
        )
    }

    FieldLabel("Ismingiz") {
        AppTextField(value = state.name, onValueChange = onNameChange, placeholder = "Masalan, Aziza")
    }

    FieldLabel("Telefon raqam (Telegram'dagi raqamingiz)") {
        AppTextField(
            value = state.phone,
            onValueChange = onPhoneChange,
            placeholder = "90 123 45 67",
            prefix = "+998",
            keyboardType = KeyboardType.Phone,
            textStyle = TextStyle(fontFamily = JetBrainsMono, fontSize = 16.sp),
        )
    }

    ErrorText(state.error)
    Spacer(modifier = Modifier.weight(1f))

    PrimaryButton(text = if (state.loading) "Yuborilmoqda..." else "Telegram orqali kod olish", onClick = onGetCode)
}

/** 2-bosqich: botni ochish va 6 xonali kodni kiritish. */
@Composable
private fun ColumnScope.CodeStep(
    state: LoginUiState,
    onCodeChange: (String) -> Unit,
    onOpenBot: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = AppTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel("Tasdiqlash")
        Text(text = "Botdan kelgan 6 xonali kodni kiriting", style = TextStyles.title, color = colors.text)
        Text(
            text = "1. Botni oching va \"Raqamni ulashish\" tugmasini bosing.\n2. Bot yuborgan kodni shu yerga yozing.",
            style = TextStyles.small,
            color = colors.textSecondary,
        )
    }

    SecondaryButton(text = "Telegram botni ochish", onClick = onOpenBot, height = 52.dp)

    FieldLabel("Kod") {
        AppTextField(
            value = state.code,
            onValueChange = onCodeChange,
            placeholder = "000000",
            keyboardType = KeyboardType.NumberPassword,
            height = 64.dp,
            textStyle = TextStyle(fontFamily = JetBrainsMono, fontSize = 28.sp, letterSpacing = 8.sp, textAlign = TextAlign.Center),
        )
    }

    ErrorText(state.error)
    Spacer(modifier = Modifier.weight(1f))
    PrimaryButton(text = if (state.loading) "Tekshirilmoqda..." else "Tasdiqlash va boshlash", onClick = onConfirm)
}

@Composable
private fun ErrorText(error: String?) {
    if (error != null) {
        Text(text = error, style = TextStyles.small, color = AppTheme.colors.text)
    }
}

/** Maydon ustidagi qalin yozuv. */
@Composable
private fun FieldLabel(label: String, field: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = label, style = TextStyles.smallBold, color = AppTheme.colors.text)
        field()
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun LoginPreview() {
    ArabifyTheme {
        LoginContent(
            state = LoginUiState(),
            onBack = {}, onNameChange = {}, onPhoneChange = {}, onCodeChange = {},
            onGetCode = {}, onOpenBot = {}, onConfirm = {},
        )
    }
}
