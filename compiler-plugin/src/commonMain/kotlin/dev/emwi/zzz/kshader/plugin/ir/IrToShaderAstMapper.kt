package dev.emwi.zzz.kshader.plugin.ir

import dev.emwi.zzz.kshader.core.ast.Block
import org.jetbrains.kotlin.ir.visitors.IrVisitor
import dev.emwi.zzz.kshader.core.ast.Node
import dev.emwi.zzz.kshader.core.ast.statement.Statement
import dev.emwi.zzz.kshader.core.ast.statement.UniformDeclaration
import org.jetbrains.kotlin.ir.IrElement
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrConstructor
import org.jetbrains.kotlin.ir.declarations.IrDeclaration
import org.jetbrains.kotlin.ir.declarations.IrDeclarationBase
import org.jetbrains.kotlin.ir.declarations.IrFunction
import org.jetbrains.kotlin.ir.util.constructors
import org.jetbrains.kotlin.ir.util.primaryConstructor

data object IrToShaderAstMapperContext
fun IrClass.toShaderAst(): Block {
    return Block()
}

class IrToShaderAstMapper : IrVisitor<Node, IrToShaderAstMapperContext>(){
    override fun visitElement(
        element: IrElement,
        data: Unit
    ): Node {
        return when (element) {
            is IrClass -> element.toShaderAst()
            else -> throw IllegalArgumentException("Unsupported element type: ${element::class.simpleName}")
        }

    }

    override fun visitClass(
        declaration: IrClass,
        data: IrToShaderAstMapperContext
    ): Block {
        val list = mutableListOf<Statement>()

        val primaryConstructor = declaration.primaryConstructor
        if (primaryConstructor != null) {
            primaryConstructor.parameters.forEach {
                list.add(UniformDeclaration(name = it.name.asString(), type = it.type.toString()))
            }
        }

        declaration.declarations.forEach {
            list.add(visitDeclaration(it, data))
        }


        return Block(list)
    }

    override fun visitConstructor(
        declaration: IrConstructor,
        data: IrToShaderAstMapperContext
    ): UniformDeclaration {
        return UniformDeclaration(
            name = declaration.name.asString(),
            type = declaration.returnType.toString()
        )
    }
}