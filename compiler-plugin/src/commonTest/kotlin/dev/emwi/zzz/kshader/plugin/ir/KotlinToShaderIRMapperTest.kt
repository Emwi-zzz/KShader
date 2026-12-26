package dev.emwi.zzz.kshader.plugin.ir

import com.tschuchort.compiletesting.SourceFile
import dev.emwi.zzz.kshader.common.Builtin
import dev.emwi.zzz.kshader.common.annotation.InternalKShaderApi
import dev.emwi.zzz.kshader.core.ir.AssignmentOperator
import dev.emwi.zzz.kshader.core.ir.BinaryOperator
import dev.emwi.zzz.kshader.core.ir.ShaderStage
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
import dev.emwi.zzz.kshader.core.ir.statement.If
import dev.emwi.zzz.kshader.core.ir.statement.Return
import dev.emwi.zzz.kshader.core.ir.statement.VariableDeclaration
import dev.emwi.zzz.kshader.core.ir.symbol.LocalSymbol
import dev.emwi.zzz.kshader.core.ir.type.ScalarType
import dev.emwi.zzz.kshader.core.ir.type.VectorType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(InternalKShaderApi::class)
class KotlinToShaderIRMapperTest {
    @Test
    fun `maps minimal shader with scalar constants`() {
        val code = """
            class ConstantsShader {
                fun main(): Double {
                    val i = 42
                    val h = 1.5f
                    val b = true
                    return 3.0
                }
            }
        """.trimIndent()

        val program = compileToShaderIr(code, className = "ConstantsShader")

        assertEquals("ConstantsShader", program.name)
        assertEquals(ShaderStage.FRAGMENT, program.stage)
        assertTrue(program.inputs.isEmpty())
        assertTrue(program.constants.isEmpty())

        val stmts = program.entryFunction.body.statements
        assertEquals(4, stmts.size)

        val intVar = assertIs<VariableDeclaration>(stmts[0])
        assertEquals(IntConstant(42), intVar.initializer)
        assertEquals(ScalarType.INT, intVar.symbol.type)
        assertFalse(intVar.symbol.mutable)

        val halfVar = assertIs<VariableDeclaration>(stmts[1])
        assertEquals(HalfConstant(1.5f), halfVar.initializer)
        assertEquals(ScalarType.HALF, halfVar.symbol.type)

        val boolVar = assertIs<VariableDeclaration>(stmts[2])
        assertEquals(BoolConstant(true), boolVar.initializer)
        assertEquals(ScalarType.BOOL, boolVar.symbol.type)

        val ret = assertIs<Return>(stmts[3])
        assertEquals(FloatConstant(3.0f), ret.value)
    }

    @Test
    fun `supports custom entry point name and fails when missing`() {
        val code = """
            class CustomEntry {
                fun shade(): Int = 7
            }
        """.trimIndent()

        val program = compileToShaderIr(code, className = "CustomEntry", entryPointName = "shade")
        assertEquals("shade", program.entryFunction.symbol.name)

        assertFailsWith<IllegalStateException> {
            compileToShaderIr(code, className = "CustomEntry", entryPointName = "main")
        }
    }

    @Test
    fun `maps constructor params as inputs and val properties as global constants`() {
        val code = """
            class InputAndConstShader(val time: Double, val count: Int) {
                val scale: Double = 2.0
                var ignoredMutable: Double = 5.0

                fun main(): Double {
                    return time * scale
                }
            }
        """.trimIndent()

        val program = compileToShaderIr(code, className = "InputAndConstShader")

        assertEquals(2, program.inputs.size)
        val timeInput = program.inputs[0]
        assertEquals("time", timeInput.symbol.name)
        assertEquals("time", timeInput.binding.name)
        assertEquals(ScalarType.FLOAT, timeInput.symbol.type)

        val countInput = program.inputs[1]
        assertEquals("count", countInput.symbol.name)
        assertEquals(ScalarType.INT, countInput.symbol.type)

        assertEquals(1, program.constants.size)
        val scaleConst = program.constants.single()
        assertEquals("scale", scaleConst.symbol.name)
        assertEquals(ScalarType.FLOAT, scaleConst.symbol.type)
        assertEquals(FloatConstant(2.0f), scaleConst.initializer)

        val ret = assertIs<Return>(program.entryFunction.body.statements.single())
        val mul = assertIs<Binary>(ret.value)
        assertEquals(BinaryOperator.MULTIPLY, mul.operator)
        assertEquals(timeInput.symbol, assertIs<Reference>(mul.left).symbol)
        assertEquals(scaleConst.symbol, assertIs<Reference>(mul.right).symbol)
    }

    @Test
    fun `maps mutable local variable reassignment`() {
        val code = """
            class MutableLocalShader {
                fun main(): Int {
                    var acc = 1
                    acc = acc + 2
                    return acc
                }
            }
        """.trimIndent()

        val program = compileToShaderIr(code, className = "MutableLocalShader")
        val stmts = program.entryFunction.body.statements
        assertEquals(3, stmts.size)

        val decl = assertIs<VariableDeclaration>(stmts[0])
        assertTrue(decl.symbol.mutable)
        assertEquals(IntConstant(1), decl.initializer)

        val assign = assertIs<Assignment>(stmts[1])
        assertEquals(AssignmentOperator.ASSIGN, assign.operator)
        assertEquals(decl.symbol, assertIs<Reference>(assign.target).symbol)
        val add = assertIs<Binary>(assign.value)
        assertEquals(BinaryOperator.ADD, add.operator)
        assertEquals(decl.symbol, assertIs<Reference>(add.left).symbol)
        assertEquals(IntConstant(2), add.right)

        val ret = assertIs<Return>(stmts[2])
        assertEquals(decl.symbol, assertIs<Reference>(ret.value).symbol)
    }

    @Test
    fun `maps primitive arithmetic unary comparisons and conversions`() {
        val code = """
            class OpsShader(val a: Int, val b: Int) {
                fun main(): Boolean {
                    val sum = a + b
                    val diff = a - b
                    val prod = a * b
                    val quot = a / b
                    val rem = a % b
                    val neg = -sum
                    val f = diff.toDouble()
                    val h = f.toFloat()
                    val back = h.toInt()
                    val cmp = back >= 0
                    return !cmp && (a < b || a == b)
                }
            }
        """.trimIndent()

        val program = compileToShaderIr(code, className = "OpsShader")
        val stmts = program.entryFunction.body.statements

        fun binaryOpAt(index: Int): BinaryOperator =
            assertIs<Binary>(assertIs<VariableDeclaration>(stmts[index]).initializer).operator

        assertEquals(BinaryOperator.ADD, binaryOpAt(0))
        assertEquals(BinaryOperator.SUBTRACT, binaryOpAt(1))
        assertEquals(BinaryOperator.MULTIPLY, binaryOpAt(2))
        assertEquals(BinaryOperator.DIVIDE, binaryOpAt(3))
        assertEquals(BinaryOperator.REMAINDER, binaryOpAt(4))

        val neg = assertIs<Unary>(assertIs<VariableDeclaration>(stmts[5]).initializer)
        assertEquals(UnaryOperator.NEGATE, neg.operator)

        val toDouble = assertIs<Conversion>(assertIs<VariableDeclaration>(stmts[6]).initializer)
        assertEquals(ScalarType.FLOAT, toDouble.type)

        val toFloat = assertIs<Conversion>(assertIs<VariableDeclaration>(stmts[7]).initializer)
        assertEquals(ScalarType.HALF, toFloat.type)

        val toInt = assertIs<Conversion>(assertIs<VariableDeclaration>(stmts[8]).initializer)
        assertEquals(ScalarType.INT, toInt.type)

        assertEquals(BinaryOperator.GREATER_EQUAL, binaryOpAt(9))

        val ret = assertIs<Return>(stmts[10])
        val andExpr = assertIs<Binary>(ret.value)
        assertEquals(BinaryOperator.AND, andExpr.operator)
        assertEquals(UnaryOperator.NOT, assertIs<Unary>(andExpr.left).operator)
        val orExpr = assertIs<Binary>(andExpr.right)
        assertEquals(BinaryOperator.OR, orExpr.operator)
        assertEquals(BinaryOperator.LESS, assertIs<Binary>(orExpr.left).operator)
        assertEquals(BinaryOperator.EQUAL, assertIs<Binary>(orExpr.right).operator)
    }

    @Test
    fun `maps if else-if else statements and conditional expressions`() {
        val code = """
            class ControlFlowShader(val x: Double) {
                fun main(): Double {
                    var res = 0.0
                    if (x < 0.0) {
                        res = -1.0
                    } else if (x > 0.0) {
                        res = 1.0
                    } else {
                        res = 0.0
                    }
                    return if (res > 0.0) 10.0 else 20.0
                }
            }
        """.trimIndent()

        val program = compileToShaderIr(code, className = "ControlFlowShader")
        val stmts = program.entryFunction.body.statements
        assertEquals(3, stmts.size)

        val ifStmt = assertIs<If>(stmts[1])
        assertEquals(BinaryOperator.LESS, assertIs<Binary>(ifStmt.condition).operator)
        val elseIf = assertIs<If>(ifStmt.elseBranch)
        assertEquals(BinaryOperator.GREATER, assertIs<Binary>(elseIf.condition).operator)
        val elseBlock = assertIs<Block>(elseIf.elseBranch)
        assertEquals(1, elseBlock.statements.size)

        val ret = assertIs<Return>(stmts[2])
        val cond = assertIs<Conditional>(ret.value)
        assertEquals(FloatConstant(10.0f), cond.whenTrue)
        assertEquals(FloatConstant(20.0f), cond.whenFalse)
        assertEquals(ScalarType.FLOAT, cond.type)
    }

    @Test
    fun `maps class-local helper functions and forward calls`() {
        val code = """
            class HelperShader(val x: Double) {
                fun main(): Double {
                    return doubleValue(x)
                }

                fun doubleValue(v: Double): Double {
                    return v + v
                }

                override fun toString(): String = "ignored"
            }
        """.trimIndent()

        val program = compileToShaderIr(code, className = "HelperShader")
        assertEquals(listOf("main", "doubleValue"), program.functions.map { it.symbol.name })

        val mainRet = assertIs<Return>(program.entryFunction.body.statements.single())
        val call = assertIs<FunctionCall>(mainRet.value)
        assertEquals("doubleValue", call.function.name)
        assertEquals(1, call.arguments.size)

        val helper = program.functions.single { it.symbol.name == "doubleValue" }
        assertEquals(listOf("v"), helper.parameters.map { it.name })
        assertNull(program.functions.find { it.symbol.name == "toString" })
    }

    @Test
    fun `maps intrinsic types swizzles operators and builtins`() {
        val intrinsicTypes = SourceFile.kotlin(
            "ShaderTypes.kt",
            """
            package test.types

            import dev.emwi.zzz.kshader.common.Builtin
            import dev.emwi.zzz.kshader.common.annotation.IntrinsicType
            import dev.emwi.zzz.kshader.common.annotation.ShaderIntrinsic
            import dev.emwi.zzz.kshader.common.annotation.ShaderIntrinsicType
            import dev.emwi.zzz.kshader.common.annotation.ShaderOperator
            import dev.emwi.zzz.kshader.common.annotation.ShaderOperatorKind
            import dev.emwi.zzz.kshader.common.annotation.ShaderSwizzle

            @ShaderIntrinsicType(IntrinsicType.FLOAT2)
            class Float2(x: Double, y: Double) {
                @ShaderOperator(ShaderOperatorKind.PLUS)
                operator fun plus(other: Float2): Float2 = this

                @ShaderOperator(ShaderOperatorKind.GET)
                operator fun get(index: Int): Double = 0.0

                @ShaderOperator(ShaderOperatorKind.SET)
                operator fun set(index: Int, value: Double) {}
            }

            @ShaderIntrinsicType(IntrinsicType.FLOAT4)
            class Float4(r: Double, g: Double, b: Double, a: Double)

            var Float2.xy: Float2
                @ShaderSwizzle("xy") get() = this
                @ShaderSwizzle("xy") set(value) {}

            @ShaderIntrinsic(Builtin.SIN)
            fun sin(x: Double): Double = x
            """.trimIndent(),
        )

        val code = """
            import test.types.Float2
            import test.types.Float4
            import test.types.sin
            import test.types.xy

            class IntrinsicShader(val uv: Float2) {
                fun main(): Float4 {
                    val v = Float2(1.0, sin(2.0))
                    val sum = uv + v
                    sum[0] = 3.0
                    sum.xy = v
                    val comp = sum[1]
                    return Float4(sum.xy[0], comp, 0.0, 1.0)
                }
            }
        """.trimIndent()

        val program = compileToShaderIr(code, className = "IntrinsicShader", extraSources = listOf(intrinsicTypes))
        val float2 = VectorType(ScalarType.FLOAT, 2)
        val float4 = VectorType(ScalarType.FLOAT, 4)

        val stmts = program.entryFunction.body.statements
        assertEquals(6, stmts.size)

        val vDecl = assertIs<VariableDeclaration>(stmts[0])
        val ctor = assertIs<ConstructorCall>(vDecl.initializer)
        assertEquals(float2, ctor.type)
        val sinCall = assertIs<BuiltinCall>(ctor.arguments[1])
        assertEquals(Builtin.SIN, sinCall.builtin)
        assertEquals(ScalarType.FLOAT, sinCall.type)

        val sumDecl = assertIs<VariableDeclaration>(stmts[1])
        val add = assertIs<Binary>(sumDecl.initializer)
        assertEquals(BinaryOperator.ADD, add.operator)
        assertEquals(float2, add.type)

        val indexAssign = assertIs<Assignment>(stmts[2])
        assertIs<IndexAccess>(indexAssign.target)
        assertEquals(FloatConstant(3.0f), indexAssign.value)

        val swizzleAssign = assertIs<Assignment>(stmts[3])
        val swizzleTarget = assertIs<Swizzle>(swizzleAssign.target)
        assertEquals(listOf(VectorComponent.X, VectorComponent.Y), swizzleTarget.components)

        val compDecl = assertIs<VariableDeclaration>(stmts[4])
        assertIs<IndexAccess>(compDecl.initializer)

        val ret = assertIs<Return>(stmts[5])
        val retCtor = assertIs<ConstructorCall>(ret.value)
        assertEquals(float4, retCtor.type)
        val nestedIndex = assertIs<IndexAccess>(retCtor.arguments[0])
        val nestedSwizzle = assertIs<Swizzle>(nestedIndex.receiver)
        assertEquals(listOf(VectorComponent.X, VectorComponent.Y), nestedSwizzle.components)
        assertIs<LocalSymbol>(assertIs<Reference>(nestedSwizzle.receiver).symbol)
    }

    @Test
    fun `maps real runtime Vec ChildShader swizzles operators and builtins`() {
        val code = """
            import dev.emwi.zzz.kshader.runtime.builtin.function.clamp
            import dev.emwi.zzz.kshader.runtime.builtin.function.length
            import dev.emwi.zzz.kshader.runtime.builtin.function.sin
            import dev.emwi.zzz.kshader.runtime.builtin.type.ChildShader
            import dev.emwi.zzz.kshader.runtime.builtin.type.Float2
            import dev.emwi.zzz.kshader.runtime.builtin.type.Float4
            import dev.emwi.zzz.kshader.runtime.builtin.type.Half4
            import dev.emwi.zzz.kshader.runtime.builtin.type.times
            import dev.emwi.zzz.kshader.runtime.builtin.type.x
            import dev.emwi.zzz.kshader.runtime.builtin.type.y
            import dev.emwi.zzz.kshader.runtime.builtin.type.z
            import dev.emwi.zzz.kshader.runtime.builtin.type.xy
            import dev.emwi.zzz.kshader.runtime.builtin.type.yx
            import dev.emwi.zzz.kshader.runtime.builtin.type.rgb
            import dev.emwi.zzz.kshader.runtime.builtin.type.xyzw

            class RuntimeShader(val child: ChildShader, val uv: Float2, val time: Double) {
                fun main(): Half4 {
                    val shifted = 2.0 * uv.yx + Float2(sin(time), 0.5)
                    val len = clamp(length(shifted), 0.0, 1.0)
                    val color = Float4(shifted.xy, len, 1.0)
                    val sampled = child.eval(color.xyzw.xy)
                    val tint = sampled.rgb
                    return Half4(tint.x, tint.y, tint.z, 1.0f)
                }
            }
        """.trimIndent()

        val program = compileToShaderIr(code, className = "RuntimeShader")
        val float2 = VectorType(ScalarType.FLOAT, 2)
        val half4 = VectorType(ScalarType.HALF, 4)

        assertEquals(3, program.inputs.size)
        assertEquals(half4, program.entryFunction.symbol.returnType)

        val stmts = program.entryFunction.body.statements
        assertEquals(6, stmts.size)

        val shiftedDecl = assertIs<VariableDeclaration>(stmts[0])
        assertEquals(float2, shiftedDecl.symbol.type)
        val addExpr = assertIs<Binary>(shiftedDecl.initializer)
        assertEquals(BinaryOperator.ADD, addExpr.operator)
        val scaledExpr = assertIs<Binary>(addExpr.left)
        assertEquals(BinaryOperator.MULTIPLY, scaledExpr.operator)
        assertEquals(listOf(VectorComponent.Y, VectorComponent.X), assertIs<Swizzle>(scaledExpr.right).components)

        val lenDecl = assertIs<VariableDeclaration>(stmts[1])
        val clampCall = assertIs<BuiltinCall>(lenDecl.initializer)
        assertEquals(Builtin.CLAMP, clampCall.builtin)
        assertEquals(Builtin.LENGTH, assertIs<BuiltinCall>(clampCall.arguments[0]).builtin)

        val sampledDecl = assertIs<VariableDeclaration>(stmts[3])
        val evalCall = assertIs<BuiltinCall>(sampledDecl.initializer)
        assertEquals(Builtin.EVAL, evalCall.builtin)
        assertEquals(half4, evalCall.type)
    }
}
