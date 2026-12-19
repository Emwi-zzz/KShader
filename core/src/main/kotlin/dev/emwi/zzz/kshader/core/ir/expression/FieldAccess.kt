package dev.emwi.zzz.kshader.core.ir.expression

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.symbol.StructFieldSymbol
import dev.emwi.zzz.kshader.core.ir.type.ShaderType

/** Reserved for resolved struct-field access; vector components use Swizzle. */
data class FieldAccess(
    val receiver: Expression,
    val field: StructFieldSymbol,
    override val source: SourceLocation? = null,
) : AssignableExpression {
    override val type: ShaderType get() = this.field.type
}
