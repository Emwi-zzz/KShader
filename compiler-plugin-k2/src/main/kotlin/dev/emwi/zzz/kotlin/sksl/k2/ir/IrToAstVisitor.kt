package dev.emwi.zzz.kotlin.sksl.k2.ir

import dev.emwi.zzz.kotlin.sksl.k2.ir.utils.toSkslType
import dev.emwi.zzz.kshader.core.ast.Block
import dev.emwi.zzz.kshader.core.ast.statement.Statement
import dev.emwi.zzz.kshader.core.ast.statement.UniformDeclaration
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrConstructor
import org.jetbrains.kotlin.ir.symbols.UnsafeDuringIrConstructionAPI
import org.jetbrains.kotlin.ir.util.constructors

class IrToAstVisitor {
    @OptIn(UnsafeDuringIrConstructionAPI::class)
    fun visit(cl: IrClass) : Block{
        val statements = mutableListOf<Statement>()
        cl.constructors.forEach { it ->
            if(it.isPrimary) {
                visit(it).forEach {
                    statements.add(it)
                }
            }
        }
        return Block(statements)
    }

    private fun visit(con: IrConstructor) : List<UniformDeclaration>{
        val uniforms = mutableListOf<UniformDeclaration>()
        con.parameters.forEach {
            uniforms.add(UniformDeclaration(it.name.toString(), it.type.toSkslType()))
        }
        return uniforms
    }
}