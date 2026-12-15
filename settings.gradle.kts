pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://packages.jetbrains.team/maven/p/compiler-plugin-dev-kit/eap")
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id.startsWith("org.jetbrains.kotlin.compiler.plugin.devkit")) {
                if (requested.id.id == "org.jetbrains.kotlin.compiler.plugin.devkit") {
                    useModule("org.jetbrains.kotlin.compiler.plugin.devkit:settings:${requested.version ?: "0.0.4-dev-408"}")
                } else {
                    useModule("org.jetbrains.kotlin.compiler.plugin.devkit:plugins:${requested.version ?: "0.0.4-dev-408"}")
                }
            }
        }
    }
}

plugins {
    id("org.jetbrains.kotlin.compiler.plugin.devkit") version "0.0.4-dev-408"
}

rootProject.name = "KShader"

include("core")
include("sksl-typegen")
include("compiler-plugin-k2")
include("test")
include("run-time")
include("compiler-plugin")