package dev.emwi.zzz.kshader.core.ast.expression

data class FieldAccess(val expression: dev.emwi.zzz.kshader.core.ast.expression.Expression, val field: String) :
    dev.emwi.zzz.kshader.core.ast.expression.Expression
