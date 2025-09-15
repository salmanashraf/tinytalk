plugins {
    id("echopersona.android.application")
    id("echopersona.android.application.compose")
    id("echopersona.android.hilt")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.baselineprofile)
    id(libs.plugins.google.secrets.get().pluginId)
    alias(libs.plugins.firebase.crashlytics)
}

android {
    namespace = "com.echopersona.chat"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.echopersona.chat"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            // Use non-optimized default to avoid Compose attach-time NPEs
            proguardFiles(
                getDefaultProguardFile("proguard-android.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        manifestPlaceholders["ADMOB_APP_ID"] = (providers.gradleProperty("ADMOB_APP_ID").orNull
            ?: "ca-app-pub-3940256099942544~3347511713")
    }
}


dependencies {
    // Cores
    implementation(projects.core.designsystem)
    implementation(projects.core.navigation)
    implementation(projects.core.data)

    // Features
    implementation(projects.feature.channels)
    implementation(projects.feature.messages)
    implementation(projects.feature.persona)
    implementation(projects.feature.auth)

    // Compose
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.lifecycle.viewModelCompose)
    implementation(libs.androidx.compose.material)
    implementation(libs.androidx.compose.material.iconsExtended)

    // Compose Image Loading
    implementation(libs.landscapist.glide)
    implementation(libs.landscapist.animation)
    implementation(libs.landscapist.placeholder)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Network
    implementation(libs.sandwich)
    implementation(libs.okhttp.logging)

    // Serialization
    implementation(libs.kotlinx.serialization.json)

    // Logger
    implementation(libs.stream.log)

    // Baseline Profiles
    implementation(libs.androidx.profileinstaller)
    baselineProfile(project(":baselineprofile"))
    implementation(libs.play.services.auth)

    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.lifecycle.runtimeKtx)

    // Ads (AdMob)
    implementation(libs.play.services.ads)

    // Firebase Analytics + Crashlytics
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)

}

if (file("google-services.json").exists()) {
    apply(plugin = libs.plugins.gms.googleServices.get().pluginId)
}

secrets {
    propertiesFileName = "secrets.properties"
    defaultPropertiesFileName = "secrets.defaults.properties"
}
