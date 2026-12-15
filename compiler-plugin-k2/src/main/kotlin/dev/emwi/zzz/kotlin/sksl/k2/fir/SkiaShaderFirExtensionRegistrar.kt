package dev.emwi.zzz.kotlin.sksl.k2.fir

import org.jetbrains.kotlin.fir.extensions.FirExtensionRegistrar

class SkiaShaderFirExtensionRegistrar : FirExtensionRegistrar() {
    override fun ExtensionRegistrarContext.configurePlugin() {
        +::SkiaShaderFirDeclarationGenerationExtension
        +::SkiaShaderFirStatusTransformerExtension
    }
}