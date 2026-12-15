package dev.emwi.zzz.kshader.plugin.ir.util

import org.jetbrains.kotlin.GeneratedDeclarationKey
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.IrElement
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrDeclarationContainer
import org.jetbrains.kotlin.ir.declarations.IrDeclarationOrigin
import org.jetbrains.kotlin.ir.declarations.IrModuleFragment
import org.jetbrains.kotlin.ir.declarations.IrProperty
import org.jetbrains.kotlin.ir.util.hasAnnotation
import org.jetbrains.kotlin.ir.visitors.IrVisitorVoid
import org.jetbrains.kotlin.ir.visitors.acceptChildrenVoid
import org.jetbrains.kotlin.ir.visitors.acceptVoid
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.backend.common.lower.DeclarationIrBuilder
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.declarations.FirClassLikeDeclaration
import org.jetbrains.kotlin.fir.declarations.FirRegularClass
import org.jetbrains.kotlin.fir.declarations.utils.isCompanion
import org.jetbrains.kotlin.fir.resolve.getContainingDeclaration
import org.jetbrains.kotlin.fir.symbols.impl.FirRegularClassSymbol
import org.jetbrains.kotlin.ir.builders.IrBlockBodyBuilder
import org.jetbrains.kotlin.ir.builders.irBlockBody
import org.jetbrains.kotlin.ir.builders.irReturn
import org.jetbrains.kotlin.ir.builders.irString
import org.jetbrains.kotlin.ir.declarations.IrDeclaration
import org.jetbrains.kotlin.ir.declarations.IrFunction
import org.jetbrains.kotlin.ir.expressions.IrBody
import org.jetbrains.kotlin.ir.expressions.impl.IrConstImpl
import org.jetbrains.kotlin.ir.util.companionObject
import org.jetbrains.kotlin.ir.util.functions

inline fun IrModuleFragment.forEachAnnotatedClass(
    annotationId: ClassId,
    crossinline action: (IrClass) -> Unit
) {
    acceptVoid(object : IrVisitorVoid() {
        override fun visitElement(element: IrElement) {
            if (element is IrDeclarationContainer || element is IrModuleFragment) {
                element.acceptChildrenVoid(this)
            }
        }

        override fun visitClass(declaration: IrClass) {
            if (declaration.hasAnnotation(annotationId)) {
                action(declaration)
            }
            super.visitClass(declaration)
        }
    })
}

internal fun IrDeclaration.isGeneratedBy(key: GeneratedDeclarationKey): Boolean =
    (origin as? IrDeclarationOrigin.GeneratedByPlugin)?.pluginKey == key

internal fun IrFunction.setBlockBody(
    context: IrPluginContext,
    body: IrBlockBodyBuilder.() -> Unit
) {
    this.body = DeclarationIrBuilder(
        generatorContext = context,
        symbol = symbol,
        startOffset = startOffset,
        endOffset = endOffset
    ).irBlockBody(body = body)
}

internal fun IrClass.populatePropertyBody(
    context: IrPluginContext,
    key: GeneratedDeclarationKey,
    body: IrBlockBodyBuilder.() -> Unit
) {
    val getter = declarations
        .filterIsInstance<IrProperty>()
        .firstOrNull { it.isGeneratedBy(key) }
        ?.getter
        ?: return

    getter.setBlockBody(context, body)
}

internal fun IrClass.populateFunctionBody(
    context: IrPluginContext,
    key: GeneratedDeclarationKey,
    body: IrBlockBodyBuilder.() -> Unit
) {
    val function = functions.firstOrNull { it.isGeneratedBy(key) } ?: return
    function.setBlockBody(context, body)
}

fun FirClassLikeDeclaration.companionParentSymbol(session: FirSession): FirRegularClassSymbol? {
    val regularClass = this as? FirRegularClass ?: return null
    if (!regularClass.isCompanion) return null

    return (regularClass.getContainingDeclaration(session) as? FirRegularClass)?.symbol
}