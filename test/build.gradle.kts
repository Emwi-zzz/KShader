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
    kotlinCompilerPluginClasspath(project(":compiler-plugin-k2"))
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}