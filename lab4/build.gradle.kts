// Top-level build file
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    // Плагін серіалізації для Type-Safe Navigation Compose
    alias(libs.plugins.kotlin.serialization) apply false
    // Плагін KSP для кодогенерації Room
    alias(libs.plugins.ksp) apply false
}
