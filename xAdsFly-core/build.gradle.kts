plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.maven.publish)
}

android {
    namespace = "com.farad.xadsfly"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 24
    }
}

dependencies {
    api(libs.androidx.lifecycle.common)
    implementation(libs.kotlinx.coroutines.android)
}
