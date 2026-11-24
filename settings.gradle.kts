// settings.gradle.kts — declares the root project name and module list.

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "NailBiteBreaker"
include(":app")
include(":core:model")
include(":core:database")
include(":core:data")
include(":feature:home")
include(":feature:exercise")
include(":feature:progress")
include(":feature:social")
include(":feature:mirror")
