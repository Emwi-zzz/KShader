package dev.emwi.zzz.kshader.core.ir.statement

import dev.emwi.zzz.kshader.core.ir.AssignmentOperator
import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.expression.AssignableExpression
import dev.emwi.zzz.kshader.core.ir.expression.Expression

data class Assignment(
    val target: AssignableExpression,
    val operator: AssignmentOperator = AssignmentOperator.ASSIGN,
    val value: Expression,
    override val source: SourceLocation? = null,
) : Statement
