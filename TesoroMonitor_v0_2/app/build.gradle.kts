plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.example.tesoromonitor"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.tesoromonitor"
        minSdk = 26
        targetSdk = 33
        versionCode = 2
        versionName = "0.2"
    }
}
dependencies { implementation("androidx.core:core-ktx:1.13.1") }
