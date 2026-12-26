import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

plugins {
    kotlin("multiplatform") version "2.4.20"
    id("com.android.application") version "9.1.1"
    id("org.jetbrains.compose") version "1.12.1"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.20"
}

val kshaderVersion = "0.1.0-SNAPSHOT"

val kshaderPlugin = configurations.create("kshaderPlugin") {
    isCanBeConsumed = false
    isCanBeResolved = true
}

dependencies {
    kshaderPlugin("dev.emwi.zzz:compiler-plugin-k2420:$kshaderVersion")
    kshaderPlugin("dev.emwi.zzz:core-jvm:$kshaderVersion")
    kshaderPlugin("dev.emwi.zzz:common-jvm:$kshaderVersion")
}

kotlin {
    jvmToolchain(25)

    androidTarget()

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "mandelbrot-wasm.js"
            }
        }
        binaries.executable()
    }

    compilerOptions {
        freeCompilerArgs.add("-opt-in=dev.emwi.zzz.kshader.common.annotation.InternalKShaderApi")
    }

    sourceSets {
        commonMain.dependencies {
            implementation("dev.emwi.zzz:compose:$kshaderVersion")
            implementation("org.jetbrains.compose.runtime:runtime:1.12.1")
            implementation("org.jetbrains.compose.foundation:foundation:1.12.1")
            implementation("org.jetbrains.compose.material:material:1.12.1")
            implementation("org.jetbrains.compose.ui:ui:1.12.1")
        }
        androidMain.dependencies {
            implementation("androidx.activity:activity-compose:1.10.1")
        }
    }
}

android {
    namespace = "dev.emwi.zzz.kshader.sample.mandelbrot"
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.emwi.zzz.kshader.sample.mandelbrot"
        minSdk = 21
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
}

tasks.withType<KotlinCompilationTask<*>>().configureEach {
    compilerOptions {
        freeCompilerArgs.add(
            kshaderPlugin.elements.map { files ->
                "-Xplugin=" + files.joinToString(",") { it.asFile.absolutePath }
            },
        )
    }
}
