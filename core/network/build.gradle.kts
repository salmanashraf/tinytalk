plugins {
  id("echopersona.android.library")
  id("echopersona.android.hilt")
  id(libs.plugins.kotlin.serialization.get().pluginId)
  id(libs.plugins.google.secrets.get().pluginId)

}

android {
  namespace = "io.getstream.ai.chat.core.network"

  buildFeatures {
    buildConfig = true
  }
}

dependencies {
  // module
  api(projects.core.model)

  // androidx
  implementation(libs.androidx.startup)

  // network
  api(libs.sandwich)
  api(libs.okhttp.logging)
  implementation(platform(libs.retrofit.bom))
  implementation(libs.retrofit)
  implementation(libs.retrofit.kotlinx.serialization)

  // serialization
  implementation(libs.kotlinx.serialization.json)

  // firebase
  api(platform(libs.firebase.bom))
  api(libs.firebase.database)
}

secrets {
  propertiesFileName = "secrets.properties"
  defaultPropertiesFileName = "secrets.defaults.properties"
}