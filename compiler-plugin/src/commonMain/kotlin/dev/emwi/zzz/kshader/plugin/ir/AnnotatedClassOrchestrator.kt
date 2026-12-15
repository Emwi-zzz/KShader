package dev.emwi.zzz.kshader.plugin.ir

import org.jetbrains.kotlin.ir.IrElement
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrDeclarationContainer
import org.jetbrains.kotlin.ir.declarations.IrModuleFragment
import org.jetbrains.kotlin.ir.util.hasAnnotation
import org.jetbrains.kotlin.ir.visitors.IrVisitorVoid
import org.jetbrains.kotlin.ir.visitors.acceptChildrenVoid
import org.jetbrains.kotlin.name.ClassId

class AnnotatedClassOrchestrator(
    private val annotationId: ClassId,
    private val onClassFound: (IrClass) -> Unit
) : IrVisitorVoid() {
    override fun visitElement(element: IrElement) {
        if ((element is IrDeclarationContainer) || (element is IrModuleFragment)) {
            element.acceptChildrenVoid(this)
        }
    }

    override fun visitClass(declaration: IrClass) {
        if(declaration.hasAnnotation(annotationId)){
            onClassFound(declaration)
        }
        super.visitClass(declaration)
    }
}