plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.healthhub"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.healthhub"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        viewBinding {
            enable = true
        }

    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.play.services.wearable)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.wear)
    implementation(libs.play.services.maps)
    implementation(libs.play.services.location)
    implementation(libs.play.services.fitness)
    implementation(libs.play.services.auth)
}