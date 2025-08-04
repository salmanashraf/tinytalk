pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        maven(url = "https://jitpack.io")
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven(url = "https://jitpack.io")
    }
}

rootProject.name = "EchoPersona"
include(":app")
include(":baselineprofile")
include(":core:data")
include(":core:designsystem")
include(":core:model")
include(":core:navigation")
include(":core:network")
include(":feature:channels")
include(":feature:messages")
include(":feature:persona")
include(":feature:auth")
