package dev.emwi.zzz.kshader.core.ir.expression

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.symbol.FunctionSymbol
import dev.emwi.zzz.kshader.core.ir.type.ShaderType

/** A call to a resolved user-defined shader function. */
data class FunctionCall(
    val function: FunctionSymbol,
    val arguments: List<Expression>,
    override val source: SourceLocation? = null,
) : Expression {
    override val type: ShaderType get() = function.returnType
}
