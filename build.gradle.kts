plugins {
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinJvm) apply false
}

extra.set("generatedPath", project.layout.buildDirectory.dir("generated-src/kotlin/commonMain").get().asFile.absolutePath)

allprojects {
    group = "dev.emwi.zzz"
    repositories {
        google()
        mavenCentral()
        maven("https://packages.jetbrains.team/maven/p/compiler-plugin-dev-kit/eap")
    }
}

