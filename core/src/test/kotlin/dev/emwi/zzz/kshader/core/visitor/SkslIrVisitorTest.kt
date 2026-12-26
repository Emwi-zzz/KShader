package dev.emwi.zzz.kshader.core.visitor

import dev.emwi.zzz.kshader.common.Builtin
import dev.emwi.zzz.kshader.common.annotation.InternalKShaderApi
import dev.emwi.zzz.kshader.core.ir.AssignmentOperator
import dev.emwi.zzz.kshader.core.ir.BinaryOperator
import dev.emwi.zzz.kshader.core.ir.GlobalConstant
import dev.emwi.zzz.kshader.core.ir.ShaderFunction
import dev.emwi.zzz.kshader.core.ir.ShaderInput
import dev.emwi.zzz.kshader.core.ir.ShaderProgram
import dev.emwi.zzz.kshader.core.ir.expression.Binary
import dev.emwi.zzz.kshader.core.ir.expression.BoolConstant
import dev.emwi.zzz.kshader.core.ir.expression.BuiltinCall
import dev.emwi.zzz.kshader.core.ir.expression.Conditional
import dev.emwi.zzz.kshader.core.ir.expression.ConstructorCall
import dev.emwi.zzz.kshader.core.ir.expression.FloatConstant
import dev.emwi.zzz.kshader.core.ir.expression.FunctionCall
import dev.emwi.zzz.kshader.core.ir.expression.HalfConstant
import dev.emwi.zzz.kshader.core.ir.expression.IndexAccess
import dev.emwi.zzz.kshader.core.ir.expression.IntConstant
import dev.emwi.zzz.kshader.core.ir.expression.Reference
import dev.emwi.zzz.kshader.core.ir.expression.Swizzle
import dev.emwi.zzz.kshader.core.ir.expression.VectorComponent
import dev.emwi.zzz.kshader.core.ir.statement.Assignment
import dev.emwi.zzz.kshader.core.ir.statement.Block
import dev.emwi.zzz.kshader.core.ir.statement.Break
import dev.emwi.zzz.kshader.core.ir.statement.Continue
import dev.emwi.zzz.kshader.core.ir.statement.ForLoop
import dev.emwi.zzz.kshader.core.ir.statement.If
import dev.emwi.zzz.kshader.core.ir.statement.Return
import dev.emwi.zzz.kshader.core.ir.statement.VariableDeclaration
import dev.emwi.zzz.kshader.core.ir.symbol.FunctionSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.GlobalConstantSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.InputSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.LocalSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.ParameterSymbol
import dev.emwi.zzz.kshader.core.ir.type.ChildShaderType
import dev.emwi.zzz.kshader.core.ir.type.ScalarType
import dev.emwi.zzz.kshader.core.ir.type.VectorType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(InternalKShaderApi::class)
class SkslIrVisitorTest {
    @Test
    fun `emits uniforms constants helper call and child eval`() {
        val bg = InputSymbol(1, "bg", ChildShaderType)
        val scale = GlobalConstantSymbol(2, "SCALE", ScalarType.FLOAT)
        val helperSym = FunctionSymbol(3, "doubleIt", ScalarType.FLOAT)
        val helperParam = ParameterSymbol(4, "v", ScalarType.FLOAT)
        val mainSym = FunctionSymbol(5, "main", VectorType(ScalarType.HALF, 4))
        val coord = ParameterSymbol(6, "coord", VectorType(ScalarType.FLOAT, 2))

        val program = ShaderProgram(
            name = "Sample",
            inputs = listOf(ShaderInput(bg)),
            constants = listOf(GlobalConstant(scale, FloatConstant(2.0f))),
            functions = listOf(
                ShaderFunction(
                    symbol = helperSym,
                    parameters = listOf(helperParam),
                    body = Block(Return(Binary(Reference(helperParam), BinaryOperator.MULTIPLY, Reference(scale), ScalarType.FLOAT))),
                ),
                ShaderFunction(
                    symbol = mainSym,
                    parameters = listOf(coord),
                    body = Block(
                        VariableDeclaration(
                            LocalSymbol(7, "s", ScalarType.FLOAT, mutable = false),
                            FunctionCall(helperSym, listOf(IndexAccess(Reference(coord), IntConstant(0)))),
                        ),
                        Return(
                            BuiltinCall(
                                builtin = Builtin.EVAL,
                                arguments = listOf(Reference(bg), Swizzle(Reference(coord), listOf(VectorComponent.Y, VectorComponent.X))),
                                type = VectorType(ScalarType.HALF, 4),
                            ),
                        ),
                    ),
                ),
            ),
            entryPoint = mainSym,
        )

        val sksl = program.compile(::SkslIrVisitor)
        assertTrue(sksl.contains("uniform shader bg;"), sksl)
        assertTrue(sksl.contains("const float SCALE = 2.0;"), sksl)
        assertTrue(sksl.contains("float doubleIt(float v)"), sksl)
        assertTrue(sksl.contains("float s = doubleIt(coord[0]);"), sksl)
        assertTrue(sksl.contains("return bg.eval(coord.yx);"), sksl)
    }

    @Test
    fun `emits if else-if else loop break continue and conditional`() {
        val mainSym = FunctionSymbol(1, "main", ScalarType.HALF)
        val i = LocalSymbol(2, "i", ScalarType.INT, mutable = true)
        val acc = LocalSymbol(3, "acc", ScalarType.FLOAT, mutable = true)
        val program = ShaderProgram(
            name = "ControlFlow",
            inputs = emptyList(),
            functions = listOf(
                ShaderFunction(
                    symbol = mainSym,
                    parameters = emptyList(),
                    body = Block(
                        VariableDeclaration(acc, FloatConstant(0.0f)),
                        ForLoop(
                            initializer = VariableDeclaration(i, IntConstant(0)),
                            condition = Binary(Reference(i), BinaryOperator.LESS, IntConstant(10), ScalarType.BOOL),
                            step = Assignment(Reference(i), AssignmentOperator.ADD, IntConstant(1)),
                            body = Block(
                                If(
                                    condition = Binary(Reference(i), BinaryOperator.EQUAL, IntConstant(2), ScalarType.BOOL),
                                    thenBlock = Block(Continue()),
                                    elseBranch = If(
                                        condition = Binary(Reference(i), BinaryOperator.EQUAL, IntConstant(8), ScalarType.BOOL),
                                        thenBlock = Block(Break()),
                                        elseBranch = Block(
                                            Assignment(Reference(acc), AssignmentOperator.ADD, FloatConstant(1.0f)),
                                        ),
                                    ),
                                ),
                            ),
                        ),
                        Return(
                            Conditional(
                                condition = BoolConstant(true),
                                whenTrue = HalfConstant(1.0f),
                                whenFalse = HalfConstant(0.0f),
                                type = ScalarType.HALF,
                            ),
                        ),
                    ),
                ),
            ),
            entryPoint = mainSym,
        )

        val sksl = program.compile(::SkslIrVisitor)
        assertTrue(sksl.contains("for (int i = 0; (i < 10); i += 1)"), sksl)
        assertTrue(sksl.contains("continue;"), sksl)
        assertTrue(sksl.contains("} else if ((i == 8)) {"), sksl)
        assertTrue(sksl.contains("break;"), sksl)
        assertTrue(sksl.contains("} else {"), sksl)
        assertTrue(sksl.contains("acc += 1.0;"), sksl)
        assertTrue(sksl.contains("return (true ? 1.0 : 0.0);"), sksl)
    }

    @Test
    fun `formats special builtin names`() {
        val mainSym = FunctionSymbol(1, "main", ScalarType.FLOAT)
        val x = ParameterSymbol(2, "x", ScalarType.FLOAT)
        val program = ShaderProgram(
            name = "Builtins",
            inputs = emptyList(),
            functions = listOf(
                ShaderFunction(
                    symbol = mainSym,
                    parameters = listOf(x),
                    body = Block(
                        Return(
                            BuiltinCall(
                                builtin = Builtin.SMOOTH_STEP,
                                arguments = listOf(
                                    FloatConstant(0.0f),
                                    FloatConstant(1.0f),
                                    BuiltinCall(Builtin.INVERSE_SQRT, listOf(Reference(x)), ScalarType.FLOAT),
                                ),
                                type = ScalarType.FLOAT,
                            ),
                        ),
                    ),
                ),
            ),
            entryPoint = mainSym,
        )

        assertEquals(
            "float main(float x) {\n    return smoothstep(0.0, 1.0, inversesqrt(x));\n}",
            program.compile(::SkslIrVisitor),
        )
    }

    @Test
    fun `formats vector constructor call`() {
        val mainSym = FunctionSymbol(1, "main", VectorType(ScalarType.FLOAT, 2))
        val program = ShaderProgram(
            name = "Ctor",
            inputs = emptyList(),
            functions = listOf(
                ShaderFunction(
                    symbol = mainSym,
                    parameters = emptyList(),
                    body = Block(
                        Return(ConstructorCall(VectorType(ScalarType.FLOAT, 2), FloatConstant(1.0f), FloatConstant(2.0f))),
                    ),
                ),
            ),
            entryPoint = mainSym,
        )

        assertEquals(
            "float2 main() {\n    return float2(1.0, 2.0);\n}",
            program.compile(::SkslIrVisitor),
        )
    }
}
