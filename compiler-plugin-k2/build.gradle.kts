plugins {
    alias(libs.plugins.kotlinJvm)
}

group = "dev.emwi.zzz"
version = "0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":run-time"))
    implementation(project(":core"))
    testImplementation(libs.junit)
    compileOnly(libs.kotlin.compiler.embeddable)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlin.compiler.embeddable)
    testImplementation(libs.kctfork.core)
}

kotlin {
    jvmToolchain(25)
    compilerOptions {
        freeCompilerArgs.addAll(
            "-opt-in=org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi",
            "-opt-in=org.jetbrains.kotlin.fir.symbols.SymbolInternals",

            "-Xphases-to-dump-after=Lowerings",
            "-Xdump-directory=${layout.buildDirectory.get()}/ir-dump"
        )
    }
}

tasks.test {
    useJUnitPlatform()
}