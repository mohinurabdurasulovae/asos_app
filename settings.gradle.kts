// Root settings  ·  WP-00
pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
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

rootProject.name = "Asos"

include(":app")

include(":core:common")
include(":core:model")
include(":core:network")
include(":core:datastore")
include(":core:data")
include(":core:navigation")
include(":core:designsystem")
include(":core:ui")
include(":core:testing")

include(":feature:constitution")
include(":feature:legalhelp")
include(":feature:learn")
include(":feature:auth")
include(":feature:home")
include(":feature:profile")
include(":feature:dictionary")
include(":feature:cases")
include(":feature:search")
include(":feature:community")

// Still placeholders (their build.gradle.kts files are empty). Add each line when the
// work package lands, together with the module's dependency in app/build.gradle.kts:
//   :core:database   :core:domain
//   :feature:dictionary   :feature:cases
