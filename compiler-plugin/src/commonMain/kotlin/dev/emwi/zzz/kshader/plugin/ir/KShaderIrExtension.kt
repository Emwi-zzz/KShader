package dev.emwi.zzz.kshader.plugin.ir

import dev.emwi.zzz.kshader.plugin.common.KShaderClassId
import dev.emwi.zzz.kshader.plugin.fir.ShaderCodeKey
import dev.emwi.zzz.kshader.plugin.fir.ShaderCompanionInvokeKey
import dev.emwi.zzz.kshader.plugin.ir.util.forEachAnnotatedClass
import dev.emwi.zzz.kshader.plugin.ir.util.populateFunctionBody
import dev.emwi.zzz.kshader.plugin.ir.util.populatePropertyBody
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.builders.irReturn
import org.jetbrains.kotlin.ir.builders.irReturnUnit
import org.jetbrains.kotlin.ir.builders.irString
import org.jetbrains.kotlin.ir.declarations.IrModuleFragment
import org.jetbrains.kotlin.ir.util.companionObject

class KShaderIrExtension : IrGenerationExtension {
    override fun generate(moduleFragment: IrModuleFragment, pluginContext: IrPluginContext) {
        moduleFragment.forEachAnnotatedClass(KShaderClassId.shaderAnnotation) { shaderClass ->
            val generatedShaderCode = ""
            shaderClass.companionObject()?.let{
                it.populatePropertyBody(pluginContext, ShaderCodeKey) {
                    +irReturn(irString(generatedShaderCode))
                }
                it.populateFunctionBody(pluginContext, ShaderCompanionInvokeKey){
                    +irReturnUnit()
                }
            }
        }
    }
}