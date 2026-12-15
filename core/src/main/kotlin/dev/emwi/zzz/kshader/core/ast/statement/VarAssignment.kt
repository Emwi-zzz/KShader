package dev.emwi.zzz.kshader.core.ast.statement

import dev.emwi.zzz.kshader.core.ast.expression.Expression

data class VarAssignment(val identifier: String, val expression: Expression) :
    Statement