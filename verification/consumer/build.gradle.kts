import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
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
    buildFeatures {
        compose = true
    }
    // Built-in Kotlin reads extra Kotlin directories from AndroidSourceSet.kotlin.
    // Compile the actual documentation examples against the Maven artifacts.
    sourceSets.named("main") {
        kotlin.directories += "../../docs/examples/kotlin"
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
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation("androidx.fragment:fragment-ktx:1.9.1")
}

