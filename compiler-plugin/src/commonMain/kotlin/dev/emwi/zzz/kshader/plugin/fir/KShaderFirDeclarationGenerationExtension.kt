package dev.emwi.zzz.kshader.plugin.fir

import dev.emwi.zzz.kshader.plugin.common.KShaderClassId
import dev.emwi.zzz.kshader.plugin.common.KShaderClassId.compiledShaderInterface
import dev.emwi.zzz.kshader.plugin.common.KShaderClassId.shaderEffect
import dev.emwi.zzz.kshader.plugin.fir.util.isShader
import org.jetbrains.kotlin.descriptors.Visibilities
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.declarations.FirDeclarationOrigin
import org.jetbrains.kotlin.fir.declarations.primaryConstructorIfAny
import org.jetbrains.kotlin.fir.extensions.ExperimentalTopLevelDeclarationsGenerationApi
import org.jetbrains.kotlin.fir.extensions.FirDeclarationGenerationExtension
import org.jetbrains.kotlin.fir.extensions.FirDeclarationPredicateRegistrar
import org.jetbrains.kotlin.fir.extensions.FirExtension
import org.jetbrains.kotlin.fir.extensions.MemberGenerationContext
import org.jetbrains.kotlin.fir.extensions.NestedClassGenerationContext
import org.jetbrains.kotlin.fir.extensions.predicateBasedProvider
import org.jetbrains.kotlin.fir.plugin.createCompanionObject
import org.jetbrains.kotlin.fir.plugin.createDefaultPrivateConstructor
import org.jetbrains.kotlin.fir.plugin.createMemberFunction
import org.jetbrains.kotlin.fir.plugin.createMemberProperty
import org.jetbrains.kotlin.fir.resolve.providers.symbolProvider
import org.jetbrains.kotlin.fir.symbols.FirBasedSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirClassLikeSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirClassSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirConstructorSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirNamedFunctionSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirPropertySymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirValueParameterSymbol
import org.jetbrains.kotlin.fir.types.constructClassLikeType
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.Name
import org.jetbrains.kotlin.name.SpecialNames



class KShaderFirDeclarationGenerationExtension(session: FirSession) : FirDeclarationGenerationExtension(session) {
    companion object {
        private val SHADER_STRING_NAME: Name = Name.identifier("shaderCode")
        private val INVOKE_FUNCTION_NAME: Name = Name.identifier("invoke")

        private val COMPANION_CALLABLE_NAMES = setOf(
            SpecialNames.INIT,
            SHADER_STRING_NAME,
            INVOKE_FUNCTION_NAME,
        )
    }
    override fun FirDeclarationPredicateRegistrar.registerPredicates() {
        register(KShaderFirPredicates.shaderClass)
        register(KShaderFirPredicates.shaderPart)
    }

    override fun getNestedClassifiersNames(
        classSymbol: FirClassSymbol<*>,
        context: NestedClassGenerationContext,
    ): Set<Name> = if (classSymbol.isShader()) {
        setOf(SpecialNames.DEFAULT_NAME_FOR_COMPANION_OBJECT)
    } else {
        emptySet()
    }

    override fun getCallableNamesForClass(classSymbol: FirClassSymbol<*>, context: MemberGenerationContext): Set<Name> = if (classSymbol.isShaderCompanion) {
        COMPANION_CALLABLE_NAMES
    } else {
        emptySet()
    }

    @ExperimentalTopLevelDeclarationsGenerationApi
    override fun generateNestedClassLikeDeclaration(
        owner: FirClassSymbol<*>,
        name: Name,
        context: NestedClassGenerationContext,
    ): FirClassLikeSymbol<*>? {
        if (name != SpecialNames.DEFAULT_NAME_FOR_COMPANION_OBJECT || !owner.isShader()) {
            return null
        }

        return createCompanionObject(owner, ShaderCompanionKey) {
            visibility = Visibilities.Public
            superType(
                compiledShaderInterface.constructClassLikeType(
                    typeArguments = emptyArray(),
                    isMarkedNullable = false
                )
            )
        }.symbol
    }

    override fun generateConstructors(
        context: MemberGenerationContext,
    ): List<FirConstructorSymbol> {
        val owner = context.owner.takeIf { it.isShaderCompanion } ?: return emptyList()
        return listOf(createDefaultPrivateConstructor(owner, ShaderCompanionKey).symbol)
    }

    override fun generateProperties(
        callableId: CallableId,
        context: MemberGenerationContext?,
    ): List<FirPropertySymbol> {
        if (callableId.callableName != SHADER_STRING_NAME) return emptyList()
        val owner = context?.owner?.takeIf { it.isShaderCompanion } ?: return emptyList()

        val property = createMemberProperty(
            owner = owner,
            key = ShaderCodeKey,
            name = SHADER_STRING_NAME,
            returnType = session.builtinTypes.stringType.coneType,
            isVal = true,
            hasBackingField = false,
        )
        return listOf(property.symbol)
    }

    override fun generateFunctions(
        callableId: CallableId,
        context: MemberGenerationContext?,
    ): List<FirNamedFunctionSymbol> {
        if (callableId.callableName != INVOKE_FUNCTION_NAME) return emptyList()
        val owner = context?.owner?.takeIf { it.isShaderCompanion } ?: return emptyList()
        val outerClass = owner.resolveOuterClassSymbol() ?: return emptyList()

        val function = createMemberFunction(
            owner = owner,
            key = ShaderCompanionInvokeKey,
            name = INVOKE_FUNCTION_NAME,
            returnType = shaderEffect.constructClassLikeType(
                typeArguments = emptyArray(),
                isMarkedNullable = false,
            ),
        ) {
            status { isOperator = true }
            outerClass.primaryConstructorParams().forEach { param ->
                valueParameter(
                    name = param.name,
                    type = param.resolvedReturnType,
                    isVararg = param.isVararg,
                    hasDefaultValue = param.hasDefaultValue,
                )
            }
        }
        return listOf(function.symbol)
    }
}



private val COMPANION_ORIGIN = FirDeclarationOrigin.Plugin(ShaderCompanionKey)
private val FirClassSymbol<*>.isShaderCompanion: Boolean
    get() = origin == COMPANION_ORIGIN


context(extension : FirExtension)
private fun FirClassSymbol<*>.resolveOuterClassSymbol(): FirClassSymbol<*>? {
    val outerClassId = classId.outerClassId ?: return null
    return extension.session.symbolProvider.getClassLikeSymbolByClassId(outerClassId) as? FirClassSymbol<*>
}

context(extension : FirExtension)
private fun FirClassSymbol<*>.primaryConstructorParams(): List<FirValueParameterSymbol> =
    primaryConstructorIfAny(extension.session)?.valueParameterSymbols.orEmpty()