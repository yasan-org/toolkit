import org.jetbrains.kotlin.gradle.dsl.JvmTarget

val artifactId = "detekt-rules-compose"

plugins {
    alias(libs.plugins.jetbrains.kotlin.jvm)
}

kotlin {
    explicitApi()

    compilerOptions {
        jvmTarget.set(JvmTarget.fromTarget(libs.versions.jvm.target.library.get()))
    }
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.jvm.target.library.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.jvm.target.library.get())
}

dependencies {
    compileOnly(libs.detekt.api)

    testImplementation(libs.detekt.api)
    testImplementation(libs.detekt.test)
    testImplementation(libs.detekt.test.utils)
    testImplementation(libs.jetbrains.kotlin.test)
}

configure<com.vanniktech.maven.publish.MavenPublishBaseExtension> {
    coordinates(artifactId = artifactId)
}
