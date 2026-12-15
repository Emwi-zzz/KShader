package dev.emwi.zzz.kshader.core.ast.statement

import dev.emwi.zzz.kshader.core.ast.Block
import dev.emwi.zzz.kshader.core.ast.expression.Expression

data class For(
    val init: Statement,
    val condition: Expression,
    val step: Statement,
    val body: Block
) : Statement
