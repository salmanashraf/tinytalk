plugins {
  id("echopersona.android.library")
  id("echopersona.android.library.compose")
  id("echopersona.android.feature")
  id("echopersona.android.hilt")

  id(libs.plugins.kotlin.serialization.get().pluginId)
  id(libs.plugins.google.secrets.get().pluginId)
}

android {
  namespace = "com.tinytalk.world.feature.kids"

  buildFeatures {
    buildConfig = true
  }
  defaultConfig {
    consumerProguardFiles("proguard-rules.pro")
  }
}

secrets {
  propertiesFileName = "secrets.properties"
  defaultPropertiesFileName = "secrets.defaults.properties"
}

dependencies {
  implementation(platform(libs.firebase.bom))
  api(libs.firebase.ai)
  implementation(libs.firebase.analytics)
  implementation(libs.kotlinx.serialization.json)
  implementation(libs.androidx.lifecycle.runtimeCompose)
}
