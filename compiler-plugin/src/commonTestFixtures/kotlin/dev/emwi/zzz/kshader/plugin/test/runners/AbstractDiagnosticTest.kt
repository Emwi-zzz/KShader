package dev.emwi.zzz.kshader.plugin.test.runners

import org.jetbrains.kotlin.compiler.plugin.devkit.runners.BackportedFirPhasedDiagnosticTest
import org.jetbrains.kotlin.compiler.plugin.devkit.services.configureTestDataLibrary
import org.jetbrains.kotlin.test.FirParser

open class AbstractDiagnosticTest : BackportedFirPhasedDiagnosticTest(
    {
        commonFirWithPluginFrontendConfiguration()
    },
    parser = FirParser.LightTree,
)