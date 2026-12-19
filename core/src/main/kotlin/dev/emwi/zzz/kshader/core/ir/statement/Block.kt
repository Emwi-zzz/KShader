package dev.emwi.zzz.kshader.core.ir.statement

import dev.emwi.zzz.kshader.core.ir.SourceLocation

data class Block(
    val statements: List<Statement>,
    override val source: SourceLocation? = null,
) : Statement, ElseBranch {
    constructor(vararg statements: Statement) : this(statements.toList())

    companion object {
        val Empty = Block(emptyList())
    }
}
