package dev.emwi.zzz.kshader.core.ast.expression

data class UnaryOperator(val expression: Expression, val op: String, val prefix: Boolean = true) :
    Expression
