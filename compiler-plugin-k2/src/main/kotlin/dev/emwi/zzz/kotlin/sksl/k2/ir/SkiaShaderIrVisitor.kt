package dev.emwi.zzz.kotlin.sksl.k2.ir

import dev.emwi.zzz.kotlin.sksl.k2.ShaderCompanionInvokeKey
import dev.emwi.zzz.kotlin.sksl.k2.ShaderCompanionKey
import dev.emwi.zzz.kotlin.sksl.k2.SharedNames
import dev.emwi.zzz.kotlin.sksl.k2.SkslShaderKey
import dev.emwi.zzz.kotlin.sksl.k2.SkslStringKey
import dev.emwi.zzz.kotlin.sksl.k2.fir.SkiaShaderFirDeclarationGenerationExtension
import dev.emwi.zzz.kshader.core.visitor.PlainSkslVisitor
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.backend.common.lower.DeclarationIrBuilder
import org.jetbrains.kotlin.buildtools.api.KotlinLogger
import org.jetbrains.kotlin.fir.extensions.predicate.DeclarationPredicate
import org.jetbrains.kotlin.fir.extensions.predicate.DeclarationPredicate.BuilderContext.annotated
import org.jetbrains.kotlin.fir.extensions.predicateBasedProvider
import org.jetbrains.kotlin.ir.IrElement
import org.jetbrains.kotlin.ir.builders.irBlockBody
import org.jetbrains.kotlin.ir.builders.irDelegatingConstructorCall
import org.jetbrains.kotlin.ir.builders.irGet
import org.jetbrains.kotlin.ir.builders.irReturn
import org.jetbrains.kotlin.ir.builders.irReturnUnit
import org.jetbrains.kotlin.ir.builders.irString
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrConstructor
import org.jetbrains.kotlin.ir.declarations.IrDeclaration
import org.jetbrains.kotlin.ir.declarations.IrDeclarationOrigin
import org.jetbrains.kotlin.ir.declarations.IrFile
import org.jetbrains.kotlin.ir.declarations.IrFunction
import org.jetbrains.kotlin.ir.declarations.IrModuleFragment
import org.jetbrains.kotlin.ir.declarations.IrProperty
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.declarations.IrValueParameter
import org.jetbrains.kotlin.ir.expressions.impl.IrInstanceInitializerCallImpl
import org.jetbrains.kotlin.ir.interpreter.hasAnnotation
import org.jetbrains.kotlin.ir.symbols.UnsafeDuringIrConstructionAPI
import org.jetbrains.kotlin.ir.util.constructors
import org.jetbrains.kotlin.ir.util.dump
import org.jetbrains.kotlin.ir.util.parentAsClass
import org.jetbrains.kotlin.ir.validation.checkers.expression.IrNothingTypeExpressionChecker
import org.jetbrains.kotlin.ir.visitors.IrVisitorVoid
import org.jetbrains.kotlin.ir.visitors.acceptChildrenVoid
import org.jetbrains.kotlin.name.FqName
import java.util.logging.Logger

class SkiaShaderIrVisitor(val pluginContext: IrPluginContext) : IrVisitorVoid(){
    private var capturedGetter: IrSimpleFunction? = null

    var skslString: String? = null
    private var capturedParameters: List<IrValueParameter>? = null
    fun afterVisit() {
        capturedGetter?.body = DeclarationIrBuilder(pluginContext, capturedGetter!!.symbol).run {
            irBlockBody {
                +irReturn(irString(skslString ?: "Wrong"))
            }
        }
    }

    override fun visitElement(element: IrElement) {
        element.acceptChildrenVoid(this)
    }

    override fun visitClass(declaration: IrClass) {
        if(declaration.hasAnnotation(SharedNames.SKSL_SHADER_FQ_NAME)){
            val visitor = IrToAstVisitor()
            val ast = visitor.visit(declaration)
            skslString = PlainSkslVisitor().run {
                visitBlock(ast)
                getResult()
            }
        }
        declaration.acceptChildrenVoid(this)
    }

    override fun visitFunction(declaration: IrFunction) {
        super.visitFunction(declaration)
        val origin = declaration.origin as? IrDeclarationOrigin.GeneratedByPlugin
        when {
            (origin?.pluginKey is ShaderCompanionInvokeKey)  ->
                declaration.body = DeclarationIrBuilder(pluginContext, declaration.symbol).irBlockBody {
                        capturedParameters?.forEach { param -> irGet(param)  }
                        +irReturnUnit()
                    }
                }
        }

    override fun visitProperty(declaration: IrProperty) {
        super.visitProperty(declaration)

        val origin = declaration.origin as? IrDeclarationOrigin.GeneratedByPlugin

        when {
            (origin?.pluginKey is SkslStringKey)  ->
                capturedGetter = declaration.getter ?: return
        }

        return
    }

    @OptIn(UnsafeDuringIrConstructionAPI::class)
    override fun visitConstructor(declaration: IrConstructor) {
        val origin = declaration.origin as? IrDeclarationOrigin.GeneratedByPlugin
        val owner = declaration.parentAsClass
        when {
            (origin?.pluginKey == ShaderCompanionKey) -> {
                val anyConstructor = pluginContext.irBuiltIns.anyClass.owner.constructors.first()
                val companionClass = declaration.parentAsClass

                declaration.body = DeclarationIrBuilder(pluginContext, declaration.symbol).irBlockBody {
                    +irDelegatingConstructorCall(anyConstructor)
                    +IrInstanceInitializerCallImpl(
                        startOffset = startOffset,
                        endOffset = endOffset,
                        classSymbol = companionClass.symbol,
                        type = pluginContext.irBuiltIns.unitType,
                    )
                }
            }
            (owner.hasAnnotation(SharedNames.SKSL_SHADER_FQ_NAME) and declaration.isPrimary) -> {
                capturedParameters = declaration.parameters
            }
        }
        super.visitConstructor(declaration)
    }
}