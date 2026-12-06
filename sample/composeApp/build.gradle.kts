import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinNativeCompile

plugins {
    alias(libs.plugins.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.jetbrains.kotlin.compose)
    alias(libs.plugins.jetbrains.kotlin.serialization)
}

kotlin {
    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-sensitive-resolution")
    }

    android {
        namespace = "glass.yasan.toolkit.sample.shared"
        compileSdk {
            val (major, minor) = libs.versions.sample.android.sdk.compile.get().split('.').map(String::toInt)
            version = release(major) { minorApiLevel = minor }
        }
        minSdk = libs.versions.sample.android.sdk.min.get().toInt()

        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(libs.versions.jvm.target.library.get()))
        }

        androidResources { enable = true }
    }
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(libs.versions.jvm.target.library.get()))
        }
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "composeApp.js"
            }
        }
        binaries.executable()
    }

    js {
        browser {
            commonWebpackConfig {
                outputFileName = "composeApp.js"
            }
        }
        binaries.executable()
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(project(":compose"))
                implementation(project(":koin"))

                implementation(libs.jetbrains.compose.components.resources)
                implementation(libs.jetbrains.compose.foundation)
                implementation(libs.jetbrains.compose.material3)
                implementation(libs.jetbrains.compose.runtime)
                implementation(libs.jetbrains.compose.ui)
                implementation(libs.androidx.navigation.compose)
                implementation(libs.glass.yasan.kepko.persistence)
                implementation(libs.glass.yasan.kepko.component)
                implementation(libs.glass.yasan.kepko.foundation)
                implementation(libs.jetbrains.kotlinx.serialization.core)
                implementation(libs.koin.compose)
                implementation(libs.koin.compose.viewmodel)
                implementation(libs.koin.core)
            }
        }
        commonTest {
            dependencies {
                implementation(libs.jetbrains.kotlin.test)
                implementation(libs.jetbrains.kotlinx.coroutines.test)
            }
        }
        jvmMain {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.jetbrains.kotlinx.coroutines.swing)
            }
        }
    }
}

// The metadata compilations of the shared native source sets load the common metadata klibs of
// every dependency, and unrelated libraries reuse the same klib name (Compose `foundation` and Kepko
// `foundation`, for one). The compiler reports that as a "KLIB loader" warning that no source change
// or compiler flag can silence, so these tasks cannot treat warnings as errors. The same sources are
// still compiled with warnings as errors by each iOS target.
tasks.withType<KotlinNativeCompile>()
    .matching { it.name.endsWith("KotlinMetadata") }
    .configureEach {
        compilerOptions.allWarningsAsErrors.set(false)
    }

compose.desktop {
    application {
        mainClass = "glass.yasan.toolkit.sample.MainKt"

        buildTypes.release.proguard {
            configurationFiles.from(project.file("proguard-desktop.pro"))
        }

        nativeDistributions {
            targetFormats(
                TargetFormat.Dmg,
                TargetFormat.Msi,
                TargetFormat.Deb,
                TargetFormat.Rpm,
                TargetFormat.Exe,
                TargetFormat.Pkg,
            )
            packageName = "Toolkit"
            packageVersion = project.version.toString()
            description = "Explore the Toolkit libraries for Kotlin Multiplatform"
            licenseFile.set(rootProject.file("LICENSE"))
            macOS {
                iconFile.set(project.file("src/jvmMain/resources/app_icon.icns"))
                bundleID = "glass.yasan.toolkit.sample"
                dockName = "Toolkit"
            }
            windows {
                iconFile.set(project.file("src/jvmMain/resources/app_icon.ico"))
            }
            linux {
                iconFile.set(project.file("src/jvmMain/resources/app_icon.png"))
                packageName = "toolkit-sample"
                debMaintainer = "yasanglass@gmail.com"
                appCategory = "Development"
                rpmLicenseType = "Apache-2.0"
                menuGroup = "Development"
            }
        }
    }
}
