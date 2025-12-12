// C:\dev\RSS.Reader\settings.gradle.kts

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

rootProject.name = "rss-reader"

include("rss-core", "rss-infra", "rss-cli", "rss-swing")

include("rss-ui-contract")