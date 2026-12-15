package dev.emwi.zzz.kshader.core.ast.statement

import dev.emwi.zzz.kshader.core.ast.Block
import dev.emwi.zzz.kshader.core.ast.expression.Expression


data class If(
    val cond: Expression,
    val then: Block,
    var elseBlock: Block? = null
) : Statement