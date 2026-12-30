rootProject.name = "uhc"

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS

    repositories {
        mavenCentral()
        mavenLocal()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://jitpack.io")
        maven("https://repo.xenondevs.xyz/releases")
    }
}

include("api", "engine")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")