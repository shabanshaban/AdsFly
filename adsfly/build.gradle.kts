plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.maven.publish)
}

android {
    namespace = "com.farad.xadsfly.bundle"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        minSdk = 24
    }
}

dependencies {
    api(project(":xAdsFly-core"))
    api(project(":xAdsFly-admob"))
    api(project(":xAdsFly-tapsell"))
    api(project(":xAdsFly-yandex"))
    api(project(":xAdsFly-ump"))
}
