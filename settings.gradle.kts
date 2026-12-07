pluginManagement {
    repositories {
        maven("https://maven-central-eu.storage-download.googleapis.com/maven2")
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        maven("https://maven-central-eu.storage-download.googleapis.com/maven2")
        google()
        mavenCentral()
    }
}

rootProject.name = "ElectraCore"
include(":shared")
