import java.net.URLClassLoader
import java.util.zip.ZipFile
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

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
        withHostTest {}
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
                implementation(project(":core-koin"))
                implementation(project(":tracking"))
                implementation(project(":url"))
                implementation(project(":url-koin"))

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
                implementation(libs.jetbrains.kotlinx.coroutines.swing)
            }
        }
    }
}

// ProGuard has written classes that the JVM refuses to load or to verify, which only shows as a crash on the screen
// that first needs the class. Loading every optimized class here fails the release build instead.
tasks.matching { it.name == "proguardReleaseJars" }.configureEach {
    doLast {
        val jars = outputs.files.asFileTree.matching { include("**/*.jar") }.files
        val malformed = mutableListOf<String>()
        val urls = jars.map { it.toURI().toURL() }.toTypedArray()
        URLClassLoader(urls, ClassLoader.getPlatformClassLoader()).use { loader ->
            jars.forEach { jar ->
                ZipFile(jar).use { zip ->
                    zip.entries().asSequence()
                        .map { it.name }
                        .filter { it.endsWith(".class") && !it.startsWith("META-INF/") }
                        .filterNot { it.endsWith("module-info.class") }
                        .forEach { entry ->
                            val name = entry.removeSuffix(".class").replace('/', '.')
                            try {
                                // Listing the methods makes the JVM verify the bytecode too.
                                Class.forName(name, false, loader).declaredMethods
                            } catch (error: LinkageError) {
                                // Any other error is a class that needs a dependency the app does not ship.
                                if (error is ClassFormatError || error is VerifyError) {
                                    malformed += "$name in ${jar.name}: ${error.message?.lineSequence()?.first()}"
                                }
                            }
                        }
                }
            }
        }
        if (malformed.isNotEmpty()) {
            throw GradleException("ProGuard wrote classes that the JVM rejects:\n" + malformed.joinToString("\n"))
        }
    }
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
