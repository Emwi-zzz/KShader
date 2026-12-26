package dev.emwi.zzz.kshader.core.ir.statement

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.expression.Expression
import dev.emwi.zzz.kshader.core.ir.symbol.LocalSymbol

data class VariableDeclaration(
    val symbol: LocalSymbol,
    val initializer: Expression,
    override val source: SourceLocation? = null,
) : Statement
