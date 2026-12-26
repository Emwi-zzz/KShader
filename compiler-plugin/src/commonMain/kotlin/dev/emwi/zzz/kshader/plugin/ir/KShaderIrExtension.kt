package dev.emwi.zzz.kshader.plugin.ir

import dev.emwi.zzz.kshader.core.visitor.SkslIrVisitor
import dev.emwi.zzz.kshader.core.visitor.compile
import dev.emwi.zzz.kshader.plugin.common.KShaderClassId
import dev.emwi.zzz.kshader.plugin.common.SHADER_ENTRY_POINT_NAME
import dev.emwi.zzz.kshader.plugin.fir.ShaderCodeKey
import dev.emwi.zzz.kshader.plugin.fir.ShaderCompanionInvokeKey
import dev.emwi.zzz.kshader.plugin.ir.util.forEachAnnotatedClass
import dev.emwi.zzz.kshader.plugin.ir.util.populateFunctionBody
import dev.emwi.zzz.kshader.plugin.ir.util.populatePropertyBody
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.builders.IrBlockBodyBuilder
import org.jetbrains.kotlin.ir.builders.irCall
import org.jetbrains.kotlin.ir.builders.irGet
import org.jetbrains.kotlin.ir.builders.irReturn
import org.jetbrains.kotlin.ir.builders.irString
import org.jetbrains.kotlin.ir.declarations.IrDeclarationOrigin
import org.jetbrains.kotlin.ir.declarations.IrFile
import org.jetbrains.kotlin.ir.declarations.IrModuleFragment
import org.jetbrains.kotlin.ir.declarations.IrParameterKind
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.expressions.IrExpression
import org.jetbrains.kotlin.ir.expressions.impl.IrVarargImpl
import org.jetbrains.kotlin.ir.symbols.IrClassSymbol
import org.jetbrains.kotlin.ir.types.IrType
import org.jetbrains.kotlin.ir.types.isBoolean
import org.jetbrains.kotlin.ir.types.isDouble
import org.jetbrains.kotlin.ir.types.isFloat
import org.jetbrains.kotlin.ir.types.isInt
import org.jetbrains.kotlin.ir.types.typeWith
import org.jetbrains.kotlin.ir.util.companionObject
import org.jetbrains.kotlin.ir.util.constructors
import org.jetbrains.kotlin.ir.util.defaultType
import org.jetbrains.kotlin.ir.util.fileOrNull
import org.jetbrains.kotlin.ir.util.functions
import org.jetbrains.kotlin.ir.util.properties
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.name.Name

class KShaderIrExtension : IrGenerationExtension {
    override fun generate(moduleFragment: IrModuleFragment, pluginContext: IrPluginContext) {
        val builtinsFinder = pluginContext.finderForBuiltins()

        moduleFragment.forEachAnnotatedClass(KShaderClassId.shaderAnnotation) { shaderClass ->
            val hasMain = shaderClass.functions.any { it.name.asString() == SHADER_ENTRY_POINT_NAME }
            val generatedShaderCode = if (hasMain) {
                shaderClass.toShaderIr().compile(::SkslIrVisitor)
            } else {
                ""
            }
            val fromFile = shaderClass.fileOrNull
            val sourceFinder = if (fromFile != null) {
                pluginContext.finderForSource(fromFile)
            } else {
                builtinsFinder
            }
            val shaderEffectClass = sourceFinder.findClass(KShaderClassId.shaderEffect)
            val shaderUniformClass = sourceFinder.findClass(KShaderClassId.shaderUniform)

            shaderClass.companionObject()?.let { companion ->
                companion.populatePropertyBody(pluginContext, ShaderCodeKey) {
                    +irReturn(irString(generatedShaderCode))
                }
                if (shaderEffectClass != null && shaderUniformClass != null) {
                    val invokeFn = companion.functions.firstOrNull {
                        (it.origin as? IrDeclarationOrigin.GeneratedByPlugin)?.pluginKey == ShaderCompanionInvokeKey
                    }
                    companion.populateFunctionBody(pluginContext, ShaderCompanionInvokeKey) {
                        val dispatchReceiver = invokeFn?.dispatchReceiverParameter
                            ?: error("Generated companion invoke() is missing dispatch receiver")
                        val uniformsExpr = buildUniformsList(
                            pluginContext = pluginContext,
                            invokeFn = invokeFn,
                            shaderUniformClass = shaderUniformClass,
                            fromFile = fromFile,
                        )
                        val effectCtor = shaderEffectClass.constructors.first()
                        val effectExpr = irCall(effectCtor).apply {
                            arguments[0] = irGet(dispatchReceiver)
                            arguments[1] = uniformsExpr
                        }
                        +irReturn(effectExpr)
                    }
                }
            }
        }
    }

    private fun IrBlockBodyBuilder.buildUniformsList(
        pluginContext: IrPluginContext,
        invokeFn: IrSimpleFunction,
        shaderUniformClass: IrClassSymbol,
        fromFile: IrFile?,
    ): IrExpression {
        val builtinsFinder = pluginContext.finderForBuiltins()
        val sourceFinder = if (fromFile != null) pluginContext.finderForSource(fromFile) else builtinsFinder
        val uniformType = shaderUniformClass.owner.defaultType
        val listType = pluginContext.irBuiltIns.listClass.typeWith(uniformType)
        val regularParams = invokeFn.parameters.filter { it.kind == IrParameterKind.Regular }
        if (regularParams.isEmpty()) {
            val emptyListFn = builtinsFinder.findFunctions(
                CallableId(FqName("kotlin.collections"), Name.identifier("emptyList")),
            ).first()
            return irCall(emptyListFn, listType).apply {
                typeArguments[0] = uniformType
            }
        }

        val uniformCtor = shaderUniformClass.constructors.first()
        val entries = regularParams.mapNotNull { param ->
            val wrapped = wrapUniformValue(sourceFinder, irGet(param), param.type) ?: return@mapNotNull null
            irCall(uniformCtor).apply {
                arguments[0] = irString(param.name.asString())
                arguments[1] = wrapped
            }
        }

        if (entries.isEmpty()) {
            val emptyListFn = builtinsFinder.findFunctions(
                CallableId(FqName("kotlin.collections"), Name.identifier("emptyList")),
            ).first()
            return irCall(emptyListFn, listType).apply {
                typeArguments[0] = uniformType
            }
        }

        val listOfFn = builtinsFinder.findFunctions(
            CallableId(FqName("kotlin.collections"), Name.identifier("listOf")),
        ).first { fn ->
            val params = fn.owner.parameters.filter { it.kind == IrParameterKind.Regular }
            params.size == 1 && params.first().varargElementType != null
        }
        val varargParam = listOfFn.owner.parameters.first { it.kind == IrParameterKind.Regular }
        val varargArrayType = pluginContext.irBuiltIns.arrayClass.typeWith(uniformType)
        return irCall(listOfFn, listType).apply {
            typeArguments[0] = uniformType
            arguments[varargParam.indexInParameters] = IrVarargImpl(
                startOffset = startOffset,
                endOffset = endOffset,
                type = varargArrayType,
                varargElementType = uniformType,
                elements = entries,
            )
        }
    }

    private fun IrBlockBodyBuilder.wrapUniformValue(
        finder: org.jetbrains.kotlin.backend.common.extensions.DeclarationFinder,
        valueExpr: IrExpression,
        type: IrType,
    ): IrExpression? {
        val (valueClassName, accessorName, isProperty) = when {
            type.isBoolean() -> Triple("BoolValue", null, false)
            type.isInt() -> Triple("IntValue", null, false)
            type.isDouble() -> Triple("FloatValue", null, false)
            type.isFloat() -> Triple("HalfValue", null, false)
            else -> {
                val irClass = (type as? org.jetbrains.kotlin.ir.types.IrSimpleType)?.classifier?.owner as? org.jetbrains.kotlin.ir.declarations.IrClass
                    ?: return null
                when (irClass.name.asString()) {
                    "Float2", "Float3", "Float4", "Half2", "Half3", "Half4" -> Triple("FloatVecValue", "toFloatArray", false)
                    "Int2", "Int3", "Int4" -> Triple("IntVecValue", "toIntArray", false)
                    "ChildShader" -> Triple("ChildShaderValue", "effect", true)
                    else -> return null
                }
            }
        }
        val valueClassId = KShaderClassId.shaderUniformValue.createNestedClassId(Name.identifier(valueClassName))
        val valueClass = finder.findClass(valueClassId) ?: return null
        val argExpr = if (accessorName != null) {
            val irClass = (type as org.jetbrains.kotlin.ir.types.IrSimpleType).classifier.owner as org.jetbrains.kotlin.ir.declarations.IrClass
            val fn = if (isProperty) {
                irClass.properties.firstOrNull { it.name.asString() == accessorName }?.getter
            } else {
                irClass.functions.firstOrNull { it.name.asString() == accessorName }
            } ?: return null
            irCall(fn.symbol).apply {
                arguments[0] = valueExpr
            }
        } else {
            valueExpr
        }
        return irCall(valueClass.constructors.first()).apply {
            arguments[0] = argExpr
        }
    }
}
