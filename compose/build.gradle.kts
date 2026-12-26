import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    `maven-publish`
}

kotlin {
    applyDefaultHierarchyTemplate()

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    jvmToolchain(25)

    android {
        namespace = "dev.emwi.zzz.kshader.compose"
        compileSdk = 37
        minSdk = 21
    }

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
        val commonMain = getByName("commonMain") {
            dependencies {
                api(project(":common"))
                api(project(":run-time"))
                implementation(libs.compose.runtime)
                implementation(libs.compose.ui)
            }
        }

        val skiaMain = create("skiaMain") {
            dependsOn(commonMain)
        }

        jvmMain.get().dependsOn(skiaMain)
        jsMain.get().dependsOn(skiaMain)
        wasmJsMain.get().dependsOn(skiaMain)
    }
}

// :compose is a library module; disable Compose UI browser-test executable checks until JS/Wasm UI tests are added.
tasks.matching {
    it.name == "checkComposeUiTestConfigurationForJs" || it.name == "checkComposeUiTestConfigurationForWasmJs"
}.configureEach {
    enabled = false
}
