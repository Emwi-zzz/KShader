package dev.emwi.zzz.kshader.core.ast.statement

import dev.emwi.zzz.kshader.core.ast.Block
import dev.emwi.zzz.kshader.core.ast.expression.Expression

data class While(
    val condition: Expression,
    val body: Block
) : Statement
