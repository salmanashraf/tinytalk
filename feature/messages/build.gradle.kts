plugins {
  id("echopersona.android.library")
  id("echopersona.android.library.compose")
  id("echopersona.android.feature")
  id("echopersona.android.hilt")

  id(libs.plugins.google.secrets.get().pluginId)
}

android {
  namespace = "com.echopersona.chat.feature.messages"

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
  implementation(libs.stream.log)
  implementation(libs.compose.markdown)
//  implementation(libs.localagents.fc)
  implementation(platform(libs.firebase.bom))
  api(libs.firebase.ai)
  implementation(libs.firebase.analytics)
}
