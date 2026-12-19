package dev.emwi.zzz.kshader.core.ir.expression

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.type.ScalarType

sealed interface Constant : Expression {
    val value: Any
    override val type: ScalarType
}

data class BoolConstant(
    override val value: Boolean,
    override val source: SourceLocation? = null,
) : Constant {
    override val type: ScalarType get() = ScalarType.BOOL
}

data class IntConstant(
    override val value: Int,
    override val source: SourceLocation? = null,
) : Constant {
    override val type: ScalarType get() = ScalarType.INT
}

data class FloatConstant(
    override val value: Float,
    override val source: SourceLocation? = null,
) : Constant {
    override val type: ScalarType get() = ScalarType.FLOAT
}

data class HalfConstant(
    override val value: Float,
    override val source: SourceLocation? = null,
) : Constant {
    override val type: ScalarType get() = ScalarType.HALF
}
