plugins {
  id("echopersona.android.library")
  id("echopersona.android.hilt")

}

android {
  namespace = "com.sa.chat.core.data"
}

dependencies {
  api(projects.core.network)
  api(platform(libs.firebase.bom))
  api(libs.firebase.database)
  api(libs.firebase.auth)
}