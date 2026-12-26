package dev.emwi.zzz.kshader.core.ir.expression

import dev.emwi.zzz.kshader.core.ir.IrNode
import dev.emwi.zzz.kshader.core.ir.type.ShaderType

/** Every expression has a resolved semantic type. */
sealed interface Expression : IrNode {
    val type: ShaderType
}

/**
 * A syntactically assignable expression. Semantic validation must still reject
 * immutable roots, duplicated swizzle components, and other invalid l-values.
 */
sealed interface AssignableExpression : Expression
