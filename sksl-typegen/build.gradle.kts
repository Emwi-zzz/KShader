plugins {
    alias(libs.plugins.kotlinJvm)
    application
}

val generatedPath = rootProject.extra["generatedPath"] as String

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(libs.kotlin.test)
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("dev.emwi.zzz.kotlin.sksl.typegen.MainKt")
}

tasks.test {
    useJUnitPlatform()
}

tasks.named<JavaExec>("run") {
    args(generatedPath)
}