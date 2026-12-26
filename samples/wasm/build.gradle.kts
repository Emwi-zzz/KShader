plugins {
    kotlin("multiplatform") version "2.4.20"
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
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "sample-wasm.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation("dev.emwi.zzz:compose:$kshaderVersion")
            implementation("org.jetbrains.compose.runtime:runtime:1.12.1")
            implementation("org.jetbrains.compose.foundation:foundation:1.12.1")
            implementation("org.jetbrains.compose.material:material:1.12.1")
            implementation("org.jetbrains.compose.ui:ui:1.12.1")
        }
    }
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask<*>>().configureEach {
    compilerOptions {
        freeCompilerArgs.add(
            kshaderPlugin.elements.map { files ->
                "-Xplugin=" + files.joinToString(",") { it.asFile.absolutePath }
            },
        )
    }
}

tasks.register<Copy>("publishToDocs") {
    dependsOn("wasmJsBrowserDistribution")
    from(layout.buildDirectory.dir("dist/wasmJs/productionExecutable"))
    into(file("../../docs"))
}
