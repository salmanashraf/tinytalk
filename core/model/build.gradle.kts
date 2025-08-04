plugins {
  id("echopersona.android.library")
  id("kotlin-parcelize")
  id(libs.plugins.kotlin.serialization.get().pluginId)
  id("echopersona.spotless")
}

android {
  namespace = "io.getstream.ai.chat.core.model"
}

dependencies {
  implementation(libs.kotlinx.reflect)
  api(libs.kotlinx.serialization.json)
  api(libs.firebase.config)

  compileOnly(libs.compose.stable.marker)
}