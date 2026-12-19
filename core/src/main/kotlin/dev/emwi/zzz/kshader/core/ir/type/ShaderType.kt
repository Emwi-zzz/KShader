package dev.emwi.zzz.kshader.core.ir.type

/** A semantic shader type. Backend-specific spellings do not belong here. */
sealed interface ShaderType

enum class ScalarType(
    val category: ScalarCategory,
) : ShaderType {
    BOOL(ScalarCategory.BOOL),
    INT(ScalarCategory.SIGNED_INTEGER),
    FLOAT(ScalarCategory.FLOATING_POINT),
    HALF(ScalarCategory.FLOATING_POINT),
}

enum class ScalarCategory {
    BOOL,
    SIGNED_INTEGER,
    FLOATING_POINT,
}

data class VectorType(
    val componentType: ScalarType,
    val size: Int,
) : ShaderType {
    init {
        require(size in 2..4) { "Vectors must contain between two and four components" }
    }
}

data class MatrixType(
    val componentType: ScalarType,
    val columns: Int,
    val rows: Int,
) : ShaderType {
    init {
        require(componentType == ScalarType.FLOAT || componentType == ScalarType.HALF) {
            "Matrix components must be floating-point values"
        }
        require(columns in 2..4 && rows in 2..4) {
            "Matrix dimensions must be between two and four"
        }
    }
}

/** An opaque handle to another shader, evaluated with shader.eval(position). */
data object ChildShaderType : ShaderType

/** Valid only as a function return type. */
data object UnitType : ShaderType

val ScalarType.isNumeric: Boolean
    get() = this != ScalarType.BOOL
