import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

// ---------------------------------------------------------------------------
// Read API config from local.properties (local dev) with env-var fallback (CI).
// The token is NEVER hardcoded in source. It flows through BuildConfig only.
// ---------------------------------------------------------------------------
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

fun readConfig(key: String, default: String): String {
    val fromLocal = localProps.getProperty(key)
    val fromEnv = System.getenv(key)
    val value = when {
        !fromLocal.isNullOrBlank() -> fromLocal
        !fromEnv.isNullOrBlank() -> fromEnv
        else -> default
    }
    return value
}

val footballApiToken = readConfig("FOOTBALL_DATA_API_TOKEN", "your_api_token_here")
val footballApiBaseUrl = readConfig("FOOTBALL_API_BASE_URL", "https://api.football-data.org/v4")

android {
    namespace = "com.lineupboard.football"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.lineupboard.football"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        // Exposed through BuildConfig — token is never written into source files.
        buildConfigField("String", "FOOTBALL_DATA_API_TOKEN", "\"${footballApiToken}\"")
        buildConfigField("String", "FOOTBALL_API_BASE_URL", "\"${footballApiBaseUrl}\"")

        vectorDrawables { useSupportLibrary = true }
    }

    // -----------------------------------------------------------------------
    // Release signing. Keystore + passwords come ONLY from environment
    // variables (GitHub Secrets in CI). Nothing sensitive is committed.
    // -----------------------------------------------------------------------
    signingConfigs {
        create("release") {
            val keystorePath = System.getenv("ANDROID_KEYSTORE_PATH")
            val keystorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
            val keyAlias = System.getenv("ANDROID_KEY_ALIAS")
            val keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
            if (keystorePath != null && file(keystorePath).exists()) {
                storeFile = file(keystorePath)
                storePassword = keystorePassword
                this.keyAlias = keyAlias
                this.keyPassword = keyPassword
            }
        }
    }

    buildTypes {
        getByName("debug") {
            isMinifyEnabled = false
            isShrinkResources = false
        }
        getByName("release") {
            // NOTE: Verify a non-minified release launch first, then flip these
            // two flags to true and re-test. proguard-rules.pro keeps R8 safe.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Falls back to debug signing locally when the release keystore env
            // vars are absent, so `assembleRelease` never fails on a dev machine.
            // CI always provides the release keystore, producing a real signed build.
            signingConfig = if (System.getenv("ANDROID_KEYSTORE_PATH") != null) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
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
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        // Uncompressed shared libs keep 16 KB page-size alignment on Android 15+.
        // This app ships no native libs, but the setting is safe and future-proof.
        jniLibs { useLegacyPackaging = false }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-splashscreen:1.0.1")

    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.navigation:navigation-compose:2.8.4")

    implementation("androidx.datastore:datastore-preferences:1.1.1")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.jakewharton.retrofit:retrofit2-kotlinx-serialization-converter:1.0.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    debugImplementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.ui:ui-tooling-preview")
}
