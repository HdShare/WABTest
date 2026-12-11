@file:Suppress("UnstableApiUsage")

import com.android.build.gradle.internal.api.BaseVariantOutputImpl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.devtools.ksp)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.compose)
}

val gitVersionCode = rootProject.extra["gitVersionCode"] as Int
val gitVersionSuffix = rootProject.extra["gitVersionSuffix"] as String

val ketStorePath: String? = System.getenv("KEY_STORE_PATH")

android {
    namespace = "io.github.hdshare.wabtest"

    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "io.github.hdshare.wabtest"
        minSdk = 28
        targetSdk = 37
        versionCode = gitVersionCode
        versionName = "1.2.2.$gitVersionSuffix"
        buildConfigField("String", "APP_NAME", "\"WABTest\"")

        ndk {
            //noinspection ChromeOsAbiSupport
            abiFilters += listOf("arm64-v8a")
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    androidResources {
        additionalParameters += listOf("--allow-reserved-package-id", "--package-id", "0x78")
        localeFilters += listOf("zh")
    }

    signingConfigs {
        create("ci") {
            if (!ketStorePath.isNullOrBlank()) {
                storeFile = file(ketStorePath)
                storePassword = System.getenv("KEY_STORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
                enableV2Signing = true
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName(if (!ketStorePath.isNullOrBlank()) "ci" else "debug")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    flavorDimensions += "runtime"
    productFlavors {
        create("modern") {
            dimension = "runtime"
            isDefault = true
        }
        create("legacy") {
            dimension = "runtime"
        }
    }

    packaging {
        resources {
            merges += setOf("META-INF/xposed/*", "assets/xposed_init")
            excludes += "**"
        }
        dex {
            useLegacyPackaging = true
        }
    }

    applicationVariants.all {
        outputs.filterIsInstance<BaseVariantOutputImpl>()
            .forEach { output ->
                output.outputFileName = "${rootProject.name}-${flavorName}-v$versionName-${buildType.name}.apk"
            }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
        freeCompilerArgs.addAll(
            listOf(
                "-Xno-call-assertions",
                "-Xno-param-assertions",
                "-Xno-receiver-assertions"
            )
        )
    }
}

configurations.configureEach {
    exclude(group = "androidx.preference", module = "preference-ktx")
}

dependencies {
    implementation(platform(libs.yukihook.bom))
    ksp(libs.yukihook.compiler)
    implementation(libs.yukihook.core)
    implementation(libs.yukihook.extension.kavaref)

    "modernCompileOnly"(libs.libxposed.api)
    "modernImplementation"(libs.yukihook.runtime.libxposed)
    "legacyCompileOnly"(libs.xposed.api)
    "legacyImplementation"(libs.yukihook.runtime.xposed82)

    implementation(platform(libs.kavaref.bom))
    implementation(libs.kavaref.android)
    implementation(libs.kavaref.core)
    implementation(libs.kavaref.extension)

    implementation(libs.kotlinx.serialization.json)

    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
}
