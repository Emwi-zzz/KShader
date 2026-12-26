package dev.emwi.zzz.kshader.core.ir.expression

import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.type.ShaderType
import dev.emwi.zzz.kshader.core.ir.type.VectorType

/** A vector component selection, including scalar one-component selections. */
data class Swizzle(
    val receiver: Expression,
    val components: List<VectorComponent>,
    override val source: SourceLocation? = null,
) : AssignableExpression {
    init {
        require(components.isNotEmpty()) { "A swizzle must contain at least one component" }
        require(components.size <= 4) { "A swizzle cannot contain more than four components" }
    }

    override val type: ShaderType
        get() {
            val vectorType = receiver.type as? VectorType
                ?: error("Swizzle receiver must be a vector, got ${receiver.type}")
            require(components.all { it.index < vectorType.size }) {
                "Swizzle component is outside the receiver's dimensions"
            }
            return if (components.size == 1) {
                vectorType.componentType
            } else {
                VectorType(vectorType.componentType, components.size)
            }
        }
}

enum class VectorComponent(val index: Int) {
    X(0),
    Y(1),
    Z(2),
    W(3),
}
