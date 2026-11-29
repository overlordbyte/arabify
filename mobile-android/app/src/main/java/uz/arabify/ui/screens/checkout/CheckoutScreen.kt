package uz.arabify.ui.screens.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.arabify.data.LocalCourseRepository
import uz.arabify.ui.components.AppTextField
import uz.arabify.ui.components.ArabicText
import uz.arabify.ui.components.BackTopBar
import uz.arabify.ui.components.Fanak
import uz.arabify.ui.components.HorizontalLine
import uz.arabify.ui.components.PrimaryButton
import uz.arabify.ui.components.SecondaryButton
import uz.arabify.ui.components.SectionLabel
import uz.arabify.ui.components.card
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/** Kursni sotib olish: usul tanlash, kutish va "Kurs ochildi!". */
@Composable
fun CheckoutScreen(
    courseId: String,
    onBack: () -> Unit,
    onStartFirstLesson: () -> Unit,
    onOpenMyCourses: () -> Unit,
    viewModel: CheckoutViewModel = viewModel(key = "checkout-$courseId") { CheckoutViewModel(courseId) },
) {
    CheckoutContent(
        state = viewModel.uiState,
        onBack = onBack,
        onMethodClick = viewModel::onMethodClick,
        onCardNumberChange = viewModel::onCardNumberChange,
        onCardExpiryChange = viewModel::onCardExpiryChange,
        onPromoChange = viewModel::onPromoChange,
        onPay = viewModel::onPayClick,
        onStartFirstLesson = onStartFirstLesson,
        onOpenMyCourses = onOpenMyCourses,
    )
}

@Composable
fun CheckoutContent(
    state: CheckoutUiState,
    onBack: () -> Unit,
    onMethodClick: (String) -> Unit,
    onCardNumberChange: (String) -> Unit,
    onCardExpiryChange: (String) -> Unit,
    onPromoChange: (String) -> Unit,
    onPay: () -> Unit,
    onStartFirstLesson: () -> Unit,
    onOpenMyCourses: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .systemBarsPadding(),
    ) {
        when (state.stage) {
            CheckoutStage.PAY -> PayStage(state, onBack, onMethodClick, onCardNumberChange, onCardExpiryChange, onPromoChange, onPay)
            CheckoutStage.WAITING -> WaitingStage()
            CheckoutStage.DONE -> DoneStage(state, onStartFirstLesson, onOpenMyCourses)
        }
    }
}

@Composable
private fun PayStage(
    state: CheckoutUiState,
    onBack: () -> Unit,
    onMethodClick: (String) -> Unit,
    onCardNumberChange: (String) -> Unit,
    onCardExpiryChange: (String) -> Unit,
    onPromoChange: (String) -> Unit,
    onPay: () -> Unit,
) {
    val colors = AppTheme.colors
    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        BackTopBar(title = "To'lov", onBack = onBack)
        HorizontalLine()

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Qaysi kurs sotib olinmoqda
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(state.course.color)),
                    contentAlignment = Alignment.Center,
                ) {
                    ArabicText(text = state.course.glyph, size = 18.sp, color = Color.White)
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(text = state.course.title, style = TextStyles.bodyBold, color = colors.text)
                    Text(text = "Umrbod kirish · ${state.course.lessonCount} video dars", style = TextStyles.caption, color = colors.textSecondary)
                }
            }

            SectionLabel("To'lov usuli")
            for (method in paymentMethods) {
                MethodRow(method = method, selected = state.method == method.key, onClick = { onMethodClick(method.key) })
            }

            if (state.method == "card") {
                FieldWithLabel("Karta raqami") {
                    AppTextField(value = state.cardNumber, onValueChange = onCardNumberChange, placeholder = "8600 0000 0000 0000", keyboardType = KeyboardType.Number)
                }
                FieldWithLabel("Amal qilish muddati") {
                    AppTextField(value = state.cardExpiry, onValueChange = onCardExpiryChange, placeholder = "OO/YY", keyboardType = KeyboardType.Number)
                }
            }

            FieldWithLabel("Promokod") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTextField(value = state.promoCode, onValueChange = onPromoChange, placeholder = "MASALAN, BAHOR", modifier = Modifier.weight(1f))
                    SecondaryButton(text = "Qo'llash", onClick = {}, modifier = Modifier.size(width = 100.dp, height = 52.dp))
                }
            }

            HorizontalLine()
            PriceLine(label = "Kurs narxi", value = state.price + " so'm", bold = false)
            PriceLine(label = "Jami", value = state.price + " so'm", bold = true)
            Text(
                text = "To'lov tugmasini bosish bilan foydalanish shartlariga rozilik bildirasiz. To'lov provayder ilovasida tasdiqlanadi.",
                style = TextStyles.caption.copy(fontSize = 12.sp),
                color = colors.textSecondary,
            )
        }

        HorizontalLine()
        PrimaryButton(text = "To'lash: ${state.price} so'm", onClick = onPay, modifier = Modifier.padding(16.dp))
    }
}

/** To'lov usuli qatori: chapda dumaloq belgi. */
@Composable
private fun MethodRow(method: PaymentMethod, selected: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) colors.primarySoft else colors.card)
            .border(2.dp, if (selected) colors.primary else colors.border, shape)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Radio tugma
        val dotModifier = if (selected) {
            Modifier.border(6.dp, colors.primary, CircleShape).background(colors.card, CircleShape)
        } else {
            Modifier.border(2.dp, colors.borderStrong, CircleShape)
        }
        Box(modifier = Modifier.size(22.dp).clip(CircleShape).then(dotModifier))
        Column(modifier = Modifier.padding(start = 14.dp)) {
            Text(text = method.name, style = TextStyles.bodyBold, color = colors.text)
            Text(text = method.note, style = TextStyles.caption, color = colors.textSecondary)
        }
    }
}

@Composable
private fun FieldWithLabel(label: String, field: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = label, style = TextStyles.smallBold, color = AppTheme.colors.text)
        field()
    }
}

@Composable
private fun PriceLine(label: String, value: String, bold: Boolean) {
    val colors = AppTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = if (bold) TextStyles.bodyBold.copy(fontSize = 18.sp) else TextStyles.small,
            color = if (bold) colors.text else colors.textSecondary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = TextStyles.mono.copy(fontSize = if (bold) 18.sp else 15.sp, fontWeight = FontWeight(700)),
            color = colors.text,
        )
    }
}

/** "To'lov tasdiqlanmoqda..." */
@Composable
private fun WaitingStage() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = AppTheme.colors.primary, modifier = Modifier.size(48.dp))
        Text(
            text = "To'lov tasdiqlanmoqda...",
            style = TextStyles.bodyBold.copy(fontSize = 18.sp),
            color = AppTheme.colors.text,
            modifier = Modifier.padding(top = 20.dp),
        )
    }
}

/** "Kurs ochildi!" */
@Composable
private fun DoneStage(state: CheckoutUiState, onStartFirstLesson: () -> Unit, onOpenMyCourses: () -> Unit) {
    val colors = AppTheme.colors
    Column(modifier = Modifier.fillMaxSize().padding(start = 24.dp, end = 24.dp, bottom = 32.dp)) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Fanak(size = 150.dp, happy = true)
            Text(text = "Kurs ochildi!", style = TextStyles.title, color = colors.text, modifier = Modifier.padding(top = 16.dp))
            Text(
                text = "«${state.course.title}» kursining barcha darslari va materiallari endi sizda.",
                style = TextStyles.body,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
            Row(
                modifier = Modifier
                    .padding(top = 20.dp)
                    .fillMaxWidth()
                    .card()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(text = "Chek raqami", style = TextStyles.small, color = colors.textSecondary, modifier = Modifier.weight(1f))
                Text(text = "[CHEK-ID]", style = TextStyles.mono.copy(fontWeight = FontWeight(700)), color = colors.text)
            }
        }
        PrimaryButton(text = "Birinchi darsni boshlash", onClick = onStartFirstLesson)
        SecondaryButton(text = "Mening kurslarim", onClick = onOpenMyCourses, modifier = Modifier.padding(top = 12.dp))
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun CheckoutPreview() {
    ArabifyTheme {
        CheckoutContent(
            state = CheckoutUiState(course = LocalCourseRepository().getCourse("talaffuz")),
            onBack = {}, onMethodClick = {}, onCardNumberChange = {}, onCardExpiryChange = {}, onPromoChange = {},
            onPay = {}, onStartFirstLesson = {}, onOpenMyCourses = {},
        )
    }
}
