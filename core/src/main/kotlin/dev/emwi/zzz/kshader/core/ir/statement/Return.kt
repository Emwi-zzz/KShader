package dev.emwi.zzz.kshader.core.ir.statement

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.expression.Expression

data class Return(
    val value: Expression? = null,
    override val source: SourceLocation? = null,
) : Statement
