plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.timur588213.wheel"
    compileSdk = 35

    flavorDimensions += "edition"

    productFlavors {
        create("full") { dimension = "edition" }
        create("lite") {
            dimension = "edition"
            applicationIdSuffix = ".lite"
            versionNameSuffix = "-lite"
        }
        create("classic") {
            dimension = "edition"
            applicationIdSuffix = ".classic"
            versionNameSuffix = "-classic"
            minSdk = 9
            targetSdk = 25
        }
    }

    defaultConfig {
        applicationId = "com.timur588213.wheel"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
