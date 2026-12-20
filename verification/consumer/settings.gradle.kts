pluginManagement {
    repositories {
        maven {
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
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenLocal()
        maven {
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
    }
    versionCatalogs {
        create("libs") {
            from(files("../../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "AdsFlyPublicationConsumer"
