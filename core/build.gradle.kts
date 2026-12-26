import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    `maven-publish`
}
val generatedPath = rootProject.extra["generatedPath"] as String

/*
val skslTypeGeneratorTask = project.tasks.register("skslTypeGenerator") {
    dependsOn(":sksl-typegen:run")
    outputs.dir(generatedPath)
}


@OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)
kotlin.sourceSets.getByName("commonMain").generatedKotlin.srcDir(skslTypeGeneratorTask)


*/
kotlin {
    jvmToolchain(25)
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
        testRuns.named("test") {
            executionTask.configure {
                useJUnitPlatform()
            }
        }
    }
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    sourceSets {
        commonMain {
            kotlin.srcDirs("src/main/kotlin")
            dependencies {
                implementation(project(":common"))
            }
        }
        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
            }
        }
        jvmTest {
            kotlin.srcDirs("src/test/kotlin")
            dependencies {
                implementation(libs.kotlin.reflect)
            }
        }
    }
}



tasks.register("test") {
    dependsOn(tasks.named("jvmTest"))
    group = "verification"
    description = "Runs the JVM unit tests (alias for jvmTest)"
}

