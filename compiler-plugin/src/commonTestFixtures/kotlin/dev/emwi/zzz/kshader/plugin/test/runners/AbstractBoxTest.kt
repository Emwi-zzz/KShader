package dev.emwi.zzz.kshader.plugin.test.runners

import org.jetbrains.kotlin.compiler.plugin.devkit.runners.BackportedFirBlackBoxCodegenTestSpecBase
import org.jetbrains.kotlin.test.FirParser

open class AbstractBoxTest : BackportedFirBlackBoxCodegenTestSpecBase(
    {
        commonFirWithPluginFrontendConfiguration()
    },
    parser = FirParser.LightTree,
)