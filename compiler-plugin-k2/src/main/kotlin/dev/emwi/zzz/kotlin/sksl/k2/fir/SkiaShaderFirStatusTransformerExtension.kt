package dev.emwi.zzz.kotlin.sksl.k2.fir

import dev.emwi.zzz.kotlin.sksl.k2.fir.SkiaShaderFirDeclarationGenerationExtension.Companion.SKSL_SHADER_PREDICATE
import org.jetbrains.kotlin.descriptors.Visibilities
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.copy
import org.jetbrains.kotlin.fir.declarations.FirConstructor
import org.jetbrains.kotlin.fir.declarations.FirDeclaration
import org.jetbrains.kotlin.fir.declarations.FirDeclarationStatus
import org.jetbrains.kotlin.fir.extensions.FirDeclarationPredicateRegistrar
import org.jetbrains.kotlin.fir.extensions.FirStatusTransformerExtension
import org.jetbrains.kotlin.fir.extensions.predicateBasedProvider
import org.jetbrains.kotlin.fir.symbols.impl.FirClassLikeSymbol

class SkiaShaderFirStatusTransformerExtension(session: FirSession) : FirStatusTransformerExtension(session) {
    override fun FirDeclarationPredicateRegistrar.registerPredicates() {
        register(SKSL_SHADER_PREDICATE)
    }

    override fun needTransformStatus(declaration: FirDeclaration): Boolean = true

    override fun transformStatus(
        status: FirDeclarationStatus,
        constructor: FirConstructor,
        containingClass: FirClassLikeSymbol<*>?,
        isLocal: Boolean
    ): FirDeclarationStatus {
        if (containingClass != null && session.predicateBasedProvider.matches(SKSL_SHADER_PREDICATE, containingClass)) {
            return status.copy(visibility = Visibilities.Private)
        }
        return status
    }
}