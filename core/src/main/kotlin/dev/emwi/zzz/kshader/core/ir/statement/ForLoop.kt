package dev.emwi.zzz.kshader.core.ir.statement

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.expression.Expression

/**
 * A structured loop. The initializer's symbol is also the loop variable.
 * Target validation decides whether its bounds and step are acceptable.
 */
data class ForLoop(
    val initializer: VariableDeclaration,
    val condition: Expression,
    val step: Assignment,
    val body: Block,
    override val source: SourceLocation? = null,
) : Statement
