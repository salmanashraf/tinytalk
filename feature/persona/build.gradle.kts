plugins {
    id("echopersona.android.library")
    id("echopersona.android.library.compose")
    id("echopersona.android.feature")
    id("echopersona.android.hilt")

    id(libs.plugins.google.secrets.get().pluginId)
}

android {
    namespace = "com.tinytalk.world.persona"

    buildFeatures {
        buildConfig = true
    }
}

secrets {
    propertiesFileName = "secrets.properties"
    defaultPropertiesFileName = "secrets.defaults.properties"
}

dependencies {
    implementation(libs.stream.log)
    implementation(libs.compose.markdown)
    api(libs.coil.compose)
    api(libs.coil.network)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.storage)
}