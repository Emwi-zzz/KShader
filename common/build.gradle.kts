import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    `maven-publish`
}


kotlin {
    compilerOptions {
        optIn.add("dev.emwi.zzz.kshader.common.annotation.InternalKShaderApi")
    }
    jvmToolchain(25)

    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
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