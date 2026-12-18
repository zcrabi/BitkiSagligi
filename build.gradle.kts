// Top-level build file
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    // Room'un kod üretmesi için KSP (AGP 9 yerleşik Kotlin ile uyumlu sürüm)
    id("com.google.devtools.ksp") version "2.3.13" apply false
}
