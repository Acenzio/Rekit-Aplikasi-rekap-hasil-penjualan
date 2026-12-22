plugins {
    id("com.android.application")
}

android {
    namespace = "id.rekit.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "id.rekit.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 5
        versionName = "1.4.2"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
