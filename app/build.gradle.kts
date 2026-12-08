plugins {
    id("com.android.application")
}

android {
    namespace = "com.webviewbrowser"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.webviewbrowser"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // GitHub Actions aplica a assinatura v1/v2/v3/v4 depois do assembleRelease.
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // AGP 9.6 fornece Kotlin integrado; o alvo Kotlin acompanha targetCompatibility.
}

dependencies {
    implementation("androidx.webkit:webkit:1.18.0")
    implementation("androidx.activity:activity-ktx:1.12.2")
    implementation("androidx.core:core-ktx:1.17.0")
}
