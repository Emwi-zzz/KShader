package dev.emwi.zzz.kshader.core.ir

import dev.emwi.zzz.kshader.core.ir.expression.BoolConstant
import dev.emwi.zzz.kshader.core.ir.expression.ConstructorCall
import dev.emwi.zzz.kshader.core.ir.expression.FloatConstant
import dev.emwi.zzz.kshader.core.ir.expression.Reference
import dev.emwi.zzz.kshader.core.ir.expression.Swizzle
import dev.emwi.zzz.kshader.core.ir.expression.VectorComponent
import dev.emwi.zzz.kshader.core.ir.statement.Block
import dev.emwi.zzz.kshader.core.ir.statement.If
import dev.emwi.zzz.kshader.core.ir.statement.Return
import dev.emwi.zzz.kshader.core.ir.symbol.FunctionSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.InputSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.LocalSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.ParameterSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.key
import dev.emwi.zzz.kshader.core.ir.type.ScalarType
import dev.emwi.zzz.kshader.core.ir.type.VectorType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ShaderIrTest {
    @Test
    fun `program resolves entry point and swizzle result types`() {
        val position = ParameterSymbol(id = 0, name = "position", type = Float2)
        val main = FunctionSymbol(id = 1, name = "main", returnType = Float4)
        val swizzle = Swizzle(
            receiver = Reference(position),
            components = listOf(VectorComponent.Y, VectorComponent.X),
        )
        val body = Block(
            Return(
                ConstructorCall(
                    Float4,
                    swizzle,
                    FloatConstant(0.0f),
                    FloatConstant(1.0f),
                )
            )
        )
        val program = ShaderProgram(
            name = "Gradient",
            inputs = listOf(
                ShaderInput(InputSymbol(id = 2, name = "time", type = ScalarType.FLOAT))
            ),
            functions = listOf(ShaderFunction(main, listOf(position), body)),
            entryPoint = main,
        )

        assertEquals(main.key, program.entryPoint)
        assertEquals(main, program.entryFunction.symbol)
        assertEquals(Float2, swizzle.type)
        assertEquals(ScalarType.FLOAT, Swizzle(Reference(position), listOf(VectorComponent.X)).type)
    }

    @Test
    fun `if supports a nested else-if branch`() {
        val main = FunctionSymbol(id = 0, name = "main", returnType = ScalarType.FLOAT)
        val nestedIf = If(
            condition = BoolConstant(false),
            thenBlock = Block(Return(FloatConstant(1.0f))),
        )
        val program = ShaderProgram(
            name = "Conditional",
            inputs = emptyList(),
            functions = listOf(
                ShaderFunction(
                    symbol = main,
                    parameters = emptyList(),
                    body = Block(
                        If(
                            condition = BoolConstant(true),
                            thenBlock = Block(Return(FloatConstant(0.0f))),
                            elseBranch = nestedIf,
                        )
                    ),
                )
            ),
            entryPoint = main,
        )

        assertEquals(nestedIf, (program.functions.single().body.statements.single() as If).elseBranch)
    }

    @Test
    fun `swizzle rejects a component outside the receiver dimensions`() {
        val position = LocalSymbol(id = 0, name = "position", type = Float2, mutable = false)
        val swizzle = Swizzle(Reference(position), listOf(VectorComponent.Z))

        assertFailsWith<IllegalArgumentException> { swizzle.type }
    }

    @Test
    fun `entry point must belong to the program`() {
        val main = FunctionSymbol(id = 0, name = "main", returnType = ScalarType.FLOAT)

        assertFailsWith<IllegalArgumentException> {
            ShaderProgram(
                name = "MissingMain",
                inputs = emptyList(),
                functions = emptyList(),
                entryPoint = main,
            )
        }
    }

    private companion object {
        val Float2 = VectorType(ScalarType.FLOAT, 2)
        val Float4 = VectorType(ScalarType.FLOAT, 4)
    }
}
