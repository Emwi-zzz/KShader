package dev.emwi.zzz.kshader.plugin.fir

import dev.emwi.zzz.kshader.plugin.fir.util.isShader
import org.jetbrains.kotlin.descriptors.Visibilities
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.declarations.FirConstructor
import org.jetbrains.kotlin.fir.declarations.FirDeclaration
import org.jetbrains.kotlin.fir.declarations.FirDeclarationStatus
import org.jetbrains.kotlin.fir.extensions.FirDeclarationPredicateRegistrar
import org.jetbrains.kotlin.fir.extensions.FirStatusTransformerExtension
import org.jetbrains.kotlin.fir.extensions.transform
import org.jetbrains.kotlin.fir.resolve.getContainingClassSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirClassLikeSymbol

class KShaderFirStatusTransformerExtension(session: FirSession) : FirStatusTransformerExtension(session) {
    override fun FirDeclarationPredicateRegistrar.registerPredicates() {
        register(KShaderFirPredicates.shaderClass)
    }

    override fun needTransformStatus(declaration: FirDeclaration): Boolean {
        if (declaration !is FirConstructor || !declaration.isPrimary) return false
        val containingClass = declaration.symbol.getContainingClassSymbol() ?: return false
        return containingClass.isShader()
    }

    override fun transformStatus(
        status: FirDeclarationStatus,
        constructor: FirConstructor,
        containingClass: FirClassLikeSymbol<*>?,
        isLocal: Boolean,
    ): FirDeclarationStatus {
        return status.transform(visibility = Visibilities.Private)
    }
}
