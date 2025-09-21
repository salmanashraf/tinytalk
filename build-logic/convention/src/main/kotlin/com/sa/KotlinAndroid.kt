package com.sa

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

/**
 * Configure base Kotlin with Android options (Kotlin 2.x compatible)
 */
internal fun Project.configureKotlinAndroid(
  commonExtension: CommonExtension<*, *, *, *, *, *>,
) {
  // Android (AGP) options stay on the CommonExtension
  commonExtension.apply {
    compileSdk = 36

    defaultConfig {
      minSdk = 26
    }

    compileOptions {
      sourceCompatibility = JavaVersion.VERSION_17
      targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
      abortOnError = false
    }
  }

  // Kotlin options now live under compilerOptions (Kotlin 2.x)
  // Prefer providers.gradleProperty to read booleans safely
  val warningsAsErrorsProvider = providers
    .gradleProperty("warningsAsErrors")
    .map { it.toBoolean() }
    .orElse(false)

  extensions.configure(KotlinAndroidProjectExtension::class.java) {
    compilerOptions {
      // Treat all Kotlin warnings as errors (configurable via -PwarningsAsErrors=true)
      allWarningsAsErrors.set(warningsAsErrorsProvider)

      freeCompilerArgs.addAll(
        "-opt-in=kotlin.RequiresOptIn",
        // Experimental coroutines APIs (Flow etc.)
        "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
        // Experimental Compose APIs used in your project
        "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
        "-opt-in=androidx.lifecycle.compose.ExperimentalLifecycleComposeApi",
      )

      // Set JVM target to 17
      jvmTarget.set(JvmTarget.JVM_17)
    }
  }
}
