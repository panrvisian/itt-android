plugins {
    id("com.android.library")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.bigbrother.mobile.core.data"
    compileSdk = 37
    buildToolsVersion = "37.0.0"

    defaultConfig {
        minSdk = 31
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    api("androidx.core:core-ktx:1.18.0")
    api("androidx.lifecycle:lifecycle-runtime-ktx:2.11.0")
    api("androidx.datastore:datastore-preferences:1.1.1")
    api("androidx.room:room-runtime:2.8.4")
    api("androidx.room:room-ktx:2.8.4")
    ksp("androidx.room:room-compiler:2.8.4")
    api("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    testImplementation("junit:junit:4.13.2")
    constraints {
        implementation("androidx.annotation:annotation-experimental:1.5.0")
        implementation("androidx.collection:collection-ktx:1.5.0")
    }
}
