plugins {
	id("echopersona.android.library")
	id("echopersona.android.library.compose")
	id("echopersona.android.feature")
	id("echopersona.android.hilt")

}

android {
	namespace = "com.tinytalk.world.auth"
}

dependencies {
    implementation(libs.balloon.compose)
    implementation(platform(libs.firebase.bom))
    api(libs.play.services.auth)
    api(libs.firebase.auth)
    implementation(projects.core.data)
}
