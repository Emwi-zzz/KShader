package dev.emwi.zzz.kshader.plugin.fir

import dev.emwi.zzz.kshader.plugin.common.KShaderClassId
import dev.emwi.zzz.kshader.plugin.ir.util.companionParentSymbol
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.declarations.FirClassLikeDeclaration
import org.jetbrains.kotlin.fir.extensions.FirDeclarationPredicateRegistrar
import org.jetbrains.kotlin.fir.extensions.FirSupertypeGenerationExtension
import org.jetbrains.kotlin.fir.extensions.predicateBasedProvider
import org.jetbrains.kotlin.fir.types.ConeKotlinType
import org.jetbrains.kotlin.fir.types.FirResolvedTypeRef
import org.jetbrains.kotlin.fir.types.classId
import org.jetbrains.kotlin.fir.types.constructClassLikeType

class KShaderFirSupertypeExtension(
    session: FirSession
) : FirSupertypeGenerationExtension(session) {
    override fun FirDeclarationPredicateRegistrar.registerPredicates() {
        register(KShaderFirPredicates.shaderClass)
    }

    override fun needTransformSupertypes(declaration: FirClassLikeDeclaration): Boolean {
        val owner = declaration.companionParentSymbol(session)?: return false
        return session.predicateBasedProvider.matches(KShaderFirPredicates.shaderClass, owner)
    }

    override fun computeAdditionalSupertypes(
        classLikeDeclaration: FirClassLikeDeclaration,
        resolvedSupertypes: List<FirResolvedTypeRef>,
        typeResolver: TypeResolveService
    ): List<ConeKotlinType> {
        val targetClassId = KShaderClassId.compiledShaderInterface
        if (resolvedSupertypes.any { it.coneType.classId == targetClassId }) {
            return emptyList()
        }
        return listOf(targetClassId.constructClassLikeType(emptyArray(), isMarkedNullable = false))
    }
}