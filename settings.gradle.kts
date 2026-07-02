pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven { url = uri("https://maven.fabricmc.net/") }
        maven {
            name = "GTNH Maven"
            url = uri("https://nexus.gtnewhorizons.com/repository/public/")
            content { includeGroupByRegex("com\\.gtnewhorizons.*") }
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}

rootProject.name = "skinsandcapes"

include(":core")
include(":adapters:mc-1.7.10")
include(":adapters:mc-1.12.2")
include(":adapters:mc-1.20.1")
include(":adapters:mc-1.19")
include(":adapters:mc-1.21.1")
include(":adapters:mc-1.19-fabric")
include(":adapters:mc-1.20.1-fabric")
include(":adapters:mc-1.21.1-fabric")
