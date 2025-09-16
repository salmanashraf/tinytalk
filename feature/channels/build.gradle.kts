plugins {
  id("echopersona.android.library")
  id("echopersona.android.library.compose")
  id("echopersona.android.feature")
  id("echopersona.android.hilt")

}

android {
  namespace = "com.echopersona.chat.feature.channels"
  defaultConfig {
    consumerProguardFiles("proguard-rules.pro")
  }
}

dependencies {
  implementation(libs.balloon.compose)
}
