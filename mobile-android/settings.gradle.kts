// Loyiha sozlamalari: qaysi modullar borligi va kutubxonalar qayerdan yuklanishi.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Arabify"
include(":app")
