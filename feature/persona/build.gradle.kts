plugins {
    id("echopersona.android.library")
    id("echopersona.android.library.compose")
    id("echopersona.android.feature")
    id("echopersona.android.hilt")
    id("echopersona.spotless")
    id(libs.plugins.google.secrets.get().pluginId)
}

android {
    namespace = "com.echopersona.persona"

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
    implementation(libs.coil.compose)
}