plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.jetbrains.kotlin.compose)
    alias(libs.plugins.kontain)
}

android {
    namespace = "glass.yasan.toolkit.sample"
    compileSdk {
        val (major, minor) = libs.versions.sample.android.sdk.compile.get().split('.').map(String::toInt)
        version = release(major) { minorApiLevel = minor }
    }

    sourceSets["main"].kotlin.srcDir("src/main/kotlin")

    defaultConfig {
        applicationId = "glass.yasan.toolkit.sample"
        minSdk = libs.versions.sample.android.sdk.min.get().toInt()
        targetSdk = libs.versions.sample.android.sdk.target.get().toInt()
        // Raised by scripts/release.sh.
        versionCode = 2
        versionName = project.version.toString()
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.jvm.target.library.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.jvm.target.library.get())
    }
}

dependencies {
    implementation(project(":sample:composeApp"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.android)

    debugImplementation(libs.jetbrains.compose.ui.tooling)
}

kontain {
    packages.add("glass.yasan.toolkit.sample")
}
