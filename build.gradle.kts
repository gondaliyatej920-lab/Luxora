plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.luxora.glass"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.luxora.glass"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "1.1"
    }
}
dependencies {
    implementation("com.google.mlkit:segmentation-selfie:16.0.0-beta6")
}
