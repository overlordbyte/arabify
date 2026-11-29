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

    LoginContent(
        state = viewModel.uiState,
        onBack = goBack,
        onUsePhone = viewModel::onUsePhone,
        onUseEmail = viewModel::onUseEmail,
        onNameChange = viewModel::onNameChange,
        onPhoneChange = viewModel::onPhoneChange,
        onEmailChange = viewModel::onEmailChange,
        onCodeChange = viewModel::onCodeChange,
        onGetCode = viewModel::onGetCodeClick,
        onSocialLogin = {
            viewModel.onSocialLogin()
            onLoggedIn()
        },
        onConfirm = onLoggedIn,
    )
}

@Composable
fun LoginContent(
    state: LoginUiState,
    onBack: () -> Unit,
    onUsePhone: () -> Unit,
    onUseEmail: () -> Unit,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onGetCode: () -> Unit,
    onSocialLogin: () -> Unit,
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
            CodeStep(state = state, onCodeChange = onCodeChange, onConfirm = onConfirm)
        } else {
            FormStep(
                state = state,
                onUsePhone = onUsePhone,
                onUseEmail = onUseEmail,
                onNameChange = onNameChange,
                onPhoneChange = onPhoneChange,
                onEmailChange = onEmailChange,
                onGetCode = onGetCode,
                onSocialLogin = onSocialLogin,
            )
        }
    }
}

/** 1-bosqich: ism va telefon (yoki email). */
@Composable
private fun ColumnScope.FormStep(
    state: LoginUiState,
    onUsePhone: () -> Unit,
    onUseEmail: () -> Unit,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onGetCode: () -> Unit,
    onSocialLogin: () -> Unit,
) {
    val colors = AppTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel("Rejangiz tayyor")
        Text(text = "Natijalarni saqlash uchun akkaunt yarating", style = TextStyles.title, color = colors.text)
    }

    // Telefon / Email almashtirgich
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(colors.muted)
            .padding(4.dp),
    ) {
        SegmentButton(text = "Telefon", selected = state.usePhone, onClick = onUsePhone, modifier = Modifier.weight(1f))
        SegmentButton(text = "Email", selected = !state.usePhone, onClick = onUseEmail, modifier = Modifier.weight(1f))
    }

    FieldLabel("Ismingiz") {
        AppTextField(value = state.name, onValueChange = onNameChange, placeholder = "Masalan, Aziza")
    }

    if (state.usePhone) {
        FieldLabel("Telefon raqam") {
            AppTextField(
                value = state.phone,
                onValueChange = onPhoneChange,
                placeholder = "90 123 45 67",
                prefix = "+998",
                keyboardType = KeyboardType.Phone,
                textStyle = TextStyle(fontFamily = JetBrainsMono, fontSize = 16.sp),
            )
        }
    } else {
        FieldLabel("Email") {
            AppTextField(
                value = state.email,
                onValueChange = onEmailChange,
                placeholder = "siz@pochta.uz",
                keyboardType = KeyboardType.Email,
            )
        }
    }

    Spacer(modifier = Modifier.weight(1f))

    // "yoki" ajratgichi
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.weight(1f).height(1.dp).background(colors.border))
        Text(text = "yoki", style = TextStyles.caption, color = colors.textTertiary, modifier = Modifier.padding(horizontal = 12.dp))
        Box(modifier = Modifier.weight(1f).height(1.dp).background(colors.border))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SecondaryButton(text = "Google bilan", onClick = onSocialLogin, modifier = Modifier.weight(1f), height = 52.dp)
        SecondaryButton(text = "Telegram bilan", onClick = onSocialLogin, modifier = Modifier.weight(1f), height = 52.dp)
    }

    PrimaryButton(text = "Kod olish", onClick = onGetCode)
}

/** 2-bosqich: SMS'dagi 4 xonali kod. */
@Composable
private fun ColumnScope.CodeStep(
    state: LoginUiState,
    onCodeChange: (String) -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = AppTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel("Tasdiqlash")
        Text(text = "SMS'dagi 4 xonali kodni kiriting", style = TextStyles.title, color = colors.text)
        Text(
            text = "Kod +998 90 *** ** 67 raqamiga yuborildi",
            style = TextStyles.small,
            color = colors.textSecondary,
        )
    }

    FieldLabel("Kod") {
        AppTextField(
            value = state.code,
            onValueChange = onCodeChange,
            placeholder = "0 0 0 0",
            keyboardType = KeyboardType.NumberPassword,
            height = 64.dp,
            textStyle = TextStyle(fontFamily = JetBrainsMono, fontSize = 28.sp, letterSpacing = 12.sp, textAlign = TextAlign.Center),
        )
    }

    Text(text = "Kodni qayta yuborish: 0:42", style = TextStyles.caption, color = colors.textSecondary)

    Spacer(modifier = Modifier.weight(1f))
    PrimaryButton(text = "Tasdiqlash va boshlash", onClick = onConfirm)
}

/** Maydon ustidagi qalin yozuv. */
@Composable
private fun FieldLabel(label: String, field: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = label, style = TextStyles.smallBold, color = AppTheme.colors.text)
        field()
    }
}

/** Ikki variantli almashtirgichning bitta tugmasi. */
@Composable
private fun SegmentButton(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = AppTheme.colors
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) colors.card else colors.muted)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = TextStyles.smallBold.copy(fontWeight = FontWeight(800)),
            color = if (selected) colors.text else colors.textSecondary,
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun LoginPreview() {
    ArabifyTheme {
        LoginContent(
            state = LoginUiState(),
            onBack = {}, onUsePhone = {}, onUseEmail = {}, onNameChange = {}, onPhoneChange = {},
            onEmailChange = {}, onCodeChange = {}, onGetCode = {}, onSocialLogin = {}, onConfirm = {},
        )
    }
}
