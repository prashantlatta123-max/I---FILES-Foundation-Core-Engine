plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.sarotech.files.feature.explorer"
    compileSdk = 35
    defaultConfig { minSdk = 29 }
    buildFeatures { compose = true }
}
dependencies {
    implementation(project(":core:storage"))
    implementation(project(":core:designsystem"))
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
}
