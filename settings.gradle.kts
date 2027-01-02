pluginManagement {
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/") { // Google mirror of Maven Central, avoids rate limits
            allowInsecureContinueWhenDisabled.set(true)
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        val githubUser = providers.gradleProperty("githubUsername").orNull
        val token = providers.gradleProperty("githubToken").orNull
        if (!githubUser.isNullOrBlank() && !token.isNullOrBlank()) {
            maven("https://maven.pkg.github.com/yasan-org/*") {
                name = "GitHubPackages"
                credentials {
                    username = githubUser
                    password = token
                }
                content { includeGroupAndSubgroups("glass.yasan") }
            }
        } else if (gradle.parent == null) {
            val missing = listOfNotNull(
                "githubUsername (GH_PACKAGES_USERNAME in CI)".takeIf { githubUser.isNullOrBlank() },
                "githubToken (GH_PACKAGES_TOKEN in CI)".takeIf { token.isNullOrBlank() },
            )
            logger.warn("⚠️  Missing or blank: ${missing.joinToString()}. Skipping GitHub Packages and using the other repositories.")
        }
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/") { // Google mirror of Maven Central, avoids rate limits
            allowInsecureContinueWhenDisabled.set(true)
        }
        mavenCentral()
    }
}

rootProject.name = "toolkit"
include(":compose")
include(":core")
include(":core-koin")
include(":detekt-rules-compose")
include(":detekt-rules-core")
include(":tracking")
include(":url")
include(":url-koin")
if (gradle.parent == null) {
    include(":sample")
    include(":sample:androidApp")
    include(":sample:composeApp")
}
