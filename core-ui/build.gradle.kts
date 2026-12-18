plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.bigbrother.mobile.core.ui"
    compileSdk = 37
    buildToolsVersion = "37.0.0"

    defaultConfig {
        minSdk = 31
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    api(project(":core-data"))
    implementation("androidx.core:core-ktx:1.18.0")
    api(platform("androidx.compose:compose-bom:2026.08.00"))
    api("androidx.compose.foundation:foundation")
    api("androidx.compose.ui:ui")
    api("androidx.compose.ui:ui-tooling-preview")
    api("androidx.compose.material3:material3:1.5.0-alpha27")
    api("androidx.compose.material:material-icons-extended")
    api("top.yukonga.miuix.kmp:miuix-ui-android:0.9.2")
    api("top.yukonga.miuix.kmp:miuix-icons-android:0.9.2")
    api("top.yukonga.miuix.kmp:miuix-blur-android:0.9.2")
    api("top.yukonga.miuix.kmp:miuix-squircle-android:0.9.2")
}
