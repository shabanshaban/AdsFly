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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenLocal()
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
        maven("https://ads.maven.yandex.net/") {
            content {
                includeGroup("com.yandex.android")
                includeGroupAndSubgroups("com.yandex.ads")
            }
        }

        // Prefer official repositories on GitHub runners; keep the mirror as a fallback.
        if (providers.environmentVariable("GITHUB_ACTIONS").orNull == "true") {
            remove(myketMirror)
            addLast(myketMirror)
        }
    }
    versionCatalogs {
        create("libs") {
            from(files("../../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "AdsFlyPublicationConsumer"
