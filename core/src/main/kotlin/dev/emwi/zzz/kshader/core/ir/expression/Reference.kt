package dev.emwi.zzz.kshader.core.ir.expression

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.symbol.ValueSymbol
import dev.emwi.zzz.kshader.core.ir.type.ShaderType

/** A resolved value reference; name lookup has already been completed. */
data class Reference(
    val symbol: ValueSymbol,
    override val source: SourceLocation? = null,
) : AssignableExpression {
    override val type: ShaderType get() = symbol.type
}
