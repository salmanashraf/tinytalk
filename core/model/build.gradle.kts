plugins {
  id("echopersona.android.library")
  id("kotlin-parcelize")
  id(libs.plugins.kotlin.serialization.get().pluginId)

}

android {
  namespace = "com.echopersona.chat.core.model"
}

dependencies {
  implementation(libs.kotlinx.reflect)
  api(libs.kotlinx.serialization.json)
  api(libs.firebase.config)

  compileOnly(libs.compose.stable.marker)
}