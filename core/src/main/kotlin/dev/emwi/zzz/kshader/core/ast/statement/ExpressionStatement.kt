package dev.emwi.zzz.kshader.core.ast.statement

import dev.emwi.zzz.kshader.core.ast.expression.Expression

data class ExpressionStatement(val expression: Expression) :
    Statement
