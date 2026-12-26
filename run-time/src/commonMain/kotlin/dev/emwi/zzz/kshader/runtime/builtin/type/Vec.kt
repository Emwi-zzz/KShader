package dev.emwi.zzz.kshader.runtime.builtin.type

import dev.emwi.zzz.kshader.common.annotation.IntrinsicType
import dev.emwi.zzz.kshader.common.annotation.ShaderIntrinsicType
import dev.emwi.zzz.kshader.common.annotation.ShaderOperator
import dev.emwi.zzz.kshader.common.annotation.ShaderOperatorKind
import dev.emwi.zzz.kshader.common.annotation.ShaderSwizzle

interface Vec2<T>
interface Vec3<T> : Vec2<T>
interface Vec4<T> : Vec3<T>

// Single-component swizzles (xyzw, rgba, stpq)
@ShaderSwizzle("x")
var <T> Vec2<T>.x: T
    get() = error("Shader intrinsic")
    set(value) = error("Shader intrinsic")

@ShaderSwizzle("y")
var <T> Vec2<T>.y: T
    get() = error("Shader intrinsic")
    set(value) = error("Shader intrinsic")

@ShaderSwizzle("z")
var <T> Vec3<T>.z: T
    get() = error("Shader intrinsic")
    set(value) = error("Shader intrinsic")

@ShaderSwizzle("w")
var <T> Vec4<T>.w: T
    get() = error("Shader intrinsic")
    set(value) = error("Shader intrinsic")

@ShaderSwizzle("r")
var <T> Vec2<T>.r: T
    get() = error("Shader intrinsic")
    set(value) = error("Shader intrinsic")

@ShaderSwizzle("g")
var <T> Vec2<T>.g: T
    get() = error("Shader intrinsic")
    set(value) = error("Shader intrinsic")

@ShaderSwizzle("b")
var <T> Vec3<T>.b: T
    get() = error("Shader intrinsic")
    set(value) = error("Shader intrinsic")

@ShaderSwizzle("a")
var <T> Vec4<T>.a: T
    get() = error("Shader intrinsic")
    set(value) = error("Shader intrinsic")

@ShaderSwizzle("s")
var <T> Vec2<T>.s: T
    get() = error("Shader intrinsic")
    set(value) = error("Shader intrinsic")

@ShaderSwizzle("t")
var <T> Vec2<T>.t: T
    get() = error("Shader intrinsic")
    set(value) = error("Shader intrinsic")

@ShaderSwizzle("p")
var <T> Vec3<T>.p: T
    get() = error("Shader intrinsic")
    set(value) = error("Shader intrinsic")

@ShaderSwizzle("q")
var <T> Vec4<T>.q: T
    get() = error("Shader intrinsic")
    set(value) = error("Shader intrinsic")

// --- Boolean vectors ---

@ShaderIntrinsicType(IntrinsicType.BOOL2)
class Bool2(x: Boolean, y: Boolean) : Vec2<Boolean> {
    constructor(v: Boolean) : this(v, v)

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(index: Int): Boolean = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.SET)
    operator fun set(index: Int, value: Boolean): Unit = error("Shader intrinsic")
}

@ShaderIntrinsicType(IntrinsicType.BOOL3)
class Bool3(x: Boolean, y: Boolean, z: Boolean) : Vec3<Boolean> {
    constructor(v: Boolean) : this(v, v, v)
    constructor(xy: Bool2, z: Boolean) : this(xy.x, xy.y, z)
    constructor(x: Boolean, yz: Bool2) : this(x, yz.x, yz.y)

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(index: Int): Boolean = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.SET)
    operator fun set(index: Int, value: Boolean): Unit = error("Shader intrinsic")
}

@ShaderIntrinsicType(IntrinsicType.BOOL4)
class Bool4(x: Boolean, y: Boolean, z: Boolean, w: Boolean) : Vec4<Boolean> {
    constructor(v: Boolean) : this(v, v, v, v)
    constructor(xy: Bool2, z: Boolean, w: Boolean) : this(xy.x, xy.y, z, w)
    constructor(x: Boolean, yz: Bool2, w: Boolean) : this(x, yz.x, yz.y, w)
    constructor(x: Boolean, y: Boolean, zw: Bool2) : this(x, y, zw.x, zw.y)
    constructor(xy: Bool2, zw: Bool2) : this(xy.x, xy.y, zw.x, zw.y)
    constructor(xyz: Bool3, w: Boolean) : this(xyz.x, xyz.y, xyz.z, w)
    constructor(x: Boolean, yzw: Bool3) : this(x, yzw.x, yzw.y, yzw.z)

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(index: Int): Boolean = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.SET)
    operator fun set(index: Int, value: Boolean): Unit = error("Shader intrinsic")
}

// --- Int vectors ---

@ShaderIntrinsicType(IntrinsicType.INT2)
class Int2(private val c0: Int, private val c1: Int) : Vec2<Int> {
    constructor(v: Int) : this(v, v)

    fun toIntArray(): IntArray = intArrayOf(c0, c1)

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun unaryPlus(): Int2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun unaryMinus(): Int2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(other: Int2): Int2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(scalar: Int): Int2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(other: Int2): Int2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(scalar: Int): Int2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(other: Int2): Int2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(scalar: Int): Int2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(other: Int2): Int2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(scalar: Int): Int2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.REM)
    operator fun rem(other: Int2): Int2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.REM)
    operator fun rem(scalar: Int): Int2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(index: Int): Int = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.SET)
    operator fun set(index: Int, value: Int): Unit = error("Shader intrinsic")
}

@ShaderIntrinsicType(IntrinsicType.INT3)
class Int3(private val c0: Int, private val c1: Int, private val c2: Int) : Vec3<Int> {
    constructor(v: Int) : this(v, v, v)
    constructor(xy: Int2, z: Int) : this(xy.x, xy.y, z)
    constructor(x: Int, yz: Int2) : this(x, yz.x, yz.y)

    fun toIntArray(): IntArray = intArrayOf(c0, c1, c2)

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun unaryPlus(): Int3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun unaryMinus(): Int3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(other: Int3): Int3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(scalar: Int): Int3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(other: Int3): Int3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(scalar: Int): Int3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(other: Int3): Int3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(scalar: Int): Int3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(other: Int3): Int3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(scalar: Int): Int3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.REM)
    operator fun rem(other: Int3): Int3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.REM)
    operator fun rem(scalar: Int): Int3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(index: Int): Int = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.SET)
    operator fun set(index: Int, value: Int): Unit = error("Shader intrinsic")
}

@ShaderIntrinsicType(IntrinsicType.INT4)
class Int4(private val c0: Int, private val c1: Int, private val c2: Int, private val c3: Int) : Vec4<Int> {
    constructor(v: Int) : this(v, v, v, v)
    constructor(xy: Int2, z: Int, w: Int) : this(xy.x, xy.y, z, w)
    constructor(x: Int, yz: Int2, w: Int) : this(x, yz.x, yz.y, w)
    constructor(x: Int, y: Int, zw: Int2) : this(x, y, zw.x, zw.y)
    constructor(xy: Int2, zw: Int2) : this(xy.x, xy.y, zw.x, zw.y)
    constructor(xyz: Int3, w: Int) : this(xyz.x, xyz.y, xyz.z, w)
    constructor(x: Int, yzw: Int3) : this(x, yzw.x, yzw.y, yzw.z)

    fun toIntArray(): IntArray = intArrayOf(c0, c1, c2, c3)

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun unaryPlus(): Int4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun unaryMinus(): Int4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(other: Int4): Int4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(scalar: Int): Int4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(other: Int4): Int4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(scalar: Int): Int4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(other: Int4): Int4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(scalar: Int): Int4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(other: Int4): Int4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(scalar: Int): Int4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.REM)
    operator fun rem(other: Int4): Int4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.REM)
    operator fun rem(scalar: Int): Int4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(index: Int): Int = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.SET)
    operator fun set(index: Int, value: Int): Unit = error("Shader intrinsic")
}

// --- Float vectors (SkSL float == Kotlin Double) ---

@ShaderIntrinsicType(IntrinsicType.FLOAT2)
class Float2(private val c0: Double, private val c1: Double) : Vec2<Double> {
    constructor(v: Double) : this(v, v)

    fun toFloatArray(): FloatArray = floatArrayOf(c0.toFloat(), c1.toFloat())

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun unaryPlus(): Float2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun unaryMinus(): Float2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(other: Float2): Float2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(scalar: Double): Float2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(other: Float2): Float2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(scalar: Double): Float2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(other: Float2): Float2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(scalar: Double): Float2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(other: Float2): Float2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(scalar: Double): Float2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(index: Int): Double = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.SET)
    operator fun set(index: Int, value: Double): Unit = error("Shader intrinsic")
}

@ShaderIntrinsicType(IntrinsicType.FLOAT3)
class Float3(private val c0: Double, private val c1: Double, private val c2: Double) : Vec3<Double> {
    constructor(v: Double) : this(v, v, v)
    constructor(xy: Float2, z: Double) : this(xy.x, xy.y, z)
    constructor(x: Double, yz: Float2) : this(x, yz.x, yz.y)

    fun toFloatArray(): FloatArray = floatArrayOf(c0.toFloat(), c1.toFloat(), c2.toFloat())

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun unaryPlus(): Float3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun unaryMinus(): Float3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(other: Float3): Float3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(scalar: Double): Float3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(other: Float3): Float3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(scalar: Double): Float3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(other: Float3): Float3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(scalar: Double): Float3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(other: Float3): Float3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(scalar: Double): Float3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(index: Int): Double = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.SET)
    operator fun set(index: Int, value: Double): Unit = error("Shader intrinsic")
}

@ShaderIntrinsicType(IntrinsicType.FLOAT4)
class Float4(private val c0: Double, private val c1: Double, private val c2: Double, private val c3: Double) : Vec4<Double> {
    constructor(v: Double) : this(v, v, v, v)
    constructor(xy: Float2, z: Double, w: Double) : this(xy.x, xy.y, z, w)
    constructor(x: Double, yz: Float2, w: Double) : this(x, yz.x, yz.y, w)
    constructor(x: Double, y: Double, zw: Float2) : this(x, y, zw.x, zw.y)
    constructor(xy: Float2, zw: Float2) : this(xy.x, xy.y, zw.x, zw.y)
    constructor(xyz: Float3, w: Double) : this(xyz.x, xyz.y, xyz.z, w)
    constructor(x: Double, yzw: Float3) : this(x, yzw.x, yzw.y, yzw.z)

    fun toFloatArray(): FloatArray = floatArrayOf(c0.toFloat(), c1.toFloat(), c2.toFloat(), c3.toFloat())

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun unaryPlus(): Float4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun unaryMinus(): Float4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(other: Float4): Float4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(scalar: Double): Float4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(other: Float4): Float4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(scalar: Double): Float4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(other: Float4): Float4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(scalar: Double): Float4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(other: Float4): Float4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(scalar: Double): Float4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(index: Int): Double = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.SET)
    operator fun set(index: Int, value: Double): Unit = error("Shader intrinsic")
}

// --- Half vectors (SkSL half == Kotlin Float) ---

@ShaderIntrinsicType(IntrinsicType.HALF2)
class Half2(private val c0: Float, private val c1: Float) : Vec2<Float> {
    constructor(v: Float) : this(v, v)

    fun toFloatArray(): FloatArray = floatArrayOf(c0, c1)

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun unaryPlus(): Half2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun unaryMinus(): Half2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(other: Half2): Half2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(scalar: Float): Half2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(other: Half2): Half2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(scalar: Float): Half2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(other: Half2): Half2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(scalar: Float): Half2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(other: Half2): Half2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(scalar: Float): Half2 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(index: Int): Float = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.SET)
    operator fun set(index: Int, value: Float): Unit = error("Shader intrinsic")
}

@ShaderIntrinsicType(IntrinsicType.HALF3)
class Half3(private val c0: Float, private val c1: Float, private val c2: Float) : Vec3<Float> {
    constructor(v: Float) : this(v, v, v)
    constructor(xy: Half2, z: Float) : this(xy.x, xy.y, z)
    constructor(x: Float, yz: Half2) : this(x, yz.x, yz.y)

    fun toFloatArray(): FloatArray = floatArrayOf(c0, c1, c2)

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun unaryPlus(): Half3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun unaryMinus(): Half3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(other: Half3): Half3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(scalar: Float): Half3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(other: Half3): Half3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(scalar: Float): Half3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(other: Half3): Half3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(scalar: Float): Half3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(other: Half3): Half3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(scalar: Float): Half3 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(index: Int): Float = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.SET)
    operator fun set(index: Int, value: Float): Unit = error("Shader intrinsic")
}

@ShaderIntrinsicType(IntrinsicType.HALF4)
class Half4(private val c0: Float, private val c1: Float, private val c2: Float, private val c3: Float) : Vec4<Float> {
    constructor(v: Float) : this(v, v, v, v)
    constructor(xy: Half2, z: Float, w: Float) : this(xy.x, xy.y, z, w)
    constructor(x: Float, yz: Half2, w: Float) : this(x, yz.x, yz.y, w)
    constructor(x: Float, y: Float, zw: Half2) : this(x, y, zw.x, zw.y)
    constructor(xy: Half2, zw: Half2) : this(xy.x, xy.y, zw.x, zw.y)
    constructor(xyz: Half3, w: Float) : this(xyz.x, xyz.y, xyz.z, w)
    constructor(x: Float, yzw: Half3) : this(x, yzw.x, yzw.y, yzw.z)

    fun toFloatArray(): FloatArray = floatArrayOf(c0, c1, c2, c3)

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun unaryPlus(): Half4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun unaryMinus(): Half4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(other: Half4): Half4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.PLUS)
    operator fun plus(scalar: Float): Half4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(other: Half4): Half4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.MINUS)
    operator fun minus(scalar: Float): Half4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(other: Half4): Half4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.TIMES)
    operator fun times(scalar: Float): Half4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(other: Half4): Half4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.DIV)
    operator fun div(scalar: Float): Half4 = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.GET)
    operator fun get(index: Int): Float = error("Shader intrinsic")

    @ShaderOperator(ShaderOperatorKind.SET)
    operator fun set(index: Int, value: Float): Unit = error("Shader intrinsic")
}

// --- Scalar-vector reversed operators ---

@ShaderOperator(ShaderOperatorKind.PLUS)
operator fun Int.plus(v: Int2): Int2 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.MINUS)
operator fun Int.minus(v: Int2): Int2 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.TIMES)
operator fun Int.times(v: Int2): Int2 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.DIV)
operator fun Int.div(v: Int2): Int2 = error("Shader intrinsic")

@ShaderOperator(ShaderOperatorKind.PLUS)
operator fun Int.plus(v: Int3): Int3 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.MINUS)
operator fun Int.minus(v: Int3): Int3 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.TIMES)
operator fun Int.times(v: Int3): Int3 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.DIV)
operator fun Int.div(v: Int3): Int3 = error("Shader intrinsic")

@ShaderOperator(ShaderOperatorKind.PLUS)
operator fun Int.plus(v: Int4): Int4 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.MINUS)
operator fun Int.minus(v: Int4): Int4 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.TIMES)
operator fun Int.times(v: Int4): Int4 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.DIV)
operator fun Int.div(v: Int4): Int4 = error("Shader intrinsic")

@ShaderOperator(ShaderOperatorKind.PLUS)
operator fun Double.plus(v: Float2): Float2 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.MINUS)
operator fun Double.minus(v: Float2): Float2 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.TIMES)
operator fun Double.times(v: Float2): Float2 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.DIV)
operator fun Double.div(v: Float2): Float2 = error("Shader intrinsic")

@ShaderOperator(ShaderOperatorKind.PLUS)
operator fun Double.plus(v: Float3): Float3 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.MINUS)
operator fun Double.minus(v: Float3): Float3 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.TIMES)
operator fun Double.times(v: Float3): Float3 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.DIV)
operator fun Double.div(v: Float3): Float3 = error("Shader intrinsic")

@ShaderOperator(ShaderOperatorKind.PLUS)
operator fun Double.plus(v: Float4): Float4 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.MINUS)
operator fun Double.minus(v: Float4): Float4 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.TIMES)
operator fun Double.times(v: Float4): Float4 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.DIV)
operator fun Double.div(v: Float4): Float4 = error("Shader intrinsic")

@ShaderOperator(ShaderOperatorKind.PLUS)
operator fun Float.plus(v: Half2): Half2 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.MINUS)
operator fun Float.minus(v: Half2): Half2 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.TIMES)
operator fun Float.times(v: Half2): Half2 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.DIV)
operator fun Float.div(v: Half2): Half2 = error("Shader intrinsic")

@ShaderOperator(ShaderOperatorKind.PLUS)
operator fun Float.plus(v: Half3): Half3 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.MINUS)
operator fun Float.minus(v: Half3): Half3 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.TIMES)
operator fun Float.times(v: Half3): Half3 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.DIV)
operator fun Float.div(v: Half3): Half3 = error("Shader intrinsic")

@ShaderOperator(ShaderOperatorKind.PLUS)
operator fun Float.plus(v: Half4): Half4 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.MINUS)
operator fun Float.minus(v: Half4): Half4 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.TIMES)
operator fun Float.times(v: Half4): Half4 = error("Shader intrinsic")
@ShaderOperator(ShaderOperatorKind.DIV)
operator fun Float.div(v: Half4): Half4 = error("Shader intrinsic")
