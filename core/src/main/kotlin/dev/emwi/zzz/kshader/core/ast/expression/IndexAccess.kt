package dev.emwi.zzz.kshader.core.ast.expression

data class IndexAccess(val expression: dev.emwi.zzz.kshader.core.ast.expression.Expression, val index: dev.emwi.zzz.kshader.core.ast.expression.Expression) :
    dev.emwi.zzz.kshader.core.ast.expression.Expression
