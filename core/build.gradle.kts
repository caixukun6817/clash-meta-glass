plugins {
    kotlin("android")
    id("com.android.library")
    id("kotlinx-serialization")
}

// UI-only build: preserve the matching 2.11.37 ARM64 native runtime from
// the user-supplied APK (SHA-256 recorded in glass-build/third-party.json).
// No Go submodule or native runtime code is modified.
dependencies {
    implementation(project(":common"))
    implementation(libs.androidx.core)
    implementation(libs.kotlin.coroutine)
    implementation(libs.kotlin.serialization.json)
}
