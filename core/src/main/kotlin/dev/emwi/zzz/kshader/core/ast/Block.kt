package dev.emwi.zzz.kshader.core.ast

import dev.emwi.zzz.kshader.core.ast.statement.Statement

data class Block(val statements: List<Statement>) : Node {
    constructor(vararg statements: Statement) : this(statements.toMutableList())
}