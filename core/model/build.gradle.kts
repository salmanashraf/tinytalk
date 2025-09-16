plugins {
  id("echopersona.android.library")
  id("kotlin-parcelize")
  id(libs.plugins.kotlin.serialization.get().pluginId)

}

android {
  namespace = "com.echopersona.chat.core.model"
  defaultConfig {
    consumerProguardFiles("proguard-rules.pro")
  }
}

dependencies {
  implementation(libs.kotlinx.reflect)
  api(libs.kotlinx.serialization.json)
  api(libs.firebase.config)

  compileOnly(libs.compose.stable.marker)
}
