package dev.emwi.zzz.kshader.core.ir.expression

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.type.ScalarType

/** An explicit scalar conversion inserted or accepted by semantic lowering. */
data class Conversion(
    val value: Expression,
    override val type: ScalarType,
    override val source: SourceLocation? = null,
) : Expression
