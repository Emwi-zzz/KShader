package dev.emwi.zzz.kshader.core.ir.statement

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.expression.Expression

sealed interface ElseBranch : Statement

/** The else branch can be a Block or another If to represent else-if chains. */
data class If(
    val condition: Expression,
    val thenBlock: Block,
    val elseBranch: ElseBranch? = null,
    override val source: SourceLocation? = null,
) : Statement, ElseBranch
