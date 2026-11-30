package uz.arabify

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import uz.arabify.ui.navigation.AppNavHost
import uz.arabify.ui.navigation.Routes
import uz.arabify.ui.theme.ArabifyTheme

/** Ilovaning yagona Activity'si. Barcha ekranlar Compose'da, [AppNavHost] ichida. */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // Profilda mavzu o'zgarsa, butun ilova qayta chiziladi.
            val user by AppContainer.userRepository.user.collectAsState()
            ArabifyTheme(themeMode = user.themeMode) {
                AppNavHost(startDestination = if (AppContainer.authRepository.isLoggedIn) Routes.HOME else Routes.WELCOME)
            }
        }
    }
}
