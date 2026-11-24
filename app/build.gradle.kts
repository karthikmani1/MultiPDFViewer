plugins {
    alias(libs.plugins.android.application)
    //alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.legacy.kapt)
}

android {
    namespace = "com.skm.multipdfviewer"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.skm.multipdfviewer"
        minSdk = 26
        targetSdk = 37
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

    buildFeatures {
        viewBinding = true
        dataBinding = true
    }
    packaging {
        jniLibs {
            useLegacyPackaging = false
        }
    }
}

dependencies {

    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation(libs.android.pdf.viewer)
    implementation(libs.room.runtime)
    kapt(libs.room.compiler)
    implementation(libs.lifecycle.runtime.ktx) // LifecycleScope
    implementation(libs.lifecycle.viewmodel.ktx)
   // implementation(libs.lifecycle.ext)
    implementation(libs.room.ktx)
    //kapt(libs.room.compiler)
    //kapt(libs.room.compile.ktx)
    //implementation("org.jetbrains.kotlin:kotlin-parcelize-runtime:2.2.10")

    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    //implementation(libs.play.services.ads)
    //implementation(libs.user.messaging.platform)

}