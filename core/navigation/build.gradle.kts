plugins {
  id("echopersona.android.library")
  id("echopersona.android.library.compose")
  id("echopersona.android.hilt")
  id(libs.plugins.kotlin.serialization.get().pluginId)

}

android {
  namespace = "com.echopersona.chat.core.navigation"
}

dependencies {
  implementation(projects.core.designsystem)
  api(projects.core.model)

  implementation(libs.kotlinx.coroutines.android)
  api(libs.androidx.navigation.compose)

  // Serialization
  implementation(libs.kotlinx.serialization.json)
}
