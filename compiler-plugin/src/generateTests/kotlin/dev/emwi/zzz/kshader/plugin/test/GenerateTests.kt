package dev.emwi.zzz.kshader.plugin.test

import dev.emwi.zzz.kshader.plugin.test.runners.AbstractBoxTest
import dev.emwi.zzz.kshader.plugin.test.runners.AbstractDiagnosticTest
import org.jetbrains.kotlin.compiler.plugin.devkit.generateDevKitTestsWithJUnit5

fun main() = generateDevKitTestsWithJUnit5 {
    testClass<AbstractDiagnosticTest> {
        model("diagnostics")
    }
    testClass<AbstractBoxTest> {
        model("box")
    }
}