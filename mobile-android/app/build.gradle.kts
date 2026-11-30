// "app" modulining build fayli.
// Barcha kutubxona versiyalari shu yerda, bitta joyda yozilgan.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("io.github.takahirom.roborazzi")
}

android {
    namespace = "uz.arabify"
    compileSdk = 35

    defaultConfig {
        applicationId = "uz.arabify"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.2.0"
        // Backend manzili (serverda: arabify.hihi.uz). Lokal sinov uchun gradle.properties: arabifyApiUrl=...
        val apiUrl = (project.findProperty("arabifyApiUrl") as String?) ?: "https://arabify.hihi.uz"
        buildConfigField("String", "API_BASE_URL", "\"$apiUrl\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            // Robolectric ekran rasmlarini olishi uchun resurslar kerak.
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    // Compose (UI)
    val composeBom = platform("androidx.compose:compose-bom:2025.05.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Activity, ViewModel va ekranlar orasida o'tish
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.0")
    implementation("androidx.navigation:navigation-compose:2.9.0")

    // 3D boshni WebView ichida ko'rsatish uchun (assets'dan xavfsiz yuklash)
    implementation("androidx.webkit:webkit:1.13.0")

    // Testlar: har bir ekranning rasmini kompyuterda (emulyatorsiz) olish
    testImplementation(composeBom)
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.43.1")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.43.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
