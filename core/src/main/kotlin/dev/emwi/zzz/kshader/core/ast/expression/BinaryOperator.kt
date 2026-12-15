package dev.emwi.zzz.kshader.core.ast.expression

data class BinaryOperator(val left: dev.emwi.zzz.kshader.core.ast.expression.Expression, val right: dev.emwi.zzz.kshader.core.ast.expression.Expression, val op: String) :
    dev.emwi.zzz.kshader.core.ast.expression.Expression