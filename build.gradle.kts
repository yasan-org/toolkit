import com.vanniktech.maven.publish.DeploymentValidation
import dev.detekt.gradle.Detekt
import org.gradle.plugins.signing.Sign
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

plugins {
    alias(libs.plugins.jetbrains.kotlin.compose) apply false
    alias(libs.plugins.jetbrains.kotlin.multiplatform) apply false
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.kmp.library) apply false
    alias(libs.plugins.jetbrains.compose) apply false
    alias(libs.plugins.vanniktech.maven.publish) apply false
    alias(libs.plugins.detekt) apply true
    alias(libs.plugins.jetbrains.kotlinx.kover)
    alias(libs.plugins.jetbrains.dokka)
    alias(libs.plugins.iurysouza.modulegraph)
}

val kepkoDetektRules = libs.glass.yasan.kepko.detekt.rules

dependencies {
    dokka(project(":compose"))
    dokka(project(":core"))
    dokka(project(":core-koin"))
    dokka(project(":tracking"))
    dokka(project(":url"))
    dokka(project(":url-koin"))

    subprojects.forEach { subproject ->
        kover(project(subproject.path))
    }

    detektPlugins(project(":detekt-rules-core"))
    detektPlugins(project(":detekt-rules-compose"))
    detektPlugins(kepkoDetektRules)
}

dokka {
    moduleName.set("Toolkit")
    dokkaPublications.html {
        includes.from("README.md")
    }
}

kover {
    reports {
        total {
            binary {
                file = layout.buildDirectory.file("reports/kover/report.ic")
            }
        }
    }
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom(
        "$projectDir/detekt/detekt.yml",
        "$projectDir/detekt/detekt-concrete.yml",
    )
    autoCorrect = true
}

allprojects {
    group = "glass.yasan.toolkit"
    version = "1.7.27"
}

fun Project.configureDetekt() {
    apply(plugin = "dev.detekt")
    tasks.withType<Detekt>().configureEach {
        jvmTarget = libs.versions.jvm.target.library.get()
    }
    detekt {
        buildUponDefaultConfig = true
        config.setFrom("$rootDir/config/detekt/detekt.yml")
        source.from(
            "src/androidMain/kotlin",
            "src/androidTest/kotlin",
            "src/commonMain/kotlin",
            "src/commonTest/kotlin",
            "src/iosMain/kotlin",
            "src/iosTest/kotlin",
            "src/jvmAndroidMain/kotlin",
            "src/jvmMain/kotlin",
            "src/jvmTest/kotlin",
            "src/main/kotlin",
            "src/test/kotlin",
        )
    }
    // After editing a rule, run `./gradlew --stop`: the daemon keeps the old rule set loaded.
    dependencies {
        "detektPlugins"(project(":detekt-rules-core"))
        "detektPlugins"(project(":detekt-rules-compose"))
        "detektPlugins"(kepkoDetektRules)
    }
}

fun Project.configurePublishing() {
    apply(plugin = "com.vanniktech.maven.publish")
    configure<com.vanniktech.maven.publish.MavenPublishBaseExtension> {
        publishToMavenCentral(
            automaticRelease = true,
            validateDeployment = DeploymentValidation.NONE,
        )

        signAllPublications()

        pom {
            name.set("Toolkit")
            description.set("Personal development toolkit for Kotlin Multiplatform")
            inceptionYear.set("2025")
            url.set("https://github.com/yasan-org/toolkit/")
            licenses {
                license {
                    name.set("The Apache License, Version 2.0")
                    url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                    distribution.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                }
            }
            developers {
                developer {
                    id.set("yasanglass")
                    name.set("Yasan Glass")
                    url.set("https://github.com/yasanglass/")
                }
            }
            scm {
                url.set("https://github.com/yasan-org/toolkit/")
                connection.set("scm:git:git://github.com/yasan-org/toolkit.git")
                developerConnection.set("scm:git:ssh://git@github.com/yasan-org/toolkit.git")
            }
        }
    }

    configure<PublishingExtension> {
        repositories.maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/yasan-org/toolkit")
            credentials(PasswordCredentials::class)
        }
    }

    tasks.withType<Sign>().configureEach {
        isEnabled = gradle.startParameter.taskNames.none { it.contains("MavenLocal") }
    }
}

fun Project.configureKover() {
    apply(plugin = "org.jetbrains.kotlinx.kover")
}

fun Project.configureKotlinWarnings() {
    tasks.withType<KotlinCompilationTask<*>>().configureEach {
        compilerOptions.allWarningsAsErrors.set(true)
    }
}

subprojects {
    val isSample = path.contains("sample")

    configureDetekt()
    configureKover()
    configureKotlinWarnings()

    if (isSample.not()) {
        apply(plugin = "org.jetbrains.dokka")
        configurePublishing()
    }
}

moduleGraphConfig {
    readmePath.set("${rootDir}/README.md")
    heading.set("### Modules")
    showFullPath.set(false)
    setStyleByModuleType.set(true)
    nestingEnabled.set(true)
}
