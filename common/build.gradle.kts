import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
}


kotlin {
    compilerOptions {
        optIn.add("dev.emwi.zzz.kshader.common.annotation.InternalKShaderApi")
    }
    jvmToolchain(25)

    jvm()
    js {
        browser()
        nodejs()
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        nodejs()
        d8()
    }
    sourceSets {
        commonMain {
            dependencies {
            }
        }
    }
}