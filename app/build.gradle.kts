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
        debug {
            // Google's Official Sample Test IDs (Everyone uses these exact numbers for testing)
            manifestPlaceholders["ADMOB_APP_ID"] = "ca-app-pub-3940256099942544~3347511713"
            buildConfigField("String", "BANNER_AD_UNIT_ID", "\"ca-app-pub-3940256099942544/9214589741\"")
            buildConfigField("String", "INTERSTITIAL_AD_UNIT_ID", "\"ca-app-pub-3940256099942544/1033173712\"")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Your REAL AdMob App ID & Ad Unit IDs (Used only when generating Play Store Release)
            manifestPlaceholders["ADMOB_APP_ID"] = "ca-app-pub-1512353254977091~1058949617"
            buildConfigField("String", "BANNER_AD_UNIT_ID", "\"ca-app-pub-1512353254977091/6471058391\"")
            buildConfigField("String", "INTERSTITIAL_AD_UNIT_ID", "\"ca-app-pub-1512353254977091/9483787430\"")
        }
    }


    /*buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }*/
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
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

    implementation(libs.play.services.ads)
    implementation(libs.user.messaging.platform)

    implementation(libs.androidx.biometric)
    implementation(libs.play.app.update)
    implementation(libs.play.app.update.ktx)

}