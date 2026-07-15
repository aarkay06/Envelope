pluginManagement {
    repositories {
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
        google()
        mavenCentral()
    }
}

rootProject.name = "Envelope"
include(":app")
include(":core-domain")
include(":core-database")
include(":core-security")
include(":core-ui")
include(":feature-onboarding")
include(":feature-payment")
include(":feature-budget")
include(":feature-categories")
include(":feature-analytics")
include(":feature-settings")
include(":widget")
include(":detekt-rules")

