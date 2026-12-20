import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "dev.adsfly.verification"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        applicationId = "dev.adsfly.verification"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
}

val publicationProperties = Properties().apply {
    file("../../gradle.properties").inputStream().use { load(it) }
}

dependencies {
    implementation(
        "${publicationProperties.getProperty("GROUP")}:adsfly:" +
            publicationProperties.getProperty("VERSION_NAME")
    )
}
