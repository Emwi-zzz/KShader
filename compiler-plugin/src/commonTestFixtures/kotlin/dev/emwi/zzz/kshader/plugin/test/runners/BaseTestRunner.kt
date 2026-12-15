package dev.emwi.zzz.kshader.plugin.test.runners

import dev.emwi.zzz.kshader.plugin.test.services.ExtensionRegistrarConfigurator
import org.jetbrains.kotlin.test.builders.TestConfigurationBuilder
import org.jetbrains.kotlin.test.directives.FirDiagnosticsDirectives
import org.jetbrains.kotlin.test.directives.JvmEnvironmentConfigurationDirectives

fun TestConfigurationBuilder.commonFirWithPluginFrontendConfiguration() {
    defaultDirectives {
        +FirDiagnosticsDirectives.ENABLE_PLUGIN_PHASES
        +FirDiagnosticsDirectives.FIR_DUMP

        +JvmEnvironmentConfigurationDirectives.FULL_JDK
        +ignoreDexingDirective
    }

    useConfigurators(
        ::ExtensionRegistrarConfigurator,
    )
}