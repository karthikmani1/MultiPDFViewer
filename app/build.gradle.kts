plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    id("kotlin-parcelize")
    id("kotlin-kapt")
}

android {
    namespace = "com.skm.multipdfviewer"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.skm.multipdfviewer"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
        viewBinding = true
        dataBinding = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation("com.github.mhiew:android-pdf-viewer:3.2.0-beta.1")
    implementation(libs.room.runtime)
    kapt(libs.room.compiler)
    implementation(libs.lifecycle.runtime.ktx) // LifecycleScope
    implementation(libs.lifecycle.viewmodel.ktx)
   // implementation(libs.lifecycle.ext)
    implementation(libs.room.ktx)
    //kapt(libs.room.compiler)
    //kapt(libs.room.compile.ktx)

}