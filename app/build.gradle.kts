// ============================================================
// app/build.gradle.kts — Kaushalya-Karnataka
// Kotlin 2.0.21 · AGP 8.4.2 · JVM 21
// NOTE: kotlin.plugin.compose is bundled in Kotlin 2.0+.
//       Do NOT use composeOptions { kotlinCompilerExtensionVersion }
//       with Kotlin 2.0 — the plugin handles it automatically.
// ============================================================

import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)        // Kotlin 2.0+ only
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

// Read secrets from local.properties (never committed to Git)
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) load(file.inputStream())
}

android {
    namespace  = "com.kaushalya.karnataka"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kaushalya.karnataka"
        minSdk        = 26
        targetSdk     = 35
        versionCode   = 1
        versionName   = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Expose Gemini API key as BuildConfig field
        buildConfigField(
            "String",
            "GEMINI_API_KEY",
            "\"${localProperties.getProperty("GEMINI_API_KEY", "")}\""
        )
    }

    // KSP args must be at android{} scope, not inside defaultConfig{}
    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
        arg("room.incremental",    "true")
    }

    buildTypes {
        release {
            isMinifyEnabled   = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isDebuggable        = true
            applicationIdSuffix = ".debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    kotlinOptions {
        jvmTarget = "21"
        freeCompilerArgs += listOf(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi"
        )
    }

    buildFeatures {
        compose     = true
        buildConfig = true
    }

    // ⚠️ Do NOT add composeOptions{} here when using Kotlin 2.0+
    // The kotlin.plugin.compose plugin resolves the compiler extension
    // version automatically from the Compose BOM / compose-runtime.

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)          // required for AppCompat theme bridge
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.compose)          // collectAsStateWithLifecycle
    implementation(libs.androidx.activity.compose)

    // Compose BOM (manages all Compose versions)
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)

    // Navigation
    implementation(libs.navigation.compose)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Hilt DI
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // Gemini AI
    implementation(libs.generativeai)

    // Coil (image loading)
    implementation(libs.coil.compose)

    // ZXing QR Code
    implementation(libs.zxing.android.embedded)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // DataStore (language + theme prefs)
    implementation(libs.datastore.preferences)

    // Accompanist Permissions
    implementation(libs.accompanist.permissions)

    // Kotlinx Serialization (for JSON TypeConverters)
    implementation(libs.kotlinx.serialization.json)
}
