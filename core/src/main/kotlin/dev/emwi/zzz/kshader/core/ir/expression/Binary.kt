package dev.emwi.zzz.kshader.core.ir.expression

import dev.emwi.zzz.kshader.core.ir.BinaryOperator
import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.type.ShaderType

data class Binary(
    val left: Expression,
    val operator: BinaryOperator,
    val right: Expression,
    override val type: ShaderType,
    override val source: SourceLocation? = null,
) : Expression
