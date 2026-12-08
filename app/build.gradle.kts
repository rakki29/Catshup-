plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.catchup.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.catchup.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 12
        versionName = "5.3"
    }

    signingConfigs {
        create("catchupKey") {
            val ksFile = rootProject.file("keystore/catchup-release.jks")
            if (ksFile.exists()) {
                storeFile = ksFile
                storePassword = System.getenv("KEYSTORE_PASSWORD") ?: "CatchUp2026Pass"
                keyAlias = System.getenv("KEY_ALIAS") ?: "catchup_key"
                keyPassword = System.getenv("KEY_PASSWORD") ?: "CatchUp2026Pass"
            }
        }
    }

    buildTypes {
        getByName("debug") {
            val ksFile = rootProject.file("keystore/catchup-release.jks")
            if (ksFile.exists()) {
                signingConfig = signingConfigs.getByName("catchupKey")
            }
        }
        release {
            isMinifyEnabled = false
            val ksFile = rootProject.file("keystore/catchup-release.jks")
            if (ksFile.exists()) {
                signingConfig = signingConfigs.getByName("catchupKey")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.media3:media3-exoplayer:1.3.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.3.1")
    implementation("androidx.media3:media3-ui:1.3.1")
}

