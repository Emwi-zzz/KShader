package dev.emwi.zzz.kshader.core.ir.expression

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.UnaryOperator
import dev.emwi.zzz.kshader.core.ir.type.ShaderType

data class Unary(
    val operator: UnaryOperator,
    val operand: Expression,
    override val type: ShaderType = operand.type,
    override val source: SourceLocation? = null,
) : Expression
