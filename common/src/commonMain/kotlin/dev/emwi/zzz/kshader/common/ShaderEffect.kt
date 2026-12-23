package dev.emwi.zzz.kshader.common

sealed interface ShaderUniformValue {
    data class BoolValue(val value: Boolean) : ShaderUniformValue
    data class IntValue(val value: Int) : ShaderUniformValue
    data class FloatValue(val value: Double) : ShaderUniformValue
    data class HalfValue(val value: Float) : ShaderUniformValue
    data class FloatVecValue(val values: FloatArray) : ShaderUniformValue {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is FloatVecValue) return false
            return values.contentEquals(other.values)
        }

        override fun hashCode(): Int = values.contentHashCode()
    }
    data class IntVecValue(val values: IntArray) : ShaderUniformValue {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is IntVecValue) return false
            return values.contentEquals(other.values)
        }

        override fun hashCode(): Int = values.contentHashCode()
    }
    data class ChildShaderValue(val effect: ShaderEffect) : ShaderUniformValue
}

data class ShaderUniform(
    val name: String,
    val value: ShaderUniformValue,
)

class ShaderEffect(
    val compiledShader: CompiledShader,
    val uniforms: List<ShaderUniform> = emptyList(),
) {
    val shaderCode: String get() = compiledShader.shaderCode
}
