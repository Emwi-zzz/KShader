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
fun IrClass.toShaderIr(): Block {
    return Block()
}