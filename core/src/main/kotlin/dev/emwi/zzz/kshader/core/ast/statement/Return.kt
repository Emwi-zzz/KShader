package dev.emwi.zzz.kshader.core.ast.statement

import dev.emwi.zzz.kshader.core.ast.expression.Expression

data class Return(
    val expression: Expression?
) : Statement