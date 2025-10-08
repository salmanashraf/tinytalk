plugins {
  id("echopersona.android.library")
  id("echopersona.android.library.compose")
  id(libs.plugins.google.secrets.get().pluginId)
}

android {
  namespace = "com.echopersona.chat.core.designsystem"
  buildFeatures {
    buildConfig = true
  }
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
  debugApi(libs.androidx.compose.ui.tooling)
  api(libs.androidx.compose.ui.tooling.preview)
  api(libs.androidx.compose.material3)
  api(libs.androidx.compose.foundation)
  api(libs.androidx.compose.foundation.layout)
  api(libs.androidx.compose.constraintlayout)

    // image loading
  api(libs.coil.compose)

  // Read subscription state in UI (visibility)
  api(projects.core.data)


  // Ads (AdMob)
  api(libs.play.services.ads)

  // Firebase Analytics + Crashlytics
  api(platform(libs.firebase.bom))
  api(libs.firebase.analytics)
  api(libs.firebase.crashlytics)

  //icon
  api(libs.androidx.compose.material.iconsExtended)
}

secrets {
  propertiesFileName = "secrets.properties"
  defaultPropertiesFileName = "secrets.defaults.properties"
}
