plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("kotlinx-serialization")
}

android {
    namespace = "com.robloxdashboard"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.robloxdashboard"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            isDebuggable = true
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
        freeCompilerArgs += listOf("-Xopt-in=kotlin.RequiresOptIn")
    }

    buildFeatures {
        compose = true
        viewBinding = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1,LICENSE,NOTICE}/*"
        }
    }
}

dependencies {
    // Core Android
    val coreKtx = "1.13.1"
    val lifecycle = "2.8.2"
    val room = "2.6.1"
    val activity = "1.9.0"
    val fragment = "1.8.0"
    val material3 = "1.3.0-alpha01"
    val composeBom = "2024.04.01"
    val navigation = "2.7.7"
    val retrofit = "2.11.0"
    val okhttp = "4.12.0"
    val kotlinxSerialization = "1.6.3"
    val kotlinxDatetime = "0.6.0"
    val securityCrypto = "1.1.0-alpha06"
    val biometric = "1.2.0-alpha04"
    val datastore = "1.1.1"
    val coroutines = "1.8.0"
    val coil = "2.6.0"

    // AndroidX Core
    implementation("androidx.core:core-ktx:$coreKtx")
    implementation("androidx.activity:activity-compose:$activity")
    implementation("androidx.fragment:fragment-ktx:$fragment")

    // Lifecycle & ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycle")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:$lifecycle")

    // Room Database
    implementation("androidx.room:room-runtime:$room")
    implementation("androidx.room:room-ktx:$room")
    ksp("androidx.room:room-compiler:$room")

    // Navigation
    implementation("androidx.navigation:navigation-compose:$navigation")

    // Material 3 + Compose BOM
    implementation(platform("androidx.compose:compose-bom:$composeBom"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3:$material3")
    implementation("androidx.compose.material3:material3-window-size-class:$material3")

    // Retrofit + OkHttp + Serialization
    implementation("com.squareup.retrofit2:retrofit:$retrofit")
    implementation("com.squareup.retrofit2:converter-kotlinx-serialization:$retrofit")
    implementation("com.squareup.okhttp3:okhttp:$okhttp")
    implementation("com.squareup.okhttp3:logging-interceptor:$okhttp")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:$kotlinxSerialization")

    // Kotlinx Datetime
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:$kotlinxDatetime")

    // Security (EncryptedSharedPreferences, Keystore)
    implementation("androidx.security:security-crypto:$securityCrypto")
    implementation("androidx.biometric:biometric:$biometric")

    // DataStore (for settings)
    implementation("androidx.datastore:datastore-preferences:$datastore")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:$coroutines")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:$coroutines")

    // Coil (Image loading)
    implementation("io.coil-kt:coil-compose:$coil")

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4:$composeBom")
    debugImplementation("androidx.compose.ui:ui-tooling:$composeBom")
    debugImplementation("androidx.compose.ui:ui-test-manifest:$composeBom")
}