package dev.emwi.zzz.kshader.plugin

import dev.emwi.zzz.kshader.plugin.fir.KShaderFirExtensionRegistrar
import dev.emwi.zzz.kshader.plugin.ir.KShaderIrExtension
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.fir.extensions.FirExtensionRegistrarAdapter

fun CompilerPluginRegistrar.ExtensionStorage.registerKshaderExtensions(configuration: CompilerConfiguration) {
    IrGenerationExtension.registerExtension(KShaderIrExtension())
    FirExtensionRegistrarAdapter.registerExtension(KShaderFirExtensionRegistrar())
}