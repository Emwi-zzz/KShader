import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    applyDefaultHierarchyTemplate()

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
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
