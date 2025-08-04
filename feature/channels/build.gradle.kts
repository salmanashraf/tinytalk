plugins {
  id("echopersona.android.library")
  id("echopersona.android.library.compose")
  id("echopersona.android.feature")
  id("echopersona.android.hilt")
  id("echopersona.spotless")
}

android {
  namespace = "io.getstream.ai.chat.feature.channels"
}

dependencies {
  implementation(libs.balloon.compose)
  implementation(libs.coil.compose)
}