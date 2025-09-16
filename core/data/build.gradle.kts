plugins {
  id("echopersona.android.library")
  id("echopersona.android.hilt")
  id(libs.plugins.google.secrets.get().pluginId)

}

android {
  namespace = "com.sa.chat.core.data"
  buildFeatures {
    buildConfig = true
  }
}

dependencies {
  api(projects.core.network)
  api(platform(libs.firebase.bom))
  api(libs.firebase.database)
  api(libs.firebase.auth)
  api(libs.firebase.storage)

  // Play Billing for subscriptions
  implementation(libs.billing.ktx)
}

secrets {
  propertiesFileName = "secrets.properties"
  defaultPropertiesFileName = "secrets.defaults.properties"
}
