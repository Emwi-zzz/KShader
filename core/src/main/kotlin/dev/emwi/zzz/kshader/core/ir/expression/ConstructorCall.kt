package dev.emwi.zzz.kshader.core.ir.expression

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.type.ShaderType

/** Construction of a vector or matrix from explicitly typed arguments. */
data class ConstructorCall(
    override val type: ShaderType,
    val arguments: List<Expression>,
    override val source: SourceLocation? = null,
) : Expression {
    constructor(
        type: ShaderType,
        vararg arguments: Expression,
        source: SourceLocation? = null,
    ) : this(type, arguments.toList(), source)
}
