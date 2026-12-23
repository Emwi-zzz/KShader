plugins {
    kotlin("multiplatform") version "2.4.20"
    id("org.jetbrains.compose") version "1.12.1"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.20"
}

val kshaderRoot = file("../..")

kotlin {
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "sample-wasm.js"
            }
        }
        binaries.executable()
    }

    compilerOptions {
        val pluginJar = kshaderRoot.resolve("compiler-plugin/build/libs/compiler-plugin-k2420.jar").absolutePath
        val coreJar = kshaderRoot.resolve("core/build/libs/core-jvm.jar").absolutePath
        val commonJar = kshaderRoot.resolve("common/build/libs/common-jvm.jar").absolutePath
        freeCompilerArgs.addAll(
            "-Xplugin=$pluginJar,$coreJar,$commonJar",
            "-opt-in=dev.emwi.zzz.kshader.common.annotation.InternalKShaderApi",
        )
    }

    sourceSets {
        commonMain.dependencies {
            implementation("dev.emwi.zzz:compose")
            implementation("org.jetbrains.compose.runtime:runtime:1.12.1")
            implementation("org.jetbrains.compose.foundation:foundation:1.12.1")
            implementation("org.jetbrains.compose.material:material:1.12.1")
            implementation("org.jetbrains.compose.ui:ui:1.12.1")
        }
    }
}

tasks.register<Copy>("publishToDocs") {
    dependsOn("wasmJsBrowserDistribution")
    from(layout.buildDirectory.dir("dist/wasmJs/productionExecutable"))
    into(file("../../docs"))
}
