package dev.emwi.zzz.kotlin.sksl.k2.fir

import dev.emwi.zzz.kotlin.sksl.k2.ShaderCompanionInvokeKey
import dev.emwi.zzz.kotlin.sksl.k2.ShaderCompanionKey
import dev.emwi.zzz.kotlin.sksl.k2.SharedNames
import dev.emwi.zzz.kotlin.sksl.k2.SkslShaderKey
import dev.emwi.zzz.kotlin.sksl.k2.SkslStringKey
import org.jetbrains.kotlin.descriptors.Visibilities
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.declarations.FirClass
import org.jetbrains.kotlin.fir.declarations.FirDeclarationOrigin
import org.jetbrains.kotlin.fir.declarations.FirRegularClass
import org.jetbrains.kotlin.fir.declarations.primaryConstructorIfAny
import org.jetbrains.kotlin.fir.extensions.*
import org.jetbrains.kotlin.fir.extensions.predicate.DeclarationPredicate
import org.jetbrains.kotlin.fir.plugin.createCompanionObject
import org.jetbrains.kotlin.fir.plugin.createDefaultPrivateConstructor
import org.jetbrains.kotlin.fir.plugin.createMemberFunction
import org.jetbrains.kotlin.fir.plugin.createMemberProperty
import org.jetbrains.kotlin.fir.resolve.providers.symbolProvider
import org.jetbrains.kotlin.fir.symbols.impl.*
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.name.Name
import org.jetbrains.kotlin.name.SpecialNames

class SkiaShaderFirDeclarationGenerationExtension(session : FirSession) : FirDeclarationGenerationExtension(session) {
    companion object {
        val SKSL_STRING_NAME = Name.identifier("skslString")
        val SKSL_SHADER_PREDICATE = DeclarationPredicate.create {
            annotated(SharedNames.SKSL_SHADER_FQ_NAME)
        }

        private val INVOKE_FUNCTION_NAME = Name.identifier("invoke")

        private val HAS_SKSL_SHADER_PREDICATE = DeclarationPredicate.create {
            hasAnnotated(SharedNames.SKSL_SHADER_FQ_NAME)
        }
    }

    override fun FirDeclarationPredicateRegistrar.registerPredicates() {
        register(SKSL_SHADER_PREDICATE)
    }

    override fun getCallableNamesForClass(
        classSymbol: FirClassSymbol<*>,
        context: MemberGenerationContext
    ): Set<Name> {
        return when {
            classSymbol.origin == FirDeclarationOrigin.Plugin(ShaderCompanionKey) -> {
                setOf(SpecialNames.INIT, SKSL_STRING_NAME, INVOKE_FUNCTION_NAME)
            }

            else -> emptySet()
        }
    }

    override fun getNestedClassifiersNames(
        classSymbol: FirClassSymbol<*>,
        context: NestedClassGenerationContext
    ): Set<Name> {
        return when {
            (session.predicateBasedProvider.matches(SKSL_SHADER_PREDICATE, classSymbol))
                -> setOf(SpecialNames.DEFAULT_NAME_FOR_COMPANION_OBJECT)

            else -> emptySet()
        }
    }

    override fun generateConstructors(context: MemberGenerationContext): List<FirConstructorSymbol> {
        val owner = context.owner
        if (owner.origin != FirDeclarationOrigin.Plugin(ShaderCompanionKey)) return emptyList()

        return listOf(createDefaultPrivateConstructor(owner, ShaderCompanionKey).symbol)
    }

    override fun generateProperties(
        callableId: CallableId,
        context: MemberGenerationContext?,
    ): List<FirPropertySymbol> {
        val owner = context?.owner ?: return emptyList()
        if (callableId.callableName != SKSL_STRING_NAME) return emptyList()
        if (owner.origin != FirDeclarationOrigin.Plugin(ShaderCompanionKey)) return emptyList()

        val property = createMemberProperty(
            owner = owner,
            key = SkslStringKey,
            name = SKSL_STRING_NAME,
            returnType = session.builtinTypes.stringType.coneType,
            isVal = true,
            hasBackingField = false,
        )

        return listOf(property.symbol)
    }

    @ExperimentalTopLevelDeclarationsGenerationApi
    override fun generateNestedClassLikeDeclaration(
        owner: FirClassSymbol<*>,
        name: Name,
        context: NestedClassGenerationContext
    ) : FirClassLikeSymbol<*>? {
        val companion = createCompanionObject(owner, ShaderCompanionKey){
            visibility = Visibilities.Public
        }
        return companion.symbol
    }

    override fun generateFunctions(
        callableId: CallableId,
        context: MemberGenerationContext?,
    ): List<FirNamedFunctionSymbol> {
        val owner = context?.owner ?: return emptyList()
        if (callableId.callableName != INVOKE_FUNCTION_NAME) return emptyList()
        if (owner.origin != FirDeclarationOrigin.Plugin(ShaderCompanionKey)) return emptyList()
        val outerClassId = owner.classId.outerClassId ?: return emptyList()
        val outerClassSymbol: FirClassSymbol<*> = session.symbolProvider
            .getClassLikeSymbolByClassId(outerClassId) as? FirClassSymbol<*>
            ?: return emptyList()

        val constructorParams = outerClassSymbol
            .primaryConstructorIfAny(session)
            ?.valueParameterSymbols
            .orEmpty()
        return listOf(
            createMemberFunction(
                owner = owner,
                key = ShaderCompanionInvokeKey,
                name = INVOKE_FUNCTION_NAME,
                returnType = session.builtinTypes.unitType.coneType
            ){
                status {
                    isOperator = true
                }
                for (param in constructorParams) {
                    valueParameter(
                        name = param.name,
                        type = param.resolvedReturnType,
                        isVararg = param.isVararg,
                        hasDefaultValue = param.hasDefaultValue,
                    )
                }
            }.symbol
        )
    }
}