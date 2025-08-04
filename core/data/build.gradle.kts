plugins {
  id("echopersona.android.library")
  id("echopersona.android.hilt")
  id("echopersona.spotless")
}

android {
  namespace = "io.getstream.ai.chat.core.data"
}

dependencies {
  api(projects.core.network)
  api(libs.firebase.vertext.ai)
  api(libs.firebase.database.ktx)
  api(libs.firebase.auth.ktx)
}