import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

plugins {
    alias(libs.plugins.compiler.plugin.devkit)
}

pluginDevKit {
    versionHierarchy {
        splitDev(2, 4, 20)
    }
    componentRegistrar =
        "dev.emwi.zzz.kshader.plugin.KShaderCompilerPlugin"
    commandLineProcessor =
        "dev.emwi.zzz.kshader.plugin.KShaderCommandLineProcessor"
    generateTestsClass =
        "dev.emwi.zzz.kshader.plugin.test.GenerateTestsKt"

    dependencies {
        commonMainImplementation(project(":common"))
        commonMainImplementation(project(":core"))
        commonTestImplementation(project(":run-time"))
        commonTestImplementation(libs.kctfork.core)
    }

    testDataLibraries {
        common(project(":run-time"))
        common(project(":common"))
    }
}