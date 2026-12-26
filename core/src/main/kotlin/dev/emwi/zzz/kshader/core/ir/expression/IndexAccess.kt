package dev.emwi.zzz.kshader.core.ir.expression

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.type.MatrixType
import dev.emwi.zzz.kshader.core.ir.type.ShaderType
import dev.emwi.zzz.kshader.core.ir.type.VectorType

/** Vector or matrix indexing. Array indexing will extend the result-type rules. */
data class IndexAccess(
    val receiver: Expression,
    val index: Expression,
    override val source: SourceLocation? = null,
) : AssignableExpression {
    override val type: ShaderType
        get() = when (val receiverType = receiver.type) {
            is VectorType -> receiverType.componentType
            is MatrixType -> VectorType(receiverType.componentType, receiverType.rows)
            else -> error("Index access requires a vector or matrix receiver, got $receiverType")
        }
}
