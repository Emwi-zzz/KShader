package dev.emwi.zzz.kshader.core.visitor

import dev.emwi.zzz.kshader.common.Builtin
import dev.emwi.zzz.kshader.common.annotation.InternalKShaderApi
import dev.emwi.zzz.kshader.core.ir.AssignmentOperator
import dev.emwi.zzz.kshader.core.ir.BinaryOperator
import dev.emwi.zzz.kshader.core.ir.GlobalConstant
import dev.emwi.zzz.kshader.core.ir.ShaderFunction
import dev.emwi.zzz.kshader.core.ir.ShaderInput
import dev.emwi.zzz.kshader.core.ir.ShaderProgram
import dev.emwi.zzz.kshader.core.ir.UnaryOperator
import dev.emwi.zzz.kshader.core.ir.expression.Binary
import dev.emwi.zzz.kshader.core.ir.expression.BoolConstant
import dev.emwi.zzz.kshader.core.ir.expression.BuiltinCall
import dev.emwi.zzz.kshader.core.ir.expression.Conditional
import dev.emwi.zzz.kshader.core.ir.expression.ConstructorCall
import dev.emwi.zzz.kshader.core.ir.expression.Conversion
import dev.emwi.zzz.kshader.core.ir.expression.Expression
import dev.emwi.zzz.kshader.core.ir.expression.FieldAccess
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
import dev.emwi.zzz.kshader.core.ir.statement.Break
import dev.emwi.zzz.kshader.core.ir.statement.Continue
import dev.emwi.zzz.kshader.core.ir.statement.ExpressionStatement
import dev.emwi.zzz.kshader.core.ir.statement.ForLoop
import dev.emwi.zzz.kshader.core.ir.statement.If
import dev.emwi.zzz.kshader.core.ir.statement.Return
import dev.emwi.zzz.kshader.core.ir.statement.Statement
import dev.emwi.zzz.kshader.core.ir.statement.VariableDeclaration
import dev.emwi.zzz.kshader.core.ir.type.ChildShaderType
import dev.emwi.zzz.kshader.core.ir.type.MatrixType
import dev.emwi.zzz.kshader.core.ir.type.ScalarType
import dev.emwi.zzz.kshader.core.ir.type.ShaderType
import dev.emwi.zzz.kshader.core.ir.type.UnitType
import dev.emwi.zzz.kshader.core.ir.type.VectorType
import dev.emwi.zzz.kshader.core.writer.CodeWriter

/**
 * Compiles a resolved [ShaderProgram] IR into Skia SkSL source code.
 */
@OptIn(InternalKShaderApi::class)
class SkslIrVisitor {
    private val writer = CodeWriter()

    fun visitProgram(program: ShaderProgram): String {
        for (input in program.inputs) {
            emitInput(input)
        }
        if (program.inputs.isNotEmpty() && (program.constants.isNotEmpty() || program.functions.isNotEmpty())) {
            writer.writeln()
        }

        for (constant in program.constants) {
            emitConstant(constant)
        }
        if (program.constants.isNotEmpty() && program.functions.isNotEmpty()) {
            writer.writeln()
        }

        program.functions.forEachIndexed { index, fn ->
            emitFunction(fn)
            if (index < program.functions.lastIndex) {
                writer.writeln()
            }
        }

        return writer.toString().trimEnd()
    }

    private fun emitInput(input: ShaderInput) {
        val typeName = formatType(input.symbol.type)
        writer.writeln("uniform $typeName ${input.binding.name};")
    }

    private fun emitConstant(constant: GlobalConstant) {
        val typeName = formatType(constant.symbol.type)
        val init = formatExpression(constant.initializer)
        writer.writeln("const $typeName ${constant.symbol.name} = $init;")
    }

    private fun emitFunction(fn: ShaderFunction) {
        val returnType = formatType(fn.returnType)
        val params = fn.parameters.joinToString(", ") { "${formatType(it.type)} ${it.name}" }
        writer.writeBlock("$returnType ${fn.symbol.name}($params)") {
            for (statement in fn.body.statements) {
                emitStatement(statement)
            }
        }
    }

    private fun emitStatement(statement: Statement) {
        when (statement) {
            is VariableDeclaration -> {
                val typeName = formatType(statement.symbol.type)
                val init = formatExpression(statement.initializer)
                writer.writeln("$typeName ${statement.symbol.name} = $init;")
            }

            is Assignment -> {
                val target = formatExpression(statement.target)
                val op = formatAssignmentOperator(statement.operator)
                val value = formatExpression(statement.value)
                writer.writeln("$target $op $value;")
            }

            is Return -> {
                val value = statement.value
                if (value == null) {
                    writer.writeln("return;")
                } else {
                    writer.writeln("return ${formatExpression(value)};")
                }
            }

            is If -> emitIf(statement, isElseIf = false)

            is ForLoop -> {
                val init = formatForInit(statement.initializer)
                val cond = formatExpression(statement.condition)
                val step = formatForStep(statement.step)
                writer.writeBlock("for ($init; $cond; $step)") {
                    for (inner in statement.body.statements) {
                        emitStatement(inner)
                    }
                }
            }

            is Break -> writer.writeln("break;")

            is Continue -> writer.writeln("continue;")

            is Block -> {
                writer.writeBlock {
                    for (inner in statement.statements) {
                        emitStatement(inner)
                    }
                }
            }

            is ExpressionStatement -> {
                writer.writeln("${formatExpression(statement.expression)};")
            }
        }
    }

    private fun emitIf(statement: If, isElseIf: Boolean) {
        val prefix = if (isElseIf) "} else if" else "if"
        writer.writeln("$prefix (${formatExpression(statement.condition)}) {")
        writer.indent()
        for (inner in statement.thenBlock.statements) {
            emitStatement(inner)
        }
        writer.unindent()
        when (val elseBranch = statement.elseBranch) {
            null -> writer.writeln("}")
            is If -> emitIf(elseBranch, isElseIf = true)
            is Block -> {
                writer.writeln("} else {")
                writer.indent()
                for (inner in elseBranch.statements) {
                    emitStatement(inner)
                }
                writer.unindent()
                writer.writeln("}")
            }
        }
    }

    private fun formatForInit(init: Statement?): String = when (init) {
        null -> ""
        is VariableDeclaration -> "${formatType(init.symbol.type)} ${init.symbol.name} = ${formatExpression(init.initializer)}"
        is Assignment -> "${formatExpression(init.target)} ${formatAssignmentOperator(init.operator)} ${formatExpression(init.value)}"
        is ExpressionStatement -> formatExpression(init.expression)
        else -> error("Unsupported for-loop initializer: ${init::class.simpleName}")
    }

    private fun formatForStep(step: Statement?): String = when (step) {
        null -> ""
        is Assignment -> "${formatExpression(step.target)} ${formatAssignmentOperator(step.operator)} ${formatExpression(step.value)}"
        is ExpressionStatement -> formatExpression(step.expression)
        else -> error("Unsupported for-loop update: ${step::class.simpleName}")
    }

    private fun formatExpression(expression: Expression): String = when (expression) {
        is BoolConstant -> expression.value.toString()
        is IntConstant -> expression.value.toString()
        is FloatConstant -> formatFloat(expression.value)
        is HalfConstant -> formatFloat(expression.value)
        is Reference -> expression.symbol.name
        is Swizzle -> {
            val mask = expression.components.joinToString("") {
                when (it) {
                    VectorComponent.X -> "x"
                    VectorComponent.Y -> "y"
                    VectorComponent.Z -> "z"
                    VectorComponent.W -> "w"
                }
            }
            "${formatExpression(expression.receiver)}.$mask"
        }
        is FieldAccess -> "${formatExpression(expression.receiver)}.${expression.field}"
        is IndexAccess -> "${formatExpression(expression.receiver)}[${formatExpression(expression.index)}]"
        is Unary -> "${formatUnaryOperator(expression.operator)}${formatExpression(expression.operand)}"
        is Binary -> "(${formatExpression(expression.left)} ${formatBinaryOperator(expression.operator)} ${formatExpression(expression.right)})"
        is Conditional -> "(${formatExpression(expression.condition)} ? ${formatExpression(expression.whenTrue)} : ${formatExpression(expression.whenFalse)})"
        is Conversion -> "${formatType(expression.type)}(${formatExpression(expression.value)})"
        is ConstructorCall -> {
            val args = expression.arguments.joinToString(", ") { formatExpression(it) }
            "${formatType(expression.type)}($args)"
        }
        is FunctionCall -> {
            val args = expression.arguments.joinToString(", ") { formatExpression(it) }
            "${expression.function.name}($args)"
        }
        is BuiltinCall -> {
            if (expression.builtin == Builtin.EVAL) {
                val receiver = formatExpression(expression.arguments.first())
                val args = expression.arguments.drop(1).joinToString(", ") { formatExpression(it) }
                "$receiver.eval($args)"
            } else {
                val args = expression.arguments.joinToString(", ") { formatExpression(it) }
                "${formatBuiltinName(expression.builtin)}($args)"
            }
        }
    }

    private fun formatFloat(value: Float): String {
        val text = value.toString()
        return if ('.' in text || 'e' in text || 'E' in text) text else "$text.0"
    }

    private fun formatType(type: ShaderType): String = when (type) {
        ScalarType.BOOL -> "bool"
        ScalarType.INT -> "int"
        ScalarType.FLOAT -> "float"
        ScalarType.HALF -> "half"
        UnitType -> "void"
        ChildShaderType -> "shader"
        is VectorType -> "${formatType(type.componentType)}${type.size}"
        is MatrixType -> if (type.columns == type.rows) {
            "${formatType(type.componentType)}${type.columns}x${type.rows}"
        } else {
            "${formatType(type.componentType)}${type.columns}x${type.rows}"
        }
    }

    private fun formatUnaryOperator(operator: UnaryOperator): String = when (operator) {
        UnaryOperator.PLUS -> "+"
        UnaryOperator.NEGATE -> "-"
        UnaryOperator.NOT -> "!"
    }

    private fun formatBinaryOperator(operator: BinaryOperator): String = when (operator) {
        BinaryOperator.ADD -> "+"
        BinaryOperator.SUBTRACT -> "-"
        BinaryOperator.MULTIPLY -> "*"
        BinaryOperator.DIVIDE -> "/"
        BinaryOperator.REMAINDER -> "%"
        BinaryOperator.LESS -> "<"
        BinaryOperator.LESS_EQUAL -> "<="
        BinaryOperator.GREATER -> ">"
        BinaryOperator.GREATER_EQUAL -> ">="
        BinaryOperator.EQUAL -> "=="
        BinaryOperator.NOT_EQUAL -> "!="
        BinaryOperator.AND -> "&&"
        BinaryOperator.OR -> "||"
    }

    private fun formatAssignmentOperator(operator: AssignmentOperator): String = when (operator) {
        AssignmentOperator.ASSIGN -> "="
        AssignmentOperator.ADD -> "+="
        AssignmentOperator.SUBTRACT -> "-="
        AssignmentOperator.MULTIPLY -> "*="
        AssignmentOperator.DIVIDE -> "/="
    }

    private fun formatBuiltinName(builtin: Builtin): String = when (builtin) {
        Builtin.INVERSE_SQRT -> "inversesqrt"
        Builtin.SMOOTH_STEP -> "smoothstep"
        Builtin.FACE_FORWARD -> "faceforward"
        Builtin.MATRIX_COMP_MULT -> "matrixCompMult"
        Builtin.OUTER_PRODUCT -> "outerProduct"
        Builtin.LESS_THAN -> "lessThan"
        Builtin.LESS_THAN_EQUAL -> "lessThanEqual"
        Builtin.GREATER_THAN -> "greaterThan"
        Builtin.GREATER_THAN_EQUAL -> "greaterThanEqual"
        Builtin.NOT_EQUAL -> "notEqual"
        Builtin.TO_LINEAR_SRGB -> "toLinearSrgb"
        Builtin.FROM_LINEAR_SRGB -> "fromLinearSrgb"
        else -> builtin.name.lowercase()
    }
}

fun ShaderProgram.compile(visitorFactory: () -> SkslIrVisitor = ::SkslIrVisitor): String {
    return visitorFactory().visitProgram(this)
}
