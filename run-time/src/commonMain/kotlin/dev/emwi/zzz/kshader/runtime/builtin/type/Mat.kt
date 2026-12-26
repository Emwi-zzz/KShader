package dev.emwi.zzz.kshader.runtime.builtin.type

import dev.emwi.zzz.kshader.common.annotation.IntrinsicType
import dev.emwi.zzz.kshader.common.annotation.ShaderIntrinsicType
import dev.emwi.zzz.kshader.common.annotation.ShaderOperator
import dev.emwi.zzz.kshader.common.annotation.ShaderOperatorKind

@ShaderIntrinsicType(IntrinsicType.FLOAT2X2)
class Float2x2(c0r0: Double, c0r1: Double, c1r0: Double, c1r1: Double) {
    constructor(diagonal: Double) : this(diagonal, 0.0, 0.0, diagonal)
    constructor(col0: Float2, col1: Float2) : this(col0.x, col0.y, col1.x, col1.y)

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(other: Float2x2): Float2x2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(v: Float2): Float2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(scalar: Double): Float2x2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(column: Int): Float2 = error("Shader intrinsic")
}

@ShaderIntrinsicType(IntrinsicType.FLOAT3X3)
class Float3x3(
    c0r0: Double, c0r1: Double, c0r2: Double,
    c1r0: Double, c1r1: Double, c1r2: Double,
    c2r0: Double, c2r1: Double, c2r2: Double,
) {
    constructor(diagonal: Double) : this(
        diagonal, 0.0, 0.0,
        0.0, diagonal, 0.0,
        0.0, 0.0, diagonal,
    )

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(other: Float3x3): Float3x3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(v: Float3): Float3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(column: Int): Float3 = error("Shader intrinsic")
}

@ShaderIntrinsicType(IntrinsicType.FLOAT4X4)
class Float4x4(
    c0r0: Double, c0r1: Double, c0r2: Double, c0r3: Double,
    c1r0: Double, c1r1: Double, c1r2: Double, c1r3: Double,
    c2r0: Double, c2r1: Double, c2r2: Double, c2r3: Double,
    c3r0: Double, c3r1: Double, c3r2: Double, c3r3: Double,
) {
    constructor(diagonal: Double) : this(
        diagonal, 0.0, 0.0, 0.0,
        0.0, diagonal, 0.0, 0.0,
        0.0, 0.0, diagonal, 0.0,
        0.0, 0.0, 0.0, diagonal,
    )

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(other: Float4x4): Float4x4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(v: Float4): Float4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(column: Int): Float4 = error("Shader intrinsic")
}

@ShaderOperator(ShaderOperatorKind.TIMES)
operator fun Float2.times(mat: Float2x2): Float2 = error("Shader intrinsic")

@ShaderOperator(ShaderOperatorKind.TIMES)
operator fun Float3.times(mat: Float3x3): Float3 = error("Shader intrinsic")

@ShaderOperator(ShaderOperatorKind.TIMES)
operator fun Float4.times(mat: Float4x4): Float4 = error("Shader intrinsic")
