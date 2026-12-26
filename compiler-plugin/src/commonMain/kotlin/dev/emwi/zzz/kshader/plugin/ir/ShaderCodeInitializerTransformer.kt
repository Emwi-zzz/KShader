package dev.emwi.zzz.kshader.plugin.ir

import dev.emwi.zzz.kshader.plugin.fir.ShaderCodeKey
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.backend.common.lower.DeclarationIrBuilder
import org.jetbrains.kotlin.ir.IrStatement
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrDeclarationOrigin
import org.jetbrains.kotlin.ir.declarations.IrProperty
import org.jetbrains.kotlin.ir.visitors.IrElementTransformerVoid
import org.jetbrains.kotlin.ir.builders.irBlockBody
import org.jetbrains.kotlin.ir.builders.irReturn
import org.jetbrains.kotlin.ir.builders.irString

class ShaderCodeInitializerTransformer(
    private val context: IrPluginContext,
    val shaderCode: String
) : IrElementTransformerVoid() {
    override fun visitClass(declaration: IrClass): IrStatement {
        if (declaration.isCompanion) {
            return super.visitClass(declaration)
        }
        return declaration
    }

    override fun visitProperty(declaration: IrProperty): IrStatement {
        val origin = declaration.origin as? IrDeclarationOrigin.GeneratedByPlugin
        if (origin?.pluginKey == ShaderCodeKey) {
            populateProperty(declaration)
        }
        return declaration
    }

    private fun populateProperty(property: IrProperty) {
        property.getter?.let { getter ->
            if (property.backingField == null) {
                getter.body = DeclarationIrBuilder(context, getter.symbol).irBlockBody {
                    +irReturn(irString(shaderCode))
                }
                return
            }
        }
    }
}