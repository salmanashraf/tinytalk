plugins {
  id("echopersona.android.library")
  id("echopersona.android.library.compose")
  id("echopersona.spotless")
}

android {
  namespace = "io.getstream.ai.chat.core.designsystem"
}

dependencies {
  // modules
  implementation(projects.core.model)

  // image loading
  api(libs.landscapist.glide)
  api(libs.landscapist.animation)
  api(libs.landscapist.placeholder)

  // compose
  api(libs.androidx.compose.runtime)
  api(libs.androidx.compose.ui)
  api(libs.androidx.compose.ui.tooling)
  api(libs.androidx.compose.ui.tooling.preview)
  api(libs.androidx.compose.material3)
  api(libs.androidx.compose.foundation)
  api(libs.androidx.compose.foundation.layout)
  api(libs.androidx.compose.constraintlayout)
}