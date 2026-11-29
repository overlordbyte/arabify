package uz.arabify

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import org.junit.Rule
import androidx.compose.ui.Modifier
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import uz.arabify.data.LocalCourseRepository
import uz.arabify.data.LocalLessonRepository
import uz.arabify.data.LocalLetterRepository
import uz.arabify.data.LocalWordRepository
import uz.arabify.domain.model.ThemeMode
import uz.arabify.domain.model.UserProfile
import uz.arabify.ui.components.BottomTabBar
import uz.arabify.ui.components.Tab
import uz.arabify.ui.screens.alphabet.AlphabetContent
import uz.arabify.ui.screens.alphabet.AlphabetUiState
import uz.arabify.ui.screens.checkout.CheckoutContent
import uz.arabify.ui.screens.checkout.CheckoutStage
import uz.arabify.ui.screens.checkout.CheckoutUiState
import uz.arabify.ui.screens.complete.CompleteScreen
import uz.arabify.ui.screens.course.CourseDetailContent
import uz.arabify.ui.screens.course.CourseDetailUiState
import uz.arabify.ui.screens.courses.CoursesContent
import uz.arabify.ui.screens.courses.CoursesTab
import uz.arabify.ui.screens.courses.CoursesUiState
import uz.arabify.ui.screens.dictionary.DictionaryContent
import uz.arabify.ui.screens.dictionary.DictionaryUiState
import uz.arabify.ui.screens.home.HomeContent
import uz.arabify.ui.screens.home.HomeUiState
import uz.arabify.ui.screens.letter.LetterLessonContent
import uz.arabify.ui.screens.letter.LetterLessonUiState
import uz.arabify.ui.screens.login.LoginContent
import uz.arabify.ui.screens.login.LoginUiState
import uz.arabify.ui.screens.match.MatchContent
import uz.arabify.ui.screens.match.MatchUiState
import uz.arabify.ui.screens.onboarding.OnboardingContent
import uz.arabify.ui.screens.onboarding.OnboardingUiState
import uz.arabify.ui.screens.profile.ProfileContent
import uz.arabify.ui.screens.pronounce.PronounceContent
import uz.arabify.ui.screens.pronounce.PronounceUiState
import uz.arabify.ui.screens.quiz.QuizContent
import uz.arabify.ui.screens.quiz.QuizUiState
import uz.arabify.ui.screens.video.VideoLessonContent
import uz.arabify.ui.screens.video.VideoLessonUiState
import uz.arabify.ui.screens.welcome.WelcomeScreen
import uz.arabify.ui.theme.ArabifyTheme

/**
 * Har bir ekranning rasmini oladi (emulyatorsiz, kompyuterning o'zida).
 * Rasmlar mobile-android/screenshots papkasiga yoziladi.
 *
 * Ishga tushirish:
 *   ./gradlew :app:testDebugUnitTest --tests "uz.arabify.ScreenshotTest"
 *
 * Eslatma: 3D model (WebView) bu yerda chizilmaydi, faqat haqiqiy telefonda ko'rinadi.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w400dp-h860dp-xxhdpi")
class ScreenshotTest {

    private val letters = LocalLetterRepository()
    private val courses = LocalCourseRepository()
    private val words = LocalWordRepository()

    @get:Rule
    val compose = createComposeRule()

    /**
     * Ekranni chizadi va rasmini saqlaydi.
     * Soat to'xtatilgan: cheksiz animatsiyalar (suzayotgan tulki va h.k.) testni osib qo'ymaydi.
     * LocalInspectionMode = true: 3D model o'rniga oddiy rasm chiziladi.
     */
    private fun shoot(name: String, dark: Boolean = false, content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                ArabifyTheme(themeMode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT) {
                    content()
                }
            }
        }
        compose.mainClock.advanceTimeBy(600)
        compose.onRoot().captureRoboImage(filePath = "../screenshots/$name.png")
    }

    /** Pastki menyuli ekranlar uchun. */
    @Composable
    private fun WithTabs(tab: Tab, content: @Composable () -> Unit) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) { content() }
            BottomTabBar(selected = tab, onSelect = {})
        }
    }

    @Test
    fun s01_welcome() = shoot("01_welcome") {
        WelcomeScreen(onStart = {}, onHaveAccount = {})
    }

    @Test
    fun s02_onboarding() = shoot("02_onboarding") {
        OnboardingContent(state = OnboardingUiState(answers = listOf(0, null, null)), onOptionClick = {}, onNextClick = {}, onBackClick = {})
    }

    @Test
    fun s03_login() = shoot("03_login") {
        LoginContent(
            state = LoginUiState(name = "Aziza"),
            onBack = {}, onUsePhone = {}, onUseEmail = {}, onNameChange = {}, onPhoneChange = {},
            onEmailChange = {}, onCodeChange = {}, onGetCode = {}, onSocialLogin = {}, onConfirm = {},
        )
    }

    @Test
    fun s03b_loginCode() = shoot("03b_login_code") {
        LoginContent(
            state = LoginUiState(showCodeStep = true, code = "12"),
            onBack = {}, onUsePhone = {}, onUseEmail = {}, onNameChange = {}, onPhoneChange = {},
            onEmailChange = {}, onCodeChange = {}, onGetCode = {}, onSocialLogin = {}, onConfirm = {},
        )
    }

    @Test
    fun s04_home() = shoot("04_home") {
        WithTabs(Tab.PATH) {
            HomeContent(
                state = HomeUiState(lessons = LocalLessonRepository().getPath(lessonDone = false)),
                onLessonClick = {}, onOpenLesson = {}, onOpenCourses = {}, onOpenAlphabet = {}, onOpenProfile = {},
            )
        }
    }

    @Test
    fun s05_alphabet() = shoot("05_alphabet") {
        WithTabs(Tab.LETTERS) {
            AlphabetContent(
                state = AlphabetUiState(letters = letters.getAllLetters(), progress = progress()),
                onLetterClick = {}, onCloseSheet = {}, onSoundClick = {}, onOpenLesson = {}, onOpenPronunciation = {},
            )
        }
    }

    @Test
    fun s05b_alphabetSheet() = shoot("05b_alphabet_sheet") {
        WithTabs(Tab.LETTERS) {
            AlphabetContent(
                state = AlphabetUiState(
                    letters = letters.getAllLetters(),
                    progress = progress(),
                    selected = letters.getLetter(3),
                    selectedForms = letters.getForms(3),
                ),
                onLetterClick = {}, onCloseSheet = {}, onSoundClick = {}, onOpenLesson = {}, onOpenPronunciation = {},
            )
        }
    }

    @Test
    fun s06_letterLesson() = shoot("06_letter_lesson") {
        LetterLessonContent(
            state = LetterLessonUiState(
                letter = letters.getLetter(3),
                ipa = letters.getIpa(3),
                tip = letters.getTip(3),
                forms = letters.getForms(3),
                examples = letters.getExamples(3),
            ),
            onClose = {}, onListen = {}, onFormClick = {}, onExampleSound = {},
            onOpenPronunciation = {}, onRecord = {}, onContinue = {},
        )
    }

    @Test
    fun s07_pronounce() = shoot("07_pronounce") {
        PronounceContent(
            state = PronounceUiState(
                letters = letters.getAllLetters(),
                pronunciations = letters.getAllPronunciations(),
                selected = 3,
                phase = 1,
            ),
            onBack = {}, onSound = {}, onLetterClick = {}, onPlay = {}, onPhaseClick = {}, onViewClick = {},
            onSkinClick = {}, onBoneClick = {}, onTeethClick = {}, onCutClick = {}, onSlowClick = {},
        )
    }

    @Test
    fun s08_quiz() = shoot("08_quiz") {
        QuizContent(
            state = QuizUiState(questions = letters.getQuizQuestions()),
            onClose = {}, onListen = {}, onOptionClick = {}, onCheck = {}, onNext = {},
        )
    }

    @Test
    fun s08b_quizCorrect() = shoot("08b_quiz_correct") {
        QuizContent(
            state = QuizUiState(questions = letters.getQuizQuestions(), picked = "ث", checked = true, correctCount = 1),
            onClose = {}, onListen = {}, onOptionClick = {}, onCheck = {}, onNext = {},
        )
    }

    @Test
    fun s08c_quizWrong() = shoot("08c_quiz_wrong") {
        QuizContent(
            state = QuizUiState(questions = letters.getQuizQuestions(), picked = "ت", checked = true),
            onClose = {}, onListen = {}, onOptionClick = {}, onCheck = {}, onNext = {},
        )
    }

    @Test
    fun s09_match() = shoot("09_match") {
        MatchContent(
            state = MatchUiState(pairs = letters.getMatchPairs(), matched = setOf(1), selectedLetter = 0),
            onClose = {}, onLetterClick = {}, onSoundClick = {}, onFinished = {},
        )
    }

    @Test
    fun s10_complete() = shoot("10_complete") {
        CompleteScreen(accuracyPercent = 100, onBackToPath = {}, onPracticeAgain = {})
    }

    @Test
    fun s11_dictionary() = shoot("11_dictionary") {
        val all = words.getAllWords()
        WithTabs(Tab.DICTIONARY) {
            DictionaryContent(
                state = DictionaryUiState(allWords = all, openWord = all[0]),
                onQueryChange = {}, onCategoryClick = {}, onWordClick = {}, onSoundClick = {}, onReset = {},
            )
        }
    }

    @Test
    fun s12_courses() = shoot("12_courses") {
        WithTabs(Tab.COURSES) {
            CoursesContent(
                state = CoursesUiState(allCourses = courses.getAllCourses(), ownedIds = setOf("alif"), materials = courses.getMaterials()),
                onTabClick = {}, onQueryChange = {}, onCategoryClick = {}, onOpenCourse = {}, onMaterialClick = {},
            )
        }
    }

    @Test
    fun s12b_myCourses() = shoot("12b_my_courses") {
        WithTabs(Tab.COURSES) {
            CoursesContent(
                state = CoursesUiState(tab = CoursesTab.MINE, allCourses = courses.getAllCourses(), ownedIds = setOf("alif")),
                onTabClick = {}, onQueryChange = {}, onCategoryClick = {}, onOpenCourse = {}, onMaterialClick = {},
            )
        }
    }

    @Test
    fun s12c_materials() = shoot("12c_materials") {
        WithTabs(Tab.COURSES) {
            CoursesContent(
                state = CoursesUiState(tab = CoursesTab.MATERIALS, allCourses = courses.getAllCourses(), materials = courses.getMaterials(), downloaded = setOf(0)),
                onTabClick = {}, onQueryChange = {}, onCategoryClick = {}, onOpenCourse = {}, onMaterialClick = {},
            )
        }
    }

    @Test
    fun s13_courseDetail() = shoot("13_course_detail") {
        CourseDetailContent(
            state = CourseDetailUiState(course = courses.getCourse("talaffuz"), modules = courses.getModules("talaffuz")),
            onBack = {}, onModuleClick = {}, onContinue = {}, onBuy = {},
        )
    }

    @Test
    fun s14_checkout() = shoot("14_checkout") {
        CheckoutContent(
            state = CheckoutUiState(course = courses.getCourse("talaffuz")),
            onBack = {}, onMethodClick = {}, onCardNumberChange = {}, onCardExpiryChange = {}, onPromoChange = {},
            onPay = {}, onStartFirstLesson = {}, onOpenMyCourses = {},
        )
    }

    @Test
    fun s14b_checkoutDone() = shoot("14b_checkout_done") {
        CheckoutContent(
            state = CheckoutUiState(course = courses.getCourse("talaffuz"), stage = CheckoutStage.DONE),
            onBack = {}, onMethodClick = {}, onCardNumberChange = {}, onCardExpiryChange = {}, onPromoChange = {},
            onPay = {}, onStartFirstLesson = {}, onOpenMyCourses = {},
        )
    }

    @Test
    fun s15_video() = shoot("15_video") {
        VideoLessonContent(
            state = VideoLessonUiState(chapters = courses.getVideoChapters()),
            onBack = {}, onPlayPause = {}, onChapterClick = {}, onPractice = {},
        )
    }

    @Test
    fun s16_profile() = shoot("16_profile") {
        ProfileContent(
            user = UserProfile(name = "Aziza"),
            onBack = {}, onOpenMyCourses = {}, onSoundToggle = {}, onRemindersToggle = {}, onThemeClick = {}, onLogOut = {},
        )
    }

    // Qorong'i rejimdagi bir nechta namuna

    @Test
    fun d01_homeDark() = shoot("dark_04_home", dark = true) {
        WithTabs(Tab.PATH) {
            HomeContent(
                state = HomeUiState(lessons = LocalLessonRepository().getPath(lessonDone = false)),
                onLessonClick = {}, onOpenLesson = {}, onOpenCourses = {}, onOpenAlphabet = {}, onOpenProfile = {},
            )
        }
    }

    @Test
    fun d02_letterDark() = shoot("dark_06_letter_lesson", dark = true) {
        LetterLessonContent(
            state = LetterLessonUiState(
                letter = letters.getLetter(3),
                ipa = letters.getIpa(3),
                tip = letters.getTip(3),
                forms = letters.getForms(3),
                examples = letters.getExamples(3),
            ),
            onClose = {}, onListen = {}, onFormClick = {}, onExampleSound = {},
            onOpenPronunciation = {}, onRecord = {}, onContinue = {},
        )
    }

    @Test
    fun d03_profileDark() = shoot("dark_16_profile", dark = true) {
        ProfileContent(
            user = UserProfile(name = "Aziza", themeMode = ThemeMode.DARK),
            onBack = {}, onOpenMyCourses = {}, onSoundToggle = {}, onRemindersToggle = {}, onThemeClick = {}, onLogOut = {},
        )
    }

    private fun progress(): List<Float> = List(28) { if (it < 2) 1f else if (it < 4) 0.4f else 0f }
}
