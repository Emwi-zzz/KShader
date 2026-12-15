package dev.emwi.zzz.kotlin.sksl.k2

import dev.emwi.zzz.kotlin.sksl.k2.fir.SkiaShaderFirExtensionRegistrar
import dev.emwi.zzz.kotlin.sksl.k2.ir.SkiaShaderIrGenerationExtension
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.fir.extensions.FirExtensionRegistrarAdapter

@OptIn(ExperimentalCompilerApi::class)
class SkiaShaderCompilerPluginRegistrar() : CompilerPluginRegistrar() {
    override val pluginId: String = ""
    override val supportsK2 = true

    override fun ExtensionStorage.registerExtensions(
        configuration: CompilerConfiguration,
    ) {
        FirExtensionRegistrarAdapter.registerExtension(
            SkiaShaderFirExtensionRegistrar()
        )
        IrGenerationExtension.registerExtension(
            SkiaShaderIrGenerationExtension()
        )
    }
}