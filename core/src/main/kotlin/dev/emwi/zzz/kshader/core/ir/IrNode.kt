package dev.emwi.zzz.kshader.core.ir

/**
 * A node in the target-neutral shader intermediate representation.
 *
 * Source information is diagnostic metadata only. It must not affect semantic
 * equality, validation, or generated code.
 */
interface IrNode {
    val source: SourceLocation? get() = null
}

data class SourceLocation(
    val file: String,
    val line: Int,
    val column: Int,
) {
    init {
        require(line > 0) { "Source line must be positive" }
        require(column > 0) { "Source column must be positive" }
    }
}
