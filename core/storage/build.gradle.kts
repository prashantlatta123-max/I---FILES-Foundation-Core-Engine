plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.sarotech.files.core.storage"
    compileSdk = 35
    defaultConfig { minSdk = 29 }
}
dependencies {
    implementation(project(":core:common"))
    implementation("androidx.core:core-ktx:1.15.0")
}
