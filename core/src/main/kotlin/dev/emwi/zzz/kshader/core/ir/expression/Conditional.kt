package dev.emwi.zzz.kshader.core.ir.expression

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.type.ShaderType

data class Conditional(
    val condition: Expression,
    val whenTrue: Expression,
    val whenFalse: Expression,
    override val type: ShaderType,
    override val source: SourceLocation? = null,
) : Expression
