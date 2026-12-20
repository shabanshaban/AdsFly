pluginManagement {
    repositories {
        val myketMirror = maven {
            url = uri("https://maven.myket.ir")
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupAndSubgroups("androidx.databinding")
            }
        }
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()

        // Prefer official repositories on GitHub runners; keep the mirror as a fallback.
        if (providers.environmentVariable("GITHUB_ACTIONS").orNull == "true") {
            remove(myketMirror)
            addLast(myketMirror)
        }
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        val myketMirror = maven {
            url = uri("https://maven.myket.ir")
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx\\..*")
                includeGroupAndSubgroups("ir.tapsell")
                includeGroupAndSubgroups("org.chromium.net")
            }
        }
        google()
        mavenCentral()
        maven {
            url = uri("https://ads.maven.yandex.net/")
            content {
                includeGroup("com.yandex.android")
                includeGroupAndSubgroups("com.yandex.ads")
            }
        }
        maven {
            url = uri("https://jitpack.io")
        }

        // Prefer official repositories on GitHub runners; keep the mirror as a fallback.
        if (providers.environmentVariable("GITHUB_ACTIONS").orNull == "true") {
            remove(myketMirror)
            addLast(myketMirror)
        }
    }
}

rootProject.name = "AdsFly"
include(":app")
include(":xAdsFly-core")
include(":xAdsFly-admob")
include(":xAdsFly-tapsell")
include(":xAdsFly-yandex")
include(":xAdsFly-ump")

// Convenience dependency that includes every AdsFly provider.
include(":adsfly")
