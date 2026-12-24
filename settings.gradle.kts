pluginManagement {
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

        maven {
            url = uri("https://jitpack.io")
            content {
                includeGroup("com.termux.termux-app")
                includeGroup("com.github.termux.termux-app")
            }
        }
    }
}
rootProject.name = "fr3velora"
include(":app")
