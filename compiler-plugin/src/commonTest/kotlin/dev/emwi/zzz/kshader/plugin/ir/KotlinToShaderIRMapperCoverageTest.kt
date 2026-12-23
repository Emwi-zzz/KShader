package dev.emwi.zzz.kshader.plugin.ir

import dev.emwi.zzz.kshader.common.Builtin
import dev.emwi.zzz.kshader.common.annotation.InternalKShaderApi
import dev.emwi.zzz.kshader.core.ir.AssignmentOperator
import dev.emwi.zzz.kshader.core.ir.BinaryOperator
import dev.emwi.zzz.kshader.core.ir.UnaryOperator
import dev.emwi.zzz.kshader.core.ir.expression.Binary
import dev.emwi.zzz.kshader.core.ir.expression.BoolConstant
import dev.emwi.zzz.kshader.core.ir.expression.BuiltinCall
import dev.emwi.zzz.kshader.core.ir.expression.Conditional
import dev.emwi.zzz.kshader.core.ir.expression.ConstructorCall
import dev.emwi.zzz.kshader.core.ir.expression.Conversion
import dev.emwi.zzz.kshader.core.ir.expression.FloatConstant
import dev.emwi.zzz.kshader.core.ir.expression.FunctionCall
import dev.emwi.zzz.kshader.core.ir.expression.HalfConstant
import dev.emwi.zzz.kshader.core.ir.expression.IndexAccess
import dev.emwi.zzz.kshader.core.ir.expression.IntConstant
import dev.emwi.zzz.kshader.core.ir.expression.Reference
import dev.emwi.zzz.kshader.core.ir.expression.Swizzle
import dev.emwi.zzz.kshader.core.ir.expression.Unary
import dev.emwi.zzz.kshader.core.ir.expression.VectorComponent
import dev.emwi.zzz.kshader.core.ir.statement.Assignment
import dev.emwi.zzz.kshader.core.ir.statement.Block
import dev.emwi.zzz.kshader.core.ir.statement.ForLoop
import dev.emwi.zzz.kshader.core.ir.statement.If
import dev.emwi.zzz.kshader.core.ir.statement.Return
import dev.emwi.zzz.kshader.core.ir.statement.VariableDeclaration
import dev.emwi.zzz.kshader.core.ir.type.ChildShaderType
import dev.emwi.zzz.kshader.core.ir.type.ScalarType
import dev.emwi.zzz.kshader.core.ir.type.UnitType
import dev.emwi.zzz.kshader.core.ir.type.VectorType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(InternalKShaderApi::class)
class KotlinToShaderIRMapperCoverageTest {

    private fun assertScalarReturn(
        code: String,
        className: String,
        expectedType: ScalarType,
        expectedValue: Any,
    ) {
        val program = compileToShaderIr(code, className)
        assertEquals(expectedType, program.entryFunction.symbol.returnType)
        val ret = assertIs<Return>(program.entryFunction.body.statements.single())
        assertEquals<Any?>(expectedValue, ret.value)
    }

    private fun assertBinaryExpr(
        expr: String,
        paramDecl: String,
        returnType: String,
        expectedOp: BinaryOperator,
        imports: String = "",
    ) {
        val code = """
            $imports
            class S($paramDecl) {
                fun main(): $returnType = $expr
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        val ret = assertIs<Return>(program.entryFunction.body.statements.single())
        assertEquals(expectedOp, assertIs<Binary>(ret.value).operator)
    }

    private fun assertUnaryExpr(
        expr: String,
        paramDecl: String,
        returnType: String,
        expectedOp: UnaryOperator,
        imports: String = "",
    ) {
        val code = """
            $imports
            class S($paramDecl) {
                fun main(): $returnType = $expr
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        val ret = assertIs<Return>(program.entryFunction.body.statements.single())
        assertEquals(expectedOp, assertIs<Unary>(ret.value).operator)
    }

    private fun assertBuiltinCall(
        callExpr: String,
        fnImport: String,
        paramDecl: String,
        returnType: String,
        expectedBuiltin: Builtin,
        extraImports: String = "",
    ) {
        val code = """
            import dev.emwi.zzz.kshader.runtime.builtin.function.$fnImport
            $extraImports
            class S($paramDecl) {
                fun main(): $returnType = $callExpr
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        val ret = assertIs<Return>(program.entryFunction.body.statements.single())
        assertEquals(expectedBuiltin, assertIs<BuiltinCall>(ret.value).builtin)
    }

    private fun assertSwizzle(
        vecType: String,
        mask: String,
        expectedComponents: List<VectorComponent>,
        expectedSize: Int,
        expectedScalar: ScalarType = ScalarType.FLOAT,
    ) {
        val returnType = when (expectedSize) {
            1 -> when (expectedScalar) {
                ScalarType.FLOAT -> "Double"
                ScalarType.HALF -> "Float"
                ScalarType.INT -> "Int"
                ScalarType.BOOL -> "Boolean"
            }
            else -> "${vecType.dropLast(1)}$expectedSize"
        }
        val returnTypeImport = if (expectedSize > 1 && returnType != vecType) {
            "import dev.emwi.zzz.kshader.runtime.builtin.type.$returnType"
        } else {
            ""
        }
        val code = """
            import dev.emwi.zzz.kshader.runtime.builtin.type.$vecType
            import dev.emwi.zzz.kshader.runtime.builtin.type.$mask
            $returnTypeImport
            class S(val v: $vecType) {
                fun main(): $returnType = v.$mask
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        val ret = assertIs<Return>(program.entryFunction.body.statements.single())
        val swizzle = assertIs<Swizzle>(ret.value)
        assertEquals(expectedComponents, swizzle.components)
        val expectedType = if (expectedSize == 1) expectedScalar else VectorType(expectedScalar, expectedSize)
        assertEquals(expectedType, swizzle.type)
    }

    private fun assertVecCtor(
        vecType: String,
        args: String,
        expectedType: VectorType,
        expectedArgCount: Int,
        extraImports: String = "",
    ) {
        val code = """
            import dev.emwi.zzz.kshader.runtime.builtin.type.$vecType
            $extraImports
            class S {
                fun main(): $vecType = $vecType($args)
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        val ret = assertIs<Return>(program.entryFunction.body.statements.single())
        val ctor = assertIs<ConstructorCall>(ret.value)
        assertEquals(expectedType, ctor.type)
        assertEquals(expectedArgCount, ctor.arguments.size)
    }

    // =========================================================================
    // 1. Scalar constants (8 tests)
    // =========================================================================

    @Test fun `bool constant true`() = assertScalarReturn("class S { fun main(): Boolean = true }", "S", ScalarType.BOOL, BoolConstant(true))
    @Test fun `bool constant false`() = assertScalarReturn("class S { fun main(): Boolean = false }", "S", ScalarType.BOOL, BoolConstant(false))
    @Test fun `int constant zero`() = assertScalarReturn("class S { fun main(): Int = 0 }", "S", ScalarType.INT, IntConstant(0))
    @Test fun `int constant positive`() = assertScalarReturn("class S { fun main(): Int = 123 }", "S", ScalarType.INT, IntConstant(123))
    @Test fun `double constant zero`() = assertScalarReturn("class S { fun main(): Double = 0.0 }", "S", ScalarType.FLOAT, FloatConstant(0.0f))
    @Test fun `double constant positive`() = assertScalarReturn("class S { fun main(): Double = 2.5 }", "S", ScalarType.FLOAT, FloatConstant(2.5f))
    @Test fun `float constant zero`() = assertScalarReturn("class S { fun main(): Float = 0.0f }", "S", ScalarType.HALF, HalfConstant(0.0f))
    @Test fun `float constant positive`() = assertScalarReturn("class S { fun main(): Float = 0.75f }", "S", ScalarType.HALF, HalfConstant(0.75f))

    // =========================================================================
    // 2. Unit return & inputs (4 tests)
    // =========================================================================

    @Test
    fun `unit entry point function`() {
        val code = "class S { fun main() { val x = 1 } }"
        val program = compileToShaderIr(code, "S")
        assertEquals(UnitType, program.entryFunction.symbol.returnType)
    }

    @Test
    fun `child shader input type`() {
        val code = """
            import dev.emwi.zzz.kshader.runtime.builtin.type.ChildShader
            class S(val child: ChildShader) { fun main() {} }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        assertEquals(ChildShaderType, program.inputs.single().symbol.type)
    }

    @Test
    fun `global constants of all scalar types`() {
        val code = """
            class S {
                val b: Boolean = true
                val i: Int = 7
                val d: Double = 3.0
                val f: Float = 1.5f
                var skip: Int = 9
                fun main(): Int = i
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        assertEquals(listOf("b", "i", "d", "f"), program.constants.map { it.symbol.name })
        assertEquals(ScalarType.BOOL, program.constants[0].symbol.type)
        assertEquals(ScalarType.INT, program.constants[1].symbol.type)
        assertEquals(ScalarType.FLOAT, program.constants[2].symbol.type)
        assertEquals(ScalarType.HALF, program.constants[3].symbol.type)
    }

    @Test
    fun `explicit this reference to uniform property`() {
        val code = "class S(val time: Double) { fun main(): Double = this.time }"
        val program = compileToShaderIr(code, "S")
        val ret = assertIs<Return>(program.entryFunction.body.statements.single())
        assertEquals(program.inputs.single().symbol, assertIs<Reference>(ret.value).symbol)
    }

    // =========================================================================
    // 3. Primitive Int / Double / Float / Boolean operators (36 tests)
    // =========================================================================

    @Test fun `int add`() = assertBinaryExpr("a + b", "val a: Int, val b: Int", "Int", BinaryOperator.ADD)
    @Test fun `int sub`() = assertBinaryExpr("a - b", "val a: Int, val b: Int", "Int", BinaryOperator.SUBTRACT)
    @Test fun `int mul`() = assertBinaryExpr("a * b", "val a: Int, val b: Int", "Int", BinaryOperator.MULTIPLY)
    @Test fun `int div`() = assertBinaryExpr("a / b", "val a: Int, val b: Int", "Int", BinaryOperator.DIVIDE)
    @Test fun `int rem`() = assertBinaryExpr("a % b", "val a: Int, val b: Int", "Int", BinaryOperator.REMAINDER)
    @Test fun `int unary plus`() = assertUnaryExpr("+a", "val a: Int", "Int", UnaryOperator.PLUS)
    @Test fun `int unary minus`() = assertUnaryExpr("-a", "val a: Int", "Int", UnaryOperator.NEGATE)
    @Test fun `int lt`() = assertBinaryExpr("a < b", "val a: Int, val b: Int", "Boolean", BinaryOperator.LESS)
    @Test fun `int lte`() = assertBinaryExpr("a <= b", "val a: Int, val b: Int", "Boolean", BinaryOperator.LESS_EQUAL)
    @Test fun `int gt`() = assertBinaryExpr("a > b", "val a: Int, val b: Int", "Boolean", BinaryOperator.GREATER)
    @Test fun `int gte`() = assertBinaryExpr("a >= b", "val a: Int, val b: Int", "Boolean", BinaryOperator.GREATER_EQUAL)
    @Test fun `int eq`() = assertBinaryExpr("a == b", "val a: Int, val b: Int", "Boolean", BinaryOperator.EQUAL)

    @Test fun `double add`() = assertBinaryExpr("a + b", "val a: Double, val b: Double", "Double", BinaryOperator.ADD)
    @Test fun `double sub`() = assertBinaryExpr("a - b", "val a: Double, val b: Double", "Double", BinaryOperator.SUBTRACT)
    @Test fun `double mul`() = assertBinaryExpr("a * b", "val a: Double, val b: Double", "Double", BinaryOperator.MULTIPLY)
    @Test fun `double div`() = assertBinaryExpr("a / b", "val a: Double, val b: Double", "Double", BinaryOperator.DIVIDE)
    @Test fun `double rem`() = assertBinaryExpr("a % b", "val a: Double, val b: Double", "Double", BinaryOperator.REMAINDER)
    @Test fun `double unary plus`() = assertUnaryExpr("+a", "val a: Double", "Double", UnaryOperator.PLUS)
    @Test fun `double unary minus`() = assertUnaryExpr("-a", "val a: Double", "Double", UnaryOperator.NEGATE)
    @Test fun `double lt`() = assertBinaryExpr("a < b", "val a: Double, val b: Double", "Boolean", BinaryOperator.LESS)
    @Test fun `double lte`() = assertBinaryExpr("a <= b", "val a: Double, val b: Double", "Boolean", BinaryOperator.LESS_EQUAL)
    @Test fun `double gt`() = assertBinaryExpr("a > b", "val a: Double, val b: Double", "Boolean", BinaryOperator.GREATER)
    @Test fun `double gte`() = assertBinaryExpr("a >= b", "val a: Double, val b: Double", "Boolean", BinaryOperator.GREATER_EQUAL)

    @Test fun `float add`() = assertBinaryExpr("a + b", "val a: Float, val b: Float", "Float", BinaryOperator.ADD)
    @Test fun `float sub`() = assertBinaryExpr("a - b", "val a: Float, val b: Float", "Float", BinaryOperator.SUBTRACT)
    @Test fun `float mul`() = assertBinaryExpr("a * b", "val a: Float, val b: Float", "Float", BinaryOperator.MULTIPLY)
    @Test fun `float div`() = assertBinaryExpr("a / b", "val a: Float, val b: Float", "Float", BinaryOperator.DIVIDE)
    @Test fun `float rem`() = assertBinaryExpr("a % b", "val a: Float, val b: Float", "Float", BinaryOperator.REMAINDER)
    @Test fun `float unary plus`() = assertUnaryExpr("+a", "val a: Float", "Float", UnaryOperator.PLUS)
    @Test fun `float unary minus`() = assertUnaryExpr("-a", "val a: Float", "Float", UnaryOperator.NEGATE)
    @Test fun `float lt`() = assertBinaryExpr("a < b", "val a: Float, val b: Float", "Boolean", BinaryOperator.LESS)
    @Test fun `float gt`() = assertBinaryExpr("a > b", "val a: Float, val b: Float", "Boolean", BinaryOperator.GREATER)

    @Test fun `boolean not`() = assertUnaryExpr("!a", "val a: Boolean", "Boolean", UnaryOperator.NOT)
    @Test fun `boolean and`() = assertBinaryExpr("a && b", "val a: Boolean, val b: Boolean", "Boolean", BinaryOperator.AND)
    @Test fun `boolean or`() = assertBinaryExpr("a || b", "val a: Boolean, val b: Boolean", "Boolean", BinaryOperator.OR)
    @Test fun `boolean eq`() = assertBinaryExpr("a == b", "val a: Boolean, val b: Boolean", "Boolean", BinaryOperator.EQUAL)

    // =========================================================================
    // 4. Scalar conversions (6 tests)
    // =========================================================================

    @Test fun `int to double`() { val p = compileToShaderIr("class S(val x: Int) { fun main(): Double = x.toDouble() }", "S"); assertEquals(ScalarType.FLOAT, assertIs<Conversion>(assertIs<Return>(p.entryFunction.body.statements.single()).value).type) }
    @Test fun `int to float`() { val p = compileToShaderIr("class S(val x: Int) { fun main(): Float = x.toFloat() }", "S"); assertEquals(ScalarType.HALF, assertIs<Conversion>(assertIs<Return>(p.entryFunction.body.statements.single()).value).type) }
    @Test fun `double to int`() { val p = compileToShaderIr("class S(val x: Double) { fun main(): Int = x.toInt() }", "S"); assertEquals(ScalarType.INT, assertIs<Conversion>(assertIs<Return>(p.entryFunction.body.statements.single()).value).type) }
    @Test fun `double to float`() { val p = compileToShaderIr("class S(val x: Double) { fun main(): Float = x.toFloat() }", "S"); assertEquals(ScalarType.HALF, assertIs<Conversion>(assertIs<Return>(p.entryFunction.body.statements.single()).value).type) }
    @Test fun `float to int`() { val p = compileToShaderIr("class S(val x: Float) { fun main(): Int = x.toInt() }", "S"); assertEquals(ScalarType.INT, assertIs<Conversion>(assertIs<Return>(p.entryFunction.body.statements.single()).value).type) }
    @Test fun `float to double`() { val p = compileToShaderIr("class S(val x: Float) { fun main(): Double = x.toDouble() }", "S"); assertEquals(ScalarType.FLOAT, assertIs<Conversion>(assertIs<Return>(p.entryFunction.body.statements.single()).value).type) }

    // =========================================================================
    // 5. Vector constructors (15 tests)
    // =========================================================================

    @Test fun `bool2 splat`() = assertVecCtor("Bool2", "true", VectorType(ScalarType.BOOL, 2), 1)
    @Test fun `bool3 components`() = assertVecCtor("Bool3", "true, false, true", VectorType(ScalarType.BOOL, 3), 3)
    @Test fun `bool4 components`() = assertVecCtor("Bool4", "true, false, true, false", VectorType(ScalarType.BOOL, 4), 4)
    @Test fun `int2 splat`() = assertVecCtor("Int2", "1", VectorType(ScalarType.INT, 2), 1)
    @Test fun `int3 components`() = assertVecCtor("Int3", "1, 2, 3", VectorType(ScalarType.INT, 3), 3)
    @Test fun `int4 components`() = assertVecCtor("Int4", "1, 2, 3, 4", VectorType(ScalarType.INT, 4), 4)
    @Test fun `float2 splat`() = assertVecCtor("Float2", "1.0", VectorType(ScalarType.FLOAT, 2), 1)
    @Test fun `float2 components`() = assertVecCtor("Float2", "1.0, 2.0", VectorType(ScalarType.FLOAT, 2), 2)
    @Test fun `float3 from float2 and scalar`() = assertVecCtor("Float3", "Float2(1.0, 2.0), 3.0", VectorType(ScalarType.FLOAT, 3), 2, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float2")
    @Test fun `float4 from two float2`() = assertVecCtor("Float4", "Float2(1.0), Float2(2.0)", VectorType(ScalarType.FLOAT, 4), 2, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float2")
    @Test fun `float4 from float3 and scalar`() = assertVecCtor("Float4", "Float3(1.0), 2.0", VectorType(ScalarType.FLOAT, 4), 2, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float3")
    @Test fun `half2 splat`() = assertVecCtor("Half2", "1.0f", VectorType(ScalarType.HALF, 2), 1)
    @Test fun `half2 components`() = assertVecCtor("Half2", "1.0f, 0.5f", VectorType(ScalarType.HALF, 2), 2)
    @Test fun `half3 components`() = assertVecCtor("Half3", "1.0f, 0.5f, 0.0f", VectorType(ScalarType.HALF, 3), 3)
    @Test fun `half4 components`() = assertVecCtor("Half4", "1.0f, 0.5f, 0.0f, 1.0f", VectorType(ScalarType.HALF, 4), 4)

    // =========================================================================
    // 6. Vector operators (member + reversed scalar-vector) (12 tests)
    // =========================================================================

    @Test fun `float2 plus float2`() = assertBinaryExpr("a + b", "val a: Float2, val b: Float2", "Float2", BinaryOperator.ADD, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float2")
    @Test fun `float2 minus float2`() = assertBinaryExpr("a - b", "val a: Float2, val b: Float2", "Float2", BinaryOperator.SUBTRACT, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float2")
    @Test fun `float3 times scalar`() = assertBinaryExpr("a * 2.0", "val a: Float3", "Float3", BinaryOperator.MULTIPLY, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float3")
    @Test fun `scalar times float3`() = assertBinaryExpr("2.0 * a", "val a: Float3", "Float3", BinaryOperator.MULTIPLY, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float3\nimport dev.emwi.zzz.kshader.runtime.builtin.type.times")
    @Test fun `float4 div scalar`() = assertBinaryExpr("a / 2.0", "val a: Float4", "Float4", BinaryOperator.DIVIDE, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float4")
    @Test fun `scalar plus float2`() = assertBinaryExpr("1.0 + a", "val a: Float2", "Float2", BinaryOperator.ADD, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float2\nimport dev.emwi.zzz.kshader.runtime.builtin.type.plus")
    @Test fun `half4 unary minus`() = assertUnaryExpr("-a", "val a: Half4", "Half4", UnaryOperator.NEGATE, "import dev.emwi.zzz.kshader.runtime.builtin.type.Half4")
    @Test fun `half2 unary plus`() = assertUnaryExpr("+a", "val a: Half2", "Half2", UnaryOperator.PLUS, "import dev.emwi.zzz.kshader.runtime.builtin.type.Half2")
    @Test fun `int2 rem int2`() = assertBinaryExpr("a % b", "val a: Int2, val b: Int2", "Int2", BinaryOperator.REMAINDER, "import dev.emwi.zzz.kshader.runtime.builtin.type.Int2")
    @Test fun `int3 scalar mul`() = assertBinaryExpr("3 * a", "val a: Int3", "Int3", BinaryOperator.MULTIPLY, "import dev.emwi.zzz.kshader.runtime.builtin.type.Int3\nimport dev.emwi.zzz.kshader.runtime.builtin.type.times")
    @Test fun `half3 scalar div`() = assertBinaryExpr("2.0f / a", "val a: Half3", "Half3", BinaryOperator.DIVIDE, "import dev.emwi.zzz.kshader.runtime.builtin.type.Half3\nimport dev.emwi.zzz.kshader.runtime.builtin.type.div")

    @Test
    fun `vector index get and set`() {
        val code = """
            import dev.emwi.zzz.kshader.runtime.builtin.type.Float3
            class S(val v: Float3) {
                fun main(): Double {
                    v[1] = 4.0
                    return v[1]
                }
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        val stmts = program.entryFunction.body.statements
        val assign = assertIs<Assignment>(stmts[0])
        assertEquals(AssignmentOperator.ASSIGN, assign.operator)
        assertIs<IndexAccess>(assign.target)
        assertIs<IndexAccess>(assertIs<Return>(stmts[1]).value)
    }

    // =========================================================================
    // 7. Swizzles across xyzw, rgba, stpq (18 tests)
    // =========================================================================

    @Test fun `swizzle x`() = assertSwizzle("Float4", "x", listOf(VectorComponent.X), 1)
    @Test fun `swizzle y`() = assertSwizzle("Float4", "y", listOf(VectorComponent.Y), 1)
    @Test fun `swizzle z`() = assertSwizzle("Float4", "z", listOf(VectorComponent.Z), 1)
    @Test fun `swizzle w`() = assertSwizzle("Float4", "w", listOf(VectorComponent.W), 1)
    @Test fun `swizzle r`() = assertSwizzle("Half4", "r", listOf(VectorComponent.X), 1, ScalarType.HALF)
    @Test fun `swizzle g`() = assertSwizzle("Half4", "g", listOf(VectorComponent.Y), 1, ScalarType.HALF)
    @Test fun `swizzle b`() = assertSwizzle("Half4", "b", listOf(VectorComponent.Z), 1, ScalarType.HALF)
    @Test fun `swizzle a`() = assertSwizzle("Half4", "a", listOf(VectorComponent.W), 1, ScalarType.HALF)
    @Test fun `swizzle s`() = assertSwizzle("Int4", "s", listOf(VectorComponent.X), 1, ScalarType.INT)
    @Test fun `swizzle t`() = assertSwizzle("Int4", "t", listOf(VectorComponent.Y), 1, ScalarType.INT)
    @Test fun `swizzle p`() = assertSwizzle("Int4", "p", listOf(VectorComponent.Z), 1, ScalarType.INT)
    @Test fun `swizzle q`() = assertSwizzle("Int4", "q", listOf(VectorComponent.W), 1, ScalarType.INT)
    @Test fun `swizzle yx`() = assertSwizzle("Float2", "yx", listOf(VectorComponent.Y, VectorComponent.X), 2)
    @Test fun `swizzle xx duplicate`() = assertSwizzle("Float2", "xx", listOf(VectorComponent.X, VectorComponent.X), 2)
    @Test fun `swizzle rgb`() = assertSwizzle("Half4", "rgb", listOf(VectorComponent.X, VectorComponent.Y, VectorComponent.Z), 3, ScalarType.HALF)
    @Test fun `swizzle bgr`() = assertSwizzle("Half3", "bgr", listOf(VectorComponent.Z, VectorComponent.Y, VectorComponent.X), 3, ScalarType.HALF)
    @Test fun `swizzle stpq`() = assertSwizzle("Float4", "stpq", listOf(VectorComponent.X, VectorComponent.Y, VectorComponent.Z, VectorComponent.W), 4)
    @Test fun `swizzle wzyx`() = assertSwizzle("Float4", "wzyx", listOf(VectorComponent.W, VectorComponent.Z, VectorComponent.Y, VectorComponent.X), 4)

    // =========================================================================
    // 8. Core math built-in functions (27 tests)
    // =========================================================================

    @Test fun `builtin radians`() = assertBuiltinCall("radians(x)", "radians", "val x: Double", "Double", Builtin.RADIANS)
    @Test fun `builtin degrees`() = assertBuiltinCall("degrees(x)", "degrees", "val x: Double", "Double", Builtin.DEGREES)
    @Test fun `builtin sin`() = assertBuiltinCall("sin(x)", "sin", "val x: Double", "Double", Builtin.SIN)
    @Test fun `builtin cos`() = assertBuiltinCall("cos(x)", "cos", "val x: Double", "Double", Builtin.COS)
    @Test fun `builtin tan`() = assertBuiltinCall("tan(x)", "tan", "val x: Double", "Double", Builtin.TAN)
    @Test fun `builtin asin`() = assertBuiltinCall("asin(x)", "asin", "val x: Double", "Double", Builtin.ASIN)
    @Test fun `builtin acos`() = assertBuiltinCall("acos(x)", "acos", "val x: Double", "Double", Builtin.ACOS)
    @Test fun `builtin atan 1-arg`() = assertBuiltinCall("atan(x)", "atan", "val x: Double", "Double", Builtin.ATAN)
    @Test fun `builtin atan 2-arg`() = assertBuiltinCall("atan(y, x)", "atan", "val y: Double, val x: Double", "Double", Builtin.ATAN)
    @Test fun `builtin pow`() = assertBuiltinCall("pow(x, y)", "pow", "val x: Double, val y: Double", "Double", Builtin.POW)
    @Test fun `builtin exp`() = assertBuiltinCall("exp(x)", "exp", "val x: Double", "Double", Builtin.EXP)
    @Test fun `builtin log`() = assertBuiltinCall("log(x)", "log", "val x: Double", "Double", Builtin.LOG)
    @Test fun `builtin exp2`() = assertBuiltinCall("exp2(x)", "exp2", "val x: Double", "Double", Builtin.EXP2)
    @Test fun `builtin log2`() = assertBuiltinCall("log2(x)", "log2", "val x: Double", "Double", Builtin.LOG2)
    @Test fun `builtin sqrt`() = assertBuiltinCall("sqrt(x)", "sqrt", "val x: Double", "Double", Builtin.SQRT)
    @Test fun `builtin inversesqrt`() = assertBuiltinCall("inversesqrt(x)", "inversesqrt", "val x: Double", "Double", Builtin.INVERSE_SQRT)
    @Test fun `builtin abs`() = assertBuiltinCall("abs(x)", "abs", "val x: Double", "Double", Builtin.ABS)
    @Test fun `builtin sign`() = assertBuiltinCall("sign(x)", "sign", "val x: Double", "Double", Builtin.SIGN)
    @Test fun `builtin floor`() = assertBuiltinCall("floor(x)", "floor", "val x: Double", "Double", Builtin.FLOOR)
    @Test fun `builtin trunc`() = assertBuiltinCall("trunc(x)", "trunc", "val x: Double", "Double", Builtin.TRUNC)
    @Test fun `builtin round`() = assertBuiltinCall("round(x)", "round", "val x: Double", "Double", Builtin.ROUND)
    @Test fun `builtin ceil`() = assertBuiltinCall("ceil(x)", "ceil", "val x: Double", "Double", Builtin.CEIL)
    @Test fun `builtin fract`() = assertBuiltinCall("fract(x)", "fract", "val x: Double", "Double", Builtin.FRACT)
    @Test fun `builtin saturate`() = assertBuiltinCall("saturate(x)", "saturate", "val x: Double", "Double", Builtin.SATURATE)
    @Test fun `builtin mod`() = assertBuiltinCall("mod(x, y)", "mod", "val x: Double, val y: Double", "Double", Builtin.MOD)
    @Test fun `builtin min`() = assertBuiltinCall("min(x, y)", "min", "val x: Double, val y: Double", "Double", Builtin.MIN)
    @Test fun `builtin max`() = assertBuiltinCall("max(x, y)", "max", "val x: Double, val y: Double", "Double", Builtin.MAX)
    @Test fun `builtin clamp`() = assertBuiltinCall("clamp(x, 0.0, 1.0)", "clamp", "val x: Double", "Double", Builtin.CLAMP)
    @Test fun `builtin mix`() = assertBuiltinCall("mix(x, y, a)", "mix", "val x: Double, val y: Double, val a: Double", "Double", Builtin.MIX)
    @Test fun `builtin step`() = assertBuiltinCall("step(e, x)", "step", "val e: Double, val x: Double", "Double", Builtin.STEP)
    @Test fun `builtin smoothstep`() = assertBuiltinCall("smoothstep(e0, e1, x)", "smoothstep", "val e0: Double, val e1: Double, val x: Double", "Double", Builtin.SMOOTH_STEP)
    @Test fun `builtin length`() = assertBuiltinCall("length(v)", "length", "val v: Float2", "Double", Builtin.LENGTH, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float2")
    @Test fun `builtin distance`() = assertBuiltinCall("distance(a, b)", "distance", "val a: Float2, val b: Float2", "Double", Builtin.DISTANCE, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float2")
    @Test fun `builtin dot`() = assertBuiltinCall("dot(a, b)", "dot", "val a: Float3, val b: Float3", "Double", Builtin.DOT, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float3")
    @Test fun `builtin cross`() = assertBuiltinCall("cross(a, b)", "cross", "val a: Float3, val b: Float3", "Float3", Builtin.CROSS, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float3")
    @Test fun `builtin normalize`() = assertBuiltinCall("normalize(v)", "normalize", "val v: Float4", "Float4", Builtin.NORMALIZE, "import dev.emwi.zzz.kshader.runtime.builtin.type.Float4")

    // =========================================================================
    // 9. Control flow, functions & error cases (10 tests)
    // =========================================================================

    @Test
    fun `if without else`() {
        val code = """
            class S(val cond: Boolean) {
                fun main(): Int {
                    var x = 0
                    if (cond) {
                        x = 1
                    }
                    return x
                }
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        val ifStmt = assertIs<If>(program.entryFunction.body.statements[1])
        assertNull(ifStmt.elseBranch)
    }

    @Test
    fun `nested if inside then block`() {
        val code = """
            class S(val a: Boolean, val b: Boolean) {
                fun main(): Int {
                    var x = 0
                    if (a) {
                        if (b) { x = 1 } else { x = 2 }
                    }
                    return x
                }
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        val outerIf = assertIs<If>(program.entryFunction.body.statements[1])
        val innerIf = assertIs<If>(outerIf.thenBlock.statements.single())
        assertIs<Block>(innerIf.elseBranch)
    }

    @Test
    fun `ternary expression inside local var`() {
        val code = "class S(val c: Boolean) { fun main(): Int { val v = if (c) 1 else 2; return v } }"
        val program = compileToShaderIr(code, "S")
        val decl = assertIs<VariableDeclaration>(program.entryFunction.body.statements[0])
        val cond = assertIs<Conditional>(decl.initializer)
        assertEquals(IntConstant(1), cond.whenTrue)
        assertEquals(IntConstant(2), cond.whenFalse)
    }

    @Test
    fun `multiple helper calls preserve parameter scoping`() {
        val code = """
            class S {
                fun a(x: Int): Int = b(x) + x
                fun b(x: Int): Int = x * 2
                fun main(): Int = a(5)
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        assertEquals(3, program.functions.size)
        val mainRet = assertIs<Return>(program.entryFunction.body.statements.single())
        assertEquals("a", assertIs<FunctionCall>(mainRet.value).function.name)
    }

    @Test
    fun `ignores equals hashCode toString overrides`() {
        val code = """
            class S {
                fun main(): Int = 1
                override fun equals(other: Any?): Boolean = false
                override fun hashCode(): Int = 0
                override fun toString(): String = "S"
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        assertEquals(listOf("main"), program.functions.map { it.symbol.name })
    }

    @Test
    fun `rejects non-intrinsic constructor call`() {
        val code = """
            class Bad
            class S { fun main(): Int { val b = Bad(); return 0 } }
        """.trimIndent()
        assertFailsWith<IllegalStateException> {
            compileToShaderIr(code, "S")
        }
    }

    @Test
    fun `rejects disallowed external function call`() {
        val code = """
            fun external(x: Int): Int = x
            class S { fun main(): Int = external(1) }
        """.trimIndent()
        assertFailsWith<IllegalStateException> {
            compileToShaderIr(code, "S")
        }
    }

    @Test
    fun `rejects non-shader parameter type`() {
        val code = "class S(val name: String) { fun main(): Int = 0 }"
        assertFailsWith<IllegalStateException> {
            compileToShaderIr(code, "S")
        }
    }

    @Test
    fun `rejects non-shader return type`() {
        val code = "class S { fun main(): String = \"nope\" }"
        assertFailsWith<IllegalStateException> {
            compileToShaderIr(code, "S")
        }
    }

    @Test
    fun `child shader eval returns half4`() {
        val code = """
            import dev.emwi.zzz.kshader.runtime.builtin.type.ChildShader
            import dev.emwi.zzz.kshader.runtime.builtin.type.Float2
            import dev.emwi.zzz.kshader.runtime.builtin.type.Half4
            class S(val child: ChildShader, val uv: Float2) {
                fun main(): Half4 = child.eval(uv)
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        val ret = assertIs<Return>(program.entryFunction.body.statements.single())
        val call = assertIs<BuiltinCall>(ret.value)
        assertEquals(Builtin.EVAL, call.builtin)
        assertEquals(VectorType(ScalarType.HALF, 4), call.type)
        assertEquals(2, call.arguments.size)
        assertTrue(call.arguments[0] is Reference)
    }

    @Test
    fun `for until loop lowers to ForLoop IR`() {
        val code = """
            class S {
                fun main(): Int {
                    var sum = 0
                    for (i in 0 until 32) {
                        sum = sum + i
                    }
                    return sum
                }
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        val loop = assertIs<ForLoop>(program.entryFunction.body.statements[1])
        assertEquals("i", loop.initializer.symbol.name)
        assertEquals(IntConstant(0), loop.initializer.initializer)
        val cond = assertIs<Binary>(loop.condition)
        assertEquals(BinaryOperator.LESS, cond.operator)
        assertEquals(IntConstant(32), cond.right)
        assertEquals(AssignmentOperator.ADD, loop.step.operator)
        assertEquals(IntConstant(1), loop.step.value)
        assertEquals(1, loop.body.statements.size)
    }

    @Test
    fun `for rangeTo loop lowers to inclusive ForLoop IR`() {
        val code = """
            class S {
                fun main(): Int {
                    var sum = 0
                    for (i in 1..10) {
                        sum = sum + i
                    }
                    return sum
                }
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        val loop = assertIs<ForLoop>(program.entryFunction.body.statements[1])
        assertEquals(IntConstant(1), loop.initializer.initializer)
        val cond = assertIs<Binary>(loop.condition)
        assertEquals(BinaryOperator.LESS_EQUAL, cond.operator)
        assertEquals(IntConstant(10), cond.right)
    }

    @Test
    fun `matrix float2x2 constructor and vec times mat`() {
        val code = """
            import dev.emwi.zzz.kshader.runtime.builtin.type.Float2
            import dev.emwi.zzz.kshader.runtime.builtin.type.Float2x2
            import dev.emwi.zzz.kshader.runtime.builtin.type.times
            class S(val uv: Float2) {
                fun main(): Float2 {
                    val m = Float2x2(1.0, 0.0, 0.0, 1.0)
                    return uv * m
                }
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "S")
        val stmts = program.entryFunction.body.statements
        assertEquals(2, stmts.size)
        val mDecl = assertIs<VariableDeclaration>(stmts[0])
        assertIs<ConstructorCall>(mDecl.initializer)
        val ret = assertIs<Return>(stmts[1])
        assertEquals(BinaryOperator.MULTIPLY, assertIs<Binary>(ret.value).operator)
    }

    @Test
    fun `notargs TunnelShader compiles end-to-end to SKSL`() {
        val code = """
            import dev.emwi.zzz.kshader.runtime.builtin.function.cos
            import dev.emwi.zzz.kshader.runtime.builtin.function.length
            import dev.emwi.zzz.kshader.runtime.builtin.function.sin
            import dev.emwi.zzz.kshader.runtime.builtin.type.Float2
            import dev.emwi.zzz.kshader.runtime.builtin.type.Float2x2
            import dev.emwi.zzz.kshader.runtime.builtin.type.Float3
            import dev.emwi.zzz.kshader.runtime.builtin.type.Half4
            import dev.emwi.zzz.kshader.runtime.builtin.type.minus
            import dev.emwi.zzz.kshader.runtime.builtin.type.times
            import dev.emwi.zzz.kshader.runtime.builtin.type.x
            import dev.emwi.zzz.kshader.runtime.builtin.type.xy
            import dev.emwi.zzz.kshader.runtime.builtin.type.y
            import dev.emwi.zzz.kshader.runtime.builtin.type.z

            class TunnelShader(val iTime: Double, val iResolution: Float2) {
                fun f(p: Float3): Double {
                    val pz = p.z - iTime * 10.0
                    val a = pz * 0.1
                    val pxy = p.xy * Float2x2(cos(a), sin(a), -sin(a), cos(a))
                    return 0.1 - length(cos(pxy) + sin(Float2(p.y, pz)))
                }

                fun main(fragCoord: Float2): Half4 {
                    val d = 0.5 - Float3(fragCoord.xy, 1.0) / iResolution.y
                    var p = Float3(0.0)
                    for (i in 0 until 32) {
                        p = p + d * f(p)
                    }
                    val col = (sin(p) + Float3(2.0, 5.0, 12.0)) / length(p)
                    return Half4(col.x.toFloat(), col.y.toFloat(), col.z.toFloat(), 1.0f)
                }
            }
        """.trimIndent()
        val program = compileToShaderIr(code, "TunnelShader")
        val sksl = dev.emwi.zzz.kshader.core.visitor.SkslIrVisitor().visitProgram(program)
        assertTrue(sksl.contains("uniform float iTime;"), sksl)
        assertTrue(sksl.contains("uniform float2 iResolution;"), sksl)
        assertTrue(sksl.contains("for (int i = 0; (i < 32); i += 1)"), sksl)
        assertTrue(sksl.contains("float2x2("), sksl)
        assertTrue(sksl.contains("half4 main(float2 fragCoord)"), sksl)
    }
}
