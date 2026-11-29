package uz.arabify.ui.screens.checkout

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uz.arabify.AppContainer
import uz.arabify.domain.model.Course
import uz.arabify.domain.repository.CourseRepository
import uz.arabify.domain.repository.UserRepository

/** To'lov usuli: kalit, nom va izoh. */
data class PaymentMethod(
    val key: String,
    val name: String,
    val note: String,
)

val paymentMethods = listOf(
    PaymentMethod("payme", "Payme", "Ilovada tasdiqlash"),
    PaymentMethod("click", "Click", "Ilovada tasdiqlash"),
    PaymentMethod("uzum", "Uzum Bank", "Ilovada tasdiqlash"),
    PaymentMethod("card", "Bank kartasi", "Uzcard yoki Humo"),
)

/** To'lov bosqichlari. */
enum class CheckoutStage {
    PAY,     // usul tanlash va "To'lash"
    WAITING, // "To'lov tasdiqlanmoqda..."
    DONE,    // "Kurs ochildi!"
}

data class CheckoutUiState(
    val course: Course,
    val stage: CheckoutStage = CheckoutStage.PAY,
    val method: String = "payme",
    val cardNumber: String = "",
    val cardExpiry: String = "",
    val promoCode: String = "",
) {
    val price: String get() = course.price ?: "0"
}

/**
 * To'lov mantig'i.
 * Hozircha to'lov taqlid qilinadi: 1.5 soniyadan keyin muvaffaqiyatli bo'ladi.
 * Payme/Click/Uzum ulanishi backend bilan birga qo'shiladi.
 */
class CheckoutViewModel(
    courseId: String,
    private val courseRepository: CourseRepository = AppContainer.courseRepository,
    private val userRepository: UserRepository = AppContainer.userRepository,
) : ViewModel() {

    var uiState by mutableStateOf(CheckoutUiState(course = courseRepository.getCourse(courseId)))
        private set

    fun onMethodClick(key: String) {
        uiState = uiState.copy(method = key)
    }

    fun onCardNumberChange(value: String) {
        uiState = uiState.copy(cardNumber = value.filter { it.isDigit() || it == ' ' }.take(19))
    }

    fun onCardExpiryChange(value: String) {
        uiState = uiState.copy(cardExpiry = value.take(5))
    }

    fun onPromoChange(value: String) {
        uiState = uiState.copy(promoCode = value)
    }

    fun onPayClick() {
        uiState = uiState.copy(stage = CheckoutStage.WAITING)
        viewModelScope.launch {
            delay(1500)
            userRepository.buyCourse(uiState.course.id)
            uiState = uiState.copy(stage = CheckoutStage.DONE)
        }
    }
}
