plugins {
	id("echopersona.android.library")
	id("echopersona.android.library.compose")
	id("echopersona.android.feature")
	id("echopersona.android.hilt")
	id("echopersona.spotless")
}

android {
	namespace = "com.echopersona.auth"
}

dependencies {
	implementation(libs.balloon.compose)
	api(libs.play.services.auth)
	api(libs.firebase.auth.ktx)
}