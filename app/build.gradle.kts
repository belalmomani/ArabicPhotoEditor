plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.arabicphotoeditor"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.arabicphotoeditor"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        // ONNX Runtime ships native libs per ABI; keep only the ones real devices/emulators need.
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
        }
    }

    signingConfigs {
        // يُفعَّل فقط عند توفر ملف Keystore ومتغيرات البيئة (GitHub Actions Secrets)
        create("release") {
            val ksFile = rootProject.file("app/arabic_photo_editor.jks")
            val ksPassword = System.getenv("KEYSTORE_PASSWORD")
            val kPassword  = System.getenv("KEY_PASSWORD")
            if (ksFile.exists() && ksPassword != null && kPassword != null) {
                storeFile     = ksFile
                storePassword = ksPassword
                keyAlias      = "arabic_editor"
                keyPassword   = kPassword
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix   = "-debug"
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
        compose = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // On-device inference engine for the background-removal model (Apache-2.0 / MIT).
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.19.2")

    // JVM unit tests (no Android framework needed).
    testImplementation("junit:junit:4.13.2")
}
