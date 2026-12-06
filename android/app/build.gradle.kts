plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.smkn19jkt.cbtbrowser"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.smkn19jkt.cbtbrowser"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        // ---------------------------------------------------------------------
        // Supervisor master / recovery code ("kode pengawas").
        //
        // This is a build-time fallback code that a supervisor/proctor can ALWAYS
        // use in the exit dialog to leave an exam, even if the per-exam Exit PIN
        // set in Settings has been forgotten. This guarantees the supervisor can
        // never be permanently locked out.
        //
        // Change it here before building a release, or override it at build time:
        //   KEY: SUPERVISOR_MASTER_CODE env var  ->  e.g. SUPERVISOR_MASTER_CODE=998877 ./gradlew assembleRelease
        // Keep it secret and share it only with proctors.
        // ---------------------------------------------------------------------
        val supervisorMasterCode = System.getenv("SUPERVISOR_MASTER_CODE") ?: "112233"
        buildConfigField("String", "SUPERVISOR_MASTER_CODE", "\"$supervisorMasterCode\"")
    }

    signingConfigs {
        create("release") {
            storeFile = file("release-keystore.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD") ?: "cbtexam2024"
            keyAlias = "cbt-exam-browser"
            keyPassword = System.getenv("KEY_PASSWORD") ?: "cbtexam2024"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.activity:activity-ktx:1.8.2")

    // QR Code Scanner
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // CameraX for QR scanning
    implementation("androidx.camera:camera-camera2:1.3.1")
    implementation("androidx.camera:camera-lifecycle:1.3.1")
    implementation("androidx.camera:camera-view:1.3.1")
}
