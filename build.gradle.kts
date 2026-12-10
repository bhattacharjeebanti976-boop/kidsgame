plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// ============================================================
//  ADMOB IDS
//  REAL ids are used ONLY in release builds (the app you publish).
//  Debug builds (running from Android Studio) use Google's TEST ids,
//  so you never click real ads by accident (that can get you banned).
// ============================================================
val REAL_APP_ID       = "ca-app-pub-3313366784380628~8575169489"
val REAL_BANNER       = "ca-app-pub-3313366784380628/4304751984"
val REAL_INTERSTITIAL = "ca-app-pub-3313366784380628/3959915865"
val REAL_REWARDED     = "ca-app-pub-3313366784380628/5234690275"

val TEST_APP_ID       = "ca-app-pub-3940256099942544~3347511713"
val TEST_BANNER       = "ca-app-pub-3940256099942544/9214589741"
val TEST_INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
val TEST_REWARDED     = "ca-app-pub-3940256099942544/5224354917"

android {
    namespace = "com.latencybustersstudio.candyslide"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.latencybustersstudio.candyslide"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = TEST_APP_ID
            buildConfigField("String", "BANNER_ID", "\"$TEST_BANNER\"")
            buildConfigField("String", "INTERSTITIAL_ID", "\"$TEST_INTERSTITIAL\"")
            buildConfigField("String", "REWARDED_ID", "\"$TEST_REWARDED\"")
        }
        release {
            manifestPlaceholders["admobAppId"] = REAL_APP_ID
            buildConfigField("String", "BANNER_ID", "\"$REAL_BANNER\"")
            buildConfigField("String", "INTERSTITIAL_ID", "\"$REAL_INTERSTITIAL\"")
            buildConfigField("String", "REWARDED_ID", "\"$REAL_REWARDED\"")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")

    implementation("com.google.android.gms:play-services-ads:23.2.0")
    implementation("com.google.android.ump:user-messaging-platform:3.0.0")
}
