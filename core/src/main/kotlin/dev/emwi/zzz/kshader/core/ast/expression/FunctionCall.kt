package dev.emwi.zzz.kshader.core.ast.expression

data class FunctionCall(val identifier: String, val expressions: List<dev.emwi.zzz.kshader.core.ast.expression.Expression>) :
    dev.emwi.zzz.kshader.core.ast.expression.Expression {
    constructor(identifier: String, vararg expressions: dev.emwi.zzz.kshader.core.ast.expression.Expression) : this(identifier, expressions.toList())
}