package uz.arabify.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import uz.arabify.domain.model.PathLesson
import uz.arabify.ui.components.BottomTabBar
import uz.arabify.ui.components.Tab
import uz.arabify.ui.screens.alphabet.AlphabetScreen
import uz.arabify.ui.screens.checkout.CheckoutScreen
import uz.arabify.ui.screens.complete.CompleteScreen
import uz.arabify.ui.screens.course.CourseDetailScreen
import uz.arabify.ui.screens.courses.CoursesScreen
import uz.arabify.ui.screens.courses.CoursesTab
import uz.arabify.ui.screens.dictionary.DictionaryScreen
import uz.arabify.ui.screens.home.HomeScreen
import uz.arabify.ui.screens.letter.LetterLessonScreen
import uz.arabify.ui.screens.login.LoginScreen
import uz.arabify.ui.screens.match.MatchScreen
import uz.arabify.ui.screens.onboarding.OnboardingScreen
import uz.arabify.ui.screens.pronounce.PronounceScreen
import uz.arabify.ui.screens.profile.ProfileScreen
import uz.arabify.ui.screens.quiz.QuizScreen
import uz.arabify.ui.screens.video.VideoLessonScreen
import uz.arabify.ui.screens.welcome.WelcomeScreen

/**
 * Ilovadagi barcha ekranlar va ular orasidagi o'tishlar shu faylda.
 * Biror tugma qayerga olib borishini bilish uchun shu yerga qarash kifoya.
 */
@Composable
fun AppNavHost(startDestination: String = Routes.WELCOME) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = startDestination) {

        // ---------- Kirish ----------

        composable(Routes.WELCOME) {
            WelcomeScreen(
                onStart = { nav.navigate(Routes.ONBOARDING) },
                onHaveAccount = { nav.navigate(Routes.LOGIN) },
            )
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinished = { nav.navigate(Routes.LOGIN) },
                onExit = { nav.popBackStack() },
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoggedIn = { openHomeAfterLogin(nav) },
                onExit = { nav.popBackStack() },
            )
        }

        // ---------- Pastki menyudagi 4 bo'lim ----------

        composable(Routes.HOME) {
            WithTabBar(nav, Tab.PATH) {
                HomeScreen(
                    onOpenLesson = { lesson -> openPathLesson(nav, lesson) },
                    onOpenCourses = { openTab(nav, Tab.COURSES) },
                    onOpenAlphabet = { openTab(nav, Tab.LETTERS) },
                    onOpenProfile = { nav.navigate(Routes.PROFILE) },
                )
            }
        }

        composable(Routes.ALPHABET) {
            WithTabBar(nav, Tab.LETTERS) {
                AlphabetScreen(
                    onOpenLesson = { index -> nav.navigate(Routes.letter(index)) },
                    onOpenPronunciation = { index -> nav.navigate(Routes.pronounce(index)) },
                )
            }
        }

        composable(Routes.DICTIONARY) {
            WithTabBar(nav, Tab.DICTIONARY) {
                DictionaryScreen()
            }
        }

        composable(
            route = Routes.COURSES,
            arguments = listOf(navArgument("tab") { type = NavType.StringType; defaultValue = "catalog" }),
        ) { entry ->
            val startTab = if (entry.arguments?.getString("tab") == "mine") CoursesTab.MINE else CoursesTab.CATALOG
            WithTabBar(nav, Tab.COURSES) {
                CoursesScreen(
                    startTab = startTab,
                    onOpenCourse = { id -> nav.navigate(Routes.course(id)) },
                )
            }
        }

        // ---------- Dars ----------

        composable(
            route = Routes.LETTER,
            arguments = listOf(navArgument("index") { type = NavType.IntType }),
        ) { entry ->
            val index = entry.arguments?.getInt("index") ?: 0
            LetterLessonScreen(
                letterIndex = index,
                onClose = { nav.popBackStack() },
                onOpenPronunciation = { letterIndex -> nav.navigate(Routes.pronounce(letterIndex)) },
                onContinue = { nav.navigate(Routes.QUIZ) },
            )
        }

        composable(
            route = Routes.PRONOUNCE,
            arguments = listOf(navArgument("index") { type = NavType.IntType }),
        ) { entry ->
            PronounceScreen(
                letterIndex = entry.arguments?.getInt("index") ?: 0,
                onBack = { nav.popBackStack() },
            )
        }

        composable(Routes.QUIZ) {
            QuizScreen(
                onClose = { nav.popBackStack() },
                onFinished = { correct -> nav.navigate(Routes.match(correct)) },
            )
        }

        composable(
            route = Routes.MATCH,
            arguments = listOf(navArgument("correct") { type = NavType.IntType; defaultValue = 0 }),
        ) { entry ->
            val correct = entry.arguments?.getInt("correct") ?: 0
            MatchScreen(
                onClose = { nav.popBackStack() },
                onFinished = { nav.navigate(Routes.complete(correct)) },
            )
        }

        composable(
            route = Routes.COMPLETE,
            arguments = listOf(navArgument("correct") { type = NavType.IntType; defaultValue = 0 }),
        ) { entry ->
            val correct = entry.arguments?.getInt("correct") ?: 0
            // Aniqlik: avvalgi 5 ta to'g'ri mashq + bu darsdagi 3 savol (prototipdagi hisob).
            val accuracy = Math.round((correct + 5) * 100f / 8f)
            CompleteScreen(
                accuracyPercent = accuracy,
                onBackToPath = { openTab(nav, Tab.PATH) },
                onPracticeAgain = {
                    nav.navigate(Routes.QUIZ) { popUpTo(Routes.HOME) }
                },
            )
        }

        // ---------- Kurslar ----------

        composable(
            route = Routes.COURSE,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            val id = entry.arguments?.getString("id") ?: "alif"
            CourseDetailScreen(
                courseId = id,
                onBack = { nav.popBackStack() },
                onOpenVideo = { nav.navigate(Routes.VIDEO) },
                onBuy = { nav.navigate(Routes.checkout(id)) },
            )
        }

        composable(
            route = Routes.CHECKOUT,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            CheckoutScreen(
                courseId = entry.arguments?.getString("id") ?: "alif",
                onBack = { nav.popBackStack() },
                onStartFirstLesson = {
                    nav.navigate(Routes.VIDEO) { popUpTo(Routes.COURSES) }
                },
                onOpenMyCourses = { openMyCourses(nav) },
            )
        }

        composable(Routes.VIDEO) {
            VideoLessonScreen(
                onBack = { nav.popBackStack() },
                onPractice = { nav.navigate(Routes.pronounce(5)) }, // Ḥā harfi
            )
        }

        // ---------- Profil ----------

        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { nav.popBackStack() },
                onOpenMyCourses = { openMyCourses(nav) },
                onLoggedOut = {
                    // Hamma ekranlarni yopib, boshidan boshlaymiz.
                    nav.navigate(Routes.WELCOME) { popUpTo(0) { inclusive = true } }
                },
            )
        }
    }
}

/** Ekran ostiga pastki menyuni qo'shadi. */
@Composable
private fun WithTabBar(nav: NavHostController, tab: Tab, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
        BottomTabBar(selected = tab, onSelect = { openTab(nav, it) })
    }
}

/** Pastki menyudagi bo'limni ochadi. Orqada faqat bosh sahifa qoladi. */
private fun openTab(nav: NavHostController, tab: Tab) {
    val route = when (tab) {
        Tab.PATH -> Routes.HOME
        Tab.LETTERS -> Routes.ALPHABET
        Tab.DICTIONARY -> Routes.DICTIONARY
        Tab.COURSES -> Routes.courses()
    }
    nav.navigate(route) {
        popUpTo(Routes.HOME)
        launchSingleTop = true
    }
}

/** "Mening kurslarim" tabini ochadi. */
private fun openMyCourses(nav: NavHostController) {
    nav.navigate(Routes.courses("mine")) {
        popUpTo(Routes.HOME)
    }
}

/** Kirishdan keyin bosh sahifa: orqaga bosilsa kirish ekranlariga qaytmasin. */
private fun openHomeAfterLogin(nav: NavHostController) {
    nav.navigate(Routes.HOME) {
        popUpTo(Routes.WELCOME) { inclusive = true }
    }
}

/** Dars yo'lidagi tugun bosilganda qaysi ekran ochilishi. */
private fun openPathLesson(nav: NavHostController, lesson: PathLesson) {
    when (lesson.id) {
        "alif" -> nav.navigate(Routes.QUIZ)              // takrorlash o'yini
        "jim" -> nav.navigate(Routes.pronounce(5))       // Ḥā talaffuzi
        else -> nav.navigate(Routes.letter(lesson.letterIndex ?: 0))
    }
}
