// ============================================================
// Root build.gradle.kts — Kaushalya-Karnataka
// JVM target: 21 | Kotlin: 1.9.x | AGP: 8.x
// ============================================================

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
}
