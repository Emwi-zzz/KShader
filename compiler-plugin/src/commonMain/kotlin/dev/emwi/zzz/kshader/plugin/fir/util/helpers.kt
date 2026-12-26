package dev.emwi.zzz.kshader.plugin.fir.util

import dev.emwi.zzz.kshader.plugin.fir.KShaderFirPredicates
import org.jetbrains.kotlin.fir.extensions.FirExtension
import org.jetbrains.kotlin.fir.extensions.predicateBasedProvider
import org.jetbrains.kotlin.fir.symbols.FirBasedSymbol


context(extension : FirExtension)
internal fun FirBasedSymbol<*>.isShader(): Boolean =
    extension.session.predicateBasedProvider.matches(KShaderFirPredicates.shaderClass, this)


context(extension : FirExtension)
internal fun FirBasedSymbol<*>.isShaderPart(): Boolean =
    extension.session.predicateBasedProvider.matches(KShaderFirPredicates.shaderPart, this)