package dev.emwi.zzz.kshader.core.ast.statement

import dev.emwi.zzz.kshader.core.ast.expression.Expression

data class VarDeclaration(
    val type: String,
    val identifier: String,
    val initializer: Expression
) : Statement