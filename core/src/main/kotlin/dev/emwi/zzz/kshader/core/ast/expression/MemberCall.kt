package dev.emwi.zzz.kshader.core.ast.expression

internal data class MemberCall(
    val receiver: Expression,
    val methodName: String,
    val arguments: List<Expression>
) : Expression
