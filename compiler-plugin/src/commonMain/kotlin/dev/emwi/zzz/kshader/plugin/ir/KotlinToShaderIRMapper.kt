package dev.emwi.zzz.kshader.plugin.ir

import dev.emwi.zzz.kshader.common.Builtin
import dev.emwi.zzz.kshader.common.annotation.InternalKShaderApi
import dev.emwi.zzz.kshader.plugin.common.SHADER_ENTRY_POINT_NAME
import dev.emwi.zzz.kshader.core.ir.AssignmentOperator
import dev.emwi.zzz.kshader.core.ir.BinaryOperator
import dev.emwi.zzz.kshader.core.ir.GlobalConstant
import dev.emwi.zzz.kshader.core.ir.InputBinding
import dev.emwi.zzz.kshader.core.ir.ShaderFunction
import dev.emwi.zzz.kshader.core.ir.ShaderInput
import dev.emwi.zzz.kshader.core.ir.ShaderProgram
import dev.emwi.zzz.kshader.core.ir.ShaderStage
import dev.emwi.zzz.kshader.core.ir.UnaryOperator
import dev.emwi.zzz.kshader.core.ir.expression.AssignableExpression
import dev.emwi.zzz.kshader.core.ir.expression.Binary
import dev.emwi.zzz.kshader.core.ir.expression.BoolConstant
import dev.emwi.zzz.kshader.core.ir.expression.BuiltinCall
import dev.emwi.zzz.kshader.core.ir.expression.Conditional
import dev.emwi.zzz.kshader.core.ir.expression.ConstructorCall
import dev.emwi.zzz.kshader.core.ir.expression.Conversion
import dev.emwi.zzz.kshader.core.ir.expression.Expression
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
import dev.emwi.zzz.kshader.core.ir.statement.ElseBranch
import dev.emwi.zzz.kshader.core.ir.statement.ExpressionStatement
import dev.emwi.zzz.kshader.core.ir.statement.ForLoop
import dev.emwi.zzz.kshader.core.ir.statement.If
import dev.emwi.zzz.kshader.core.ir.statement.Return
import dev.emwi.zzz.kshader.core.ir.statement.Statement
import dev.emwi.zzz.kshader.core.ir.statement.VariableDeclaration
import dev.emwi.zzz.kshader.core.ir.symbol.FunctionSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.GlobalConstantSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.InputSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.LocalSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.ParameterSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.ValueSymbol
import dev.emwi.zzz.kshader.core.ir.type.ChildShaderType
import dev.emwi.zzz.kshader.core.ir.type.MatrixType
import dev.emwi.zzz.kshader.core.ir.type.ScalarType
import dev.emwi.zzz.kshader.core.ir.type.ShaderType
import dev.emwi.zzz.kshader.core.ir.type.UnitType
import dev.emwi.zzz.kshader.core.ir.type.VectorType
import org.jetbrains.kotlin.ir.IrElement
import org.jetbrains.kotlin.ir.IrStatement
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrConstructor
import org.jetbrains.kotlin.ir.declarations.IrDeclaration
import org.jetbrains.kotlin.ir.declarations.IrDeclarationWithName
import org.jetbrains.kotlin.ir.declarations.IrEnumEntry
import org.jetbrains.kotlin.ir.declarations.IrField
import org.jetbrains.kotlin.ir.declarations.IrFunction
import org.jetbrains.kotlin.ir.declarations.IrParameterKind
import org.jetbrains.kotlin.ir.declarations.IrProperty
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.declarations.IrValueDeclaration
import org.jetbrains.kotlin.ir.declarations.IrVariable
import org.jetbrains.kotlin.ir.expressions.IrBlock
import org.jetbrains.kotlin.ir.expressions.IrBlockBody
import org.jetbrains.kotlin.ir.expressions.IrBody
import org.jetbrains.kotlin.ir.expressions.IrBreak
import org.jetbrains.kotlin.ir.expressions.IrCall
import org.jetbrains.kotlin.ir.expressions.IrComposite
import org.jetbrains.kotlin.ir.expressions.IrConst
import org.jetbrains.kotlin.ir.expressions.IrConstKind
import org.jetbrains.kotlin.ir.expressions.IrConstructorCall
import org.jetbrains.kotlin.ir.expressions.IrContinue
import org.jetbrains.kotlin.ir.expressions.IrExpression
import org.jetbrains.kotlin.ir.expressions.IrGetEnumValue
import org.jetbrains.kotlin.ir.expressions.IrGetField
import org.jetbrains.kotlin.ir.expressions.IrGetObjectValue
import org.jetbrains.kotlin.ir.expressions.IrGetValue
import org.jetbrains.kotlin.ir.expressions.IrReturn
import org.jetbrains.kotlin.ir.expressions.IrSetField
import org.jetbrains.kotlin.ir.expressions.IrSetValue
import org.jetbrains.kotlin.ir.expressions.IrStatementOrigin
import org.jetbrains.kotlin.ir.expressions.IrTypeOperator
import org.jetbrains.kotlin.ir.expressions.IrTypeOperatorCall
import org.jetbrains.kotlin.ir.expressions.IrWhen
import org.jetbrains.kotlin.ir.expressions.IrWhileLoop
import org.jetbrains.kotlin.ir.symbols.IrFunctionSymbol
import org.jetbrains.kotlin.ir.symbols.IrValueSymbol
import org.jetbrains.kotlin.ir.types.IrType
import org.jetbrains.kotlin.ir.types.classOrNull
import org.jetbrains.kotlin.ir.types.isBoolean
import org.jetbrains.kotlin.ir.types.isDouble
import org.jetbrains.kotlin.ir.types.isFloat
import org.jetbrains.kotlin.ir.types.isInt
import org.jetbrains.kotlin.ir.types.isUnit
import org.jetbrains.kotlin.ir.util.fqNameWhenAvailable
import org.jetbrains.kotlin.ir.util.getAnnotation
import org.jetbrains.kotlin.ir.util.primaryConstructor
import org.jetbrains.kotlin.ir.util.properties
import org.jetbrains.kotlin.name.FqName

/**
 * Maps a Kotlin IR [IrClass] annotated with `@Shader` into a resolved [ShaderProgram] IR.
 *
 * Assumes frontend (FIR) validation has already rejected unsupported Kotlin constructs.
 */
@OptIn(InternalKShaderApi::class)
class KotlinToShaderIRMapper(
    private val entryPointName: String = SHADER_ENTRY_POINT_NAME,
) {
    private var nextSymbolId = 1

    private lateinit var shaderClass: IrClass

    private val inputSymbols = mutableMapOf<String, InputSymbol>()
    private val globalConstantSymbols = mutableMapOf<String, GlobalConstantSymbol>()
    private val propertySymbols = mutableMapOf<IrProperty, ValueSymbol>()
    private val fieldSymbols = mutableMapOf<IrField, ValueSymbol>()
    private val valueSymbols = mutableMapOf<IrValueSymbol, ValueSymbol>()
    private val functionSymbols = mutableMapOf<IrFunctionSymbol, FunctionSymbol>()

    private fun allocateId(): Int = nextSymbolId++

    fun visit(irClass: IrClass): ShaderProgram {
        shaderClass = irClass
        nextSymbolId = 1
        inputSymbols.clear()
        globalConstantSymbols.clear()
        propertySymbols.clear()
        fieldSymbols.clear()
        valueSymbols.clear()
        functionSymbols.clear()

        val inputs = collectInputs(irClass)
        val constants = collectGlobalConstants(irClass)
        val irFunctions = collectShaderFunctions(irClass)

        // Register all class-local function signatures first so forward/mutual calls resolve.
        for (fn in irFunctions) {
            val returnType = mapShaderType(fn.returnType)
            val symbol = FunctionSymbol(allocateId(), fn.name.asString(), returnType)
            functionSymbols[fn.symbol] = symbol
        }

        val shaderFunctions = irFunctions.map { mapFunction(it) }
        val entryFunction = shaderFunctions.firstOrNull { it.symbol.name == entryPointName }
            ?: error("Shader class '${irClass.name}' does not contain entry point function '$entryPointName'")

        return ShaderProgram(
            name = irClass.name.asString(),
            stage = ShaderStage.FRAGMENT,
            inputs = inputs,
            constants = constants,
            functions = shaderFunctions,
            entryPoint = entryFunction.symbol,
        )
    }

    private fun collectInputs(irClass: IrClass): List<ShaderInput> {
        val constructor = irClass.primaryConstructor ?: return emptyList()
        val valueParams = constructor.parameters.filter { it.kind == IrParameterKind.Regular }
        if (valueParams.isEmpty()) return emptyList()

        val inputs = mutableListOf<ShaderInput>()
        val propertiesByName = irClass.properties.associateBy { it.name.asString() }

        for (param in valueParams) {
            val name = param.name.asString()
            val type = mapShaderType(param.type)
            val symbol = InputSymbol(allocateId(), name, type)
            inputSymbols[name] = symbol
            valueSymbols[param.symbol] = symbol

            val property = propertiesByName[name]
            if (property != null) {
                propertySymbols[property] = symbol
                property.backingField?.let { fieldSymbols[it] = symbol }
            }

            inputs += ShaderInput(
                symbol = symbol,
                binding = InputBinding(name = name),
            )
        }
        return inputs
    }

    private fun collectGlobalConstants(irClass: IrClass): List<GlobalConstant> {
        val constructorParamNames = irClass.primaryConstructor
            ?.parameters
            ?.filter { it.kind == IrParameterKind.Regular }
            ?.map { it.name.asString() }
            ?.toSet()
            .orEmpty()

        val constants = mutableListOf<GlobalConstant>()
        for (property in irClass.properties) {
            if (property.isVar) continue
            val name = property.name.asString()
            if (name in constructorParamNames) continue
            val backingField = property.backingField ?: continue
            val initializerExpr = backingField.initializer?.expression ?: continue

            val type = mapShaderType(backingField.type)
            val mappedInitializer = mapExpression(initializerExpr)
            val symbol = GlobalConstantSymbol(allocateId(), name, type)

            globalConstantSymbols[name] = symbol
            propertySymbols[property] = symbol
            fieldSymbols[backingField] = symbol

            constants += GlobalConstant(
                symbol = symbol,
                initializer = mappedInitializer,
            )
        }
        return constants
    }

    private fun collectShaderFunctions(irClass: IrClass): List<IrSimpleFunction> {
        return irClass.declarations
            .filterIsInstance<IrSimpleFunction>()
            .filter { fn ->
                !fn.isFakeOverride &&
                    fn.correspondingPropertySymbol == null &&
                    fn.origin.toString() != "GENERATED_DATA_CLASS_MEMBER" &&
                    fn.name.asString() !in IGNORED_CLASS_FUNCTIONS
            }
    }

    private fun mapFunction(fn: IrSimpleFunction): ShaderFunction {
        val fnSymbol = functionSymbols.getValue(fn.symbol)
        val savedValues = valueSymbols.toMap()
        try {
            val regularParams = fn.parameters.filter { it.kind == IrParameterKind.Regular }
            val shaderParams = regularParams.map { param ->
                val paramSymbol = ParameterSymbol(
                    id = allocateId(),
                    name = param.name.asString(),
                    type = mapShaderType(param.type),
                )
                valueSymbols[param.symbol] = paramSymbol
                paramSymbol
            }

            val body = fn.body?.let { mapBody(it) } ?: Block.Empty
            return ShaderFunction(
                symbol = fnSymbol,
                parameters = shaderParams,
                body = body,
            )
        } finally {
            valueSymbols.clear()
            valueSymbols.putAll(savedValues)
        }
    }

    private fun mapBody(body: IrBody): Block {
        return when (body) {
            is IrBlockBody -> Block(body.statements.flatMap { mapStatementToList(it) })
            else -> error("Unsupported IR body kind: ${body::class.simpleName}")
        }
    }

    private fun mapStatementToList(statement: IrStatement): List<Statement> {
        return when (statement) {
            is IrVariable -> {
                val type = mapShaderType(statement.type)
                val symbol = LocalSymbol(
                    id = allocateId(),
                    name = statement.name.asString(),
                    type = type,
                    mutable = statement.isVar,
                )
                valueSymbols[statement.symbol] = symbol
                val initializer = statement.initializer
                    ?: error("Local shader variable '${statement.name}' must have an initializer")
                listOf(VariableDeclaration(symbol = symbol, initializer = mapExpression(initializer)))
            }

            is IrSetValue -> {
                val targetSymbol = resolveValueSymbol(statement.symbol)
                listOf(
                    Assignment(
                        target = Reference(targetSymbol),
                        operator = AssignmentOperator.ASSIGN,
                        value = mapExpression(statement.value),
                    ),
                )
            }

            is IrSetField -> {
                val targetSymbol = fieldSymbols[statement.symbol.owner]
                    ?: error("Unsupported field assignment to '${statement.symbol.owner.name}'")
                listOf(
                    Assignment(
                        target = Reference(targetSymbol),
                        operator = AssignmentOperator.ASSIGN,
                        value = mapExpression(statement.value),
                    ),
                )
            }

            is IrReturn -> {
                val value = statement.value
                val mappedValue = if (value.type.isUnit()) null else mapExpression(value)
                listOf(Return(value = mappedValue))
            }

            is IrWhen -> listOf(mapWhenStatement(statement))

            is IrBreak -> listOf(Break())

            is IrContinue -> listOf(Continue())

            is IrComposite -> statement.statements.flatMap { mapStatementToList(it) }

            is IrBlock -> {
                if (statement.origin == IrStatementOrigin.FOR_LOOP) {
                    listOf(mapForLoopBlock(statement))
                } else {
                    listOf(Block(statement.statements.flatMap { mapStatementToList(it) }))
                }
            }

            is IrCall -> listOf(mapCallStatement(statement))

            is IrExpression -> listOf(ExpressionStatement(mapExpression(statement)))

            else -> error("Unsupported IR statement: ${statement::class.simpleName}")
        }
    }

    private fun mapForLoopBlock(block: IrBlock): ForLoop {
        // Kotlin lowers `for (i in start until end) { ... }` or `for (i in start..end) { ... }` to:
        //   VAR iterator = range.iterator()
        //   WHILE origin=FOR_LOOP_INNER_WHILE condition=iterator.hasNext()
        //     BLOCK { VAR i = iterator.next(); <body statements> }
        val iterVar = block.statements.firstOrNull() as? IrVariable
            ?: error("Unsupported for-loop IR shape: missing iterator variable")
        val whileLoop = block.statements.getOrNull(1) as? IrWhileLoop
            ?: error("Unsupported for-loop IR shape: missing inner while loop")

        val iterCall = iterVar.initializer as? IrCall
            ?: error("Unsupported for-loop range initializer: ${iterVar.initializer?.let { it::class.simpleName }}")
        val rangeExpr = extractReceiverExpressionRaw(iterCall) as? IrCall
            ?: error("Unsupported for-loop range expression; only `start until end` and `start..end` are supported")

        val rangeFnName = rangeExpr.symbol.owner.name.asString()
        val isExclusive = when (rangeFnName) {
            "rangeUntil", "until" -> true
            "rangeTo" -> false
            else -> error("Unsupported for-loop range function '$rangeFnName'")
        }
        val startIr = extractReceiverExpressionRaw(rangeExpr)
            ?: error("Range expression '$rangeFnName' requires a start value")
        val endIr = extractRegularArguments(rangeExpr).singleOrNull()
            ?: error("Range expression '$rangeFnName' requires an end value")

        val bodyBlock = whileLoop.body as? IrBlock
            ?: error("Unsupported for-loop body: expected IrBlock")
        val loopVarDecl = bodyBlock.statements.firstOrNull() as? IrVariable
            ?: error("Unsupported for-loop body: missing loop variable declaration")

        val loopSymbol = LocalSymbol(
            id = allocateId(),
            name = loopVarDecl.name.asString(),
            type = ScalarType.INT,
            mutable = true,
        )

        val savedValues = valueSymbols.toMap()
        try {
            valueSymbols[loopVarDecl.symbol] = loopSymbol
            val mappedBody = bodyBlock.statements.drop(1).flatMap { mapStatementToList(it) }
            val startExpr = mapExpression(startIr)
            val endExpr = mapExpression(endIr)
            val condOp = if (isExclusive) BinaryOperator.LESS else BinaryOperator.LESS_EQUAL
            return ForLoop(
                initializer = VariableDeclaration(loopSymbol, startExpr),
                condition = Binary(Reference(loopSymbol), condOp, endExpr, ScalarType.BOOL),
                step = Assignment(Reference(loopSymbol), AssignmentOperator.ADD, IntConstant(1)),
                body = Block(mappedBody),
            )
        } finally {
            valueSymbols.clear()
            valueSymbols.putAll(savedValues)
        }
    }

    private fun mapCallStatement(call: IrCall): Statement {
        val callee = call.symbol.owner
        // Compound assignment helpers (e.g. plusAssign, minusAssign, timesAssign, divAssign)
        val compoundOp = when (callee.name.asString()) {
            "plusAssign" -> AssignmentOperator.ADD
            "minusAssign" -> AssignmentOperator.SUBTRACT
            "timesAssign" -> AssignmentOperator.MULTIPLY
            "divAssign" -> AssignmentOperator.DIVIDE
            else -> null
        }
        if (compoundOp != null) {
            val receiver = extractReceiverExpression(call)
                ?: error("Compound assignment '${callee.name}' requires a target")
            val valueArg = extractRegularArguments(call).singleOrNull()
                ?: error("Compound assignment '${callee.name}' expects one argument")
            return Assignment(
                target = receiver as? AssignableExpression
                    ?: error("Compound assignment target must be assignable"),
                operator = compoundOp,
                value = mapExpression(valueArg),
            )
        }

        // Swizzle setter (e.g. extension property setter annotated with @ShaderSwizzle)
        readSwizzleComponents(callee)?.let { components ->
            val receiver = extractReceiverExpression(call)
                ?: error("Swizzle setter '${callee.name}' requires a receiver")
            val valueArg = extractRegularArguments(call).singleOrNull()
                ?: error("Swizzle setter '${callee.name}' expects exactly one value argument")
            return Assignment(
                target = Swizzle(receiver = receiver, components = components),
                operator = AssignmentOperator.ASSIGN,
                value = mapExpression(valueArg),
            )
        }

        // Index setter (e.g. vector[i] = v or matrix[c] = v)
        if (isIndexSetCall(callee)) {
            val receiver = extractReceiverExpression(call)
                ?: error("Index setter '${callee.name}' requires a receiver")
            val args = extractRegularArguments(call)
            require(args.size == 2) { "Index setter '${callee.name}' expects index and value arguments" }
            return Assignment(
                target = IndexAccess(receiver = receiver, index = mapExpression(args[0])),
                operator = AssignmentOperator.ASSIGN,
                value = mapExpression(args[1]),
            )
        }

        return ExpressionStatement(mapCallExpression(call))
    }

    private fun mapWhenStatement(whenExpr: IrWhen): If {
        val branches = whenExpr.branches
        require(branches.isNotEmpty()) { "Empty when/if expression" }

        val lastBranch = branches.last()
        val lastCondition = lastBranch.condition
        val hasElse = lastCondition is IrConst && lastCondition.value == true
        val conditionalBranches = if (hasElse) branches.dropLast(1) else branches
        require(conditionalBranches.isNotEmpty()) { "when/if requires at least one conditional branch" }

        var elseBranch: ElseBranch? = if (hasElse) {
            toBlock(lastBranch.result)
        } else {
            null
        }

        for (index in conditionalBranches.lastIndex downTo 1) {
            val branch = conditionalBranches[index]
            elseBranch = If(
                condition = mapExpression(branch.condition),
                thenBlock = toBlock(branch.result),
                elseBranch = elseBranch,
            )
        }

        val first = conditionalBranches.first()
        return If(
            condition = mapExpression(first.condition),
            thenBlock = toBlock(first.result),
            elseBranch = elseBranch,
        )
    }

    private fun toBlock(expression: IrExpression): Block {
        return when (expression) {
            is IrBlock -> Block(expression.statements.flatMap { mapStatementToList(it) })
            is IrComposite -> Block(expression.statements.flatMap { mapStatementToList(it) })
            is IrWhen -> Block(listOf(mapWhenStatement(expression)))
            else -> Block(mapStatementToList(expression))
        }
    }

    private fun mapExpression(expression: IrExpression): Expression {
        return when (expression) {
            is IrConst -> mapConstant(expression)

            is IrGetValue -> Reference(resolveValueSymbol(expression.symbol))

            is IrGetField -> {
                val symbol = fieldSymbols[expression.symbol.owner]
                    ?: error("Unsupported field read '${expression.symbol.owner.name}'")
                Reference(symbol)
            }

            is IrConstructorCall -> mapConstructorCall(expression)

            is IrCall -> mapCallExpression(expression)

            is IrWhen -> mapWhenExpression(expression)

            is IrTypeOperatorCall -> mapTypeOperatorCall(expression)

            is IrBlock -> {
                val last = expression.statements.lastOrNull() as? IrExpression
                    ?: error("Expression block must end with an expression")
                mapExpression(last)
            }

            is IrComposite -> {
                val last = expression.statements.lastOrNull() as? IrExpression
                    ?: error("Expression composite must end with an expression")
                mapExpression(last)
            }

            else -> error("Unsupported IR expression: ${expression::class.simpleName}")
        }
    }

    private fun mapConstant(const: IrConst): Expression {
        return when (const.kind) {
            IrConstKind.Boolean -> BoolConstant(const.value as Boolean)
            IrConstKind.Int -> IntConstant(const.value as Int)
            IrConstKind.Double -> FloatConstant((const.value as Double).toFloat())
            IrConstKind.Float -> HalfConstant(const.value as Float)
            else -> error("Unsupported shader constant kind: ${const.kind} (${const.value})")
        }
    }

    private fun mapConstructorCall(call: IrConstructorCall): Expression {
        val constructedClass = call.type.classOrNull?.owner
            ?: error("Constructor call has no class type: ${call.type}")
        val shaderType = readIntrinsicType(constructedClass)
            ?: error("Constructor call to non-intrinsic type '${constructedClass.fqNameWhenAvailable}' is not allowed in shaders")
        val args = extractRegularArguments(call).map { mapExpression(it) }
        return ConstructorCall(type = shaderType, arguments = args)
    }

    private fun mapCallExpression(call: IrCall): Expression {
        val callee = call.symbol.owner

        // 1. Property getter for a uniform / global constant on this shader class.
        callee.correspondingPropertySymbol?.owner?.let { property ->
            if (isOwnedByShaderClass(property)) {
                val symbol = propertySymbols[property]
                    ?: error("Unknown shader class property '${property.name}'")
                return Reference(symbol)
            }
        }

        // 2. Swizzle getter (typically an extension property getter annotated with @ShaderSwizzle).
        readSwizzleComponents(callee)?.let { components ->
            val receiver = extractReceiverExpression(call)
                ?: error("Swizzle getter '${callee.name}' requires a receiver")
            return Swizzle(receiver = receiver, components = components)
        }

        // 3. Built-in call annotated with @ShaderIntrinsic(Builtin.*).
        readShaderIntrinsic(callee)?.let { builtin ->
            val args = mutableListOf<Expression>()
            if (builtin == Builtin.EVAL) {
                val receiver = extractReceiverExpression(call)
                    ?: error("Builtin.EVAL requires a child shader receiver")
                args += receiver
            }
            args += extractRegularArguments(call).map { mapExpression(it) }
            return BuiltinCall(
                builtin = builtin,
                arguments = args,
                type = mapShaderType(call.type),
            )
        }

        // 4. Operator annotated with @ShaderOperator.
        readShaderOperator(callee)?.let { operatorName ->
            return mapAnnotatedOperator(call, operatorName)
        }

        // 5. Function declared inside this shader class.
        functionSymbols[callee.symbol]?.let { fnSymbol ->
            val args = extractRegularArguments(call).map { mapExpression(it) }
            return FunctionCall(function = fnSymbol, arguments = args)
        }

        // 6. Standard Kotlin primitive / intrinsic operators & numeric conversions.
        mapBuiltinKotlinOperator(call)?.let { return it }

        error("Call to '${callee.fqNameWhenAvailable ?: callee.name}' is not allowed inside shader '${shaderClass.name}'")
    }

    private fun mapAnnotatedOperator(call: IrCall, operatorName: String): Expression {
        val receiver = extractReceiverExpression(call)
        val args = extractRegularArguments(call).map { mapExpression(it) }
        val resultType = mapShaderType(call.type)

        return when (operatorName) {
            "PLUS" -> if (args.isEmpty() && receiver != null) {
                Unary(UnaryOperator.PLUS, receiver, resultType)
            } else {
                Binary(requireNotNull(receiver), BinaryOperator.ADD, args.single(), resultType)
            }
            "MINUS" -> if (args.isEmpty() && receiver != null) {
                Unary(UnaryOperator.NEGATE, receiver, resultType)
            } else {
                Binary(requireNotNull(receiver), BinaryOperator.SUBTRACT, args.single(), resultType)
            }
            "NOT" -> Unary(UnaryOperator.NOT, requireNotNull(receiver), resultType)
            "TIMES" -> Binary(requireNotNull(receiver), BinaryOperator.MULTIPLY, args.single(), resultType)
            "DIV" -> Binary(requireNotNull(receiver), BinaryOperator.DIVIDE, args.single(), resultType)
            "REM" -> Binary(requireNotNull(receiver), BinaryOperator.REMAINDER, args.single(), resultType)
            "LESS" -> Binary(requireNotNull(receiver), BinaryOperator.LESS, args.single(), resultType)
            "LESS_EQUAL" -> Binary(requireNotNull(receiver), BinaryOperator.LESS_EQUAL, args.single(), resultType)
            "GREATER" -> Binary(requireNotNull(receiver), BinaryOperator.GREATER, args.single(), resultType)
            "GREATER_EQUAL" -> Binary(requireNotNull(receiver), BinaryOperator.GREATER_EQUAL, args.single(), resultType)
            "EQUAL" -> Binary(requireNotNull(receiver), BinaryOperator.EQUAL, args.single(), resultType)
            "NOT_EQUAL" -> Binary(requireNotNull(receiver), BinaryOperator.NOT_EQUAL, args.single(), resultType)
            "AND" -> Binary(requireNotNull(receiver), BinaryOperator.AND, args.single(), resultType)
            "OR" -> Binary(requireNotNull(receiver), BinaryOperator.OR, args.single(), resultType)
            "GET" -> IndexAccess(requireNotNull(receiver), args.single())
            else -> error("Unsupported @ShaderOperator value: '$operatorName'")
        }
    }

    private fun mapBuiltinKotlinOperator(call: IrCall): Expression? {
        val callee = call.symbol.owner
        val name = callee.name.asString()
        val fqName = callee.fqNameWhenAvailable?.asString().orEmpty()
        val receiver = extractReceiverExpression(call)
        val args = extractRegularArguments(call).map { mapExpression(it) }
        val resultType = if (call.type.isUnit()) UnitType else runCatching { mapShaderType(call.type) }.getOrNull()

        // IrBuiltIns comparisons/equality/logical-not
        when (name) {
            "EQEQ" -> if (args.size == 2) return Binary(args[0], BinaryOperator.EQUAL, args[1], ScalarType.BOOL)
            "less" -> if (args.size == 2) return Binary(args[0], BinaryOperator.LESS, args[1], ScalarType.BOOL)
            "lessOrEqual" -> if (args.size == 2) return Binary(args[0], BinaryOperator.LESS_EQUAL, args[1], ScalarType.BOOL)
            "greater" -> if (args.size == 2) return Binary(args[0], BinaryOperator.GREATER, args[1], ScalarType.BOOL)
            "greaterOrEqual" -> if (args.size == 2) return Binary(args[0], BinaryOperator.GREATER_EQUAL, args[1], ScalarType.BOOL)
            "NOT" -> if (args.size == 1) return Unary(UnaryOperator.NOT, args[0], ScalarType.BOOL)
        }

        // Only allow standard Kotlin primitive methods without @ShaderOperator.
        val isKotlinPrimitiveMember = fqName.startsWith("kotlin.Int.") ||
            fqName.startsWith("kotlin.Float.") ||
            fqName.startsWith("kotlin.Double.") ||
            fqName.startsWith("kotlin.Boolean.")
        if (!isKotlinPrimitiveMember || receiver == null) return null

        val type = resultType ?: error("Unsupported return type '${call.type}' for '$fqName'")
        return when (name) {
            "plus" -> Binary(receiver, BinaryOperator.ADD, args.single(), type)
            "minus" -> Binary(receiver, BinaryOperator.SUBTRACT, args.single(), type)
            "times" -> Binary(receiver, BinaryOperator.MULTIPLY, args.single(), type)
            "div" -> Binary(receiver, BinaryOperator.DIVIDE, args.single(), type)
            "rem" -> Binary(receiver, BinaryOperator.REMAINDER, args.single(), type)
            "unaryPlus" -> Unary(UnaryOperator.PLUS, receiver, type)
            "unaryMinus" -> Unary(UnaryOperator.NEGATE, receiver, type)
            "not" -> Unary(UnaryOperator.NOT, receiver, type)
            "toInt" -> Conversion(receiver, ScalarType.INT)
            "toDouble" -> Conversion(receiver, ScalarType.FLOAT)
            "toFloat" -> Conversion(receiver, ScalarType.HALF)
            else -> null
        }
    }

    private fun mapWhenExpression(whenExpr: IrWhen): Expression {
        val branches = whenExpr.branches
        require(branches.size == 2) {
            "Only binary conditional (if/else) and short-circuit boolean expressions are supported"
        }
        val cond = mapExpression(branches[0].condition)
        val whenTrue = mapExpression(branches[0].result)
        val whenFalse = mapExpression(branches[1].result)

        // Kotlin lowers `a && b` to `if (a) b else false` and `a || b` to `if (a) true else b`.
        if (whenFalse is BoolConstant && !whenFalse.value && cond.type == ScalarType.BOOL && whenTrue.type == ScalarType.BOOL) {
            return Binary(cond, BinaryOperator.AND, whenTrue, ScalarType.BOOL)
        }
        if (whenTrue is BoolConstant && whenTrue.value && cond.type == ScalarType.BOOL && whenFalse.type == ScalarType.BOOL) {
            return Binary(cond, BinaryOperator.OR, whenFalse, ScalarType.BOOL)
        }

        return Conditional(
            condition = cond,
            whenTrue = whenTrue,
            whenFalse = whenFalse,
            type = mapShaderType(whenExpr.type),
        )
    }

    private fun mapTypeOperatorCall(call: IrTypeOperatorCall): Expression {
        return when (call.operator) {
            IrTypeOperator.IMPLICIT_CAST,
            IrTypeOperator.IMPLICIT_COERCION_TO_UNIT,
            IrTypeOperator.CAST,
            -> mapExpression(call.argument)
            else -> error("Unsupported type operator: ${call.operator}")
        }
    }

    private fun mapShaderType(type: IrType): ShaderType {
        return when {
            type.isBoolean() -> ScalarType.BOOL
            type.isInt() -> ScalarType.INT
            type.isDouble() -> ScalarType.FLOAT
            type.isFloat() -> ScalarType.HALF
            type.isUnit() -> UnitType
            else -> {
                val irClass = type.classOrNull?.owner
                    ?: error("Unsupported non-class shader type: $type")
                readIntrinsicType(irClass)
                    ?: error("Type '${irClass.fqNameWhenAvailable ?: irClass.name}' is not a valid shader type")
            }
        }
    }

    private fun resolveValueSymbol(symbol: IrValueSymbol): ValueSymbol {
        valueSymbols[symbol]?.let { return it }
        val owner = symbol.owner
        // Fallback for `this.<uniform>` or class receiver is handled explicitly in callers.
        error("Unknown value reference '${owner.name}' in shader '${shaderClass.name}'")
    }

    private fun extractReceiverExpressionRaw(call: IrCall): IrExpression? {
        val receiverParam = call.symbol.owner.parameters.firstOrNull {
            it.kind == IrParameterKind.ExtensionReceiver || it.kind == IrParameterKind.DispatchReceiver
        } ?: return null
        return call.arguments[receiverParam.indexInParameters]
    }

    private fun extractReceiverExpression(call: IrCall): Expression? {
        val receiverParam = call.symbol.owner.parameters.firstOrNull {
            it.kind == IrParameterKind.ExtensionReceiver || it.kind == IrParameterKind.DispatchReceiver
        } ?: return null
        val receiverArg = call.arguments[receiverParam.indexInParameters] ?: return null

        // Ignore implicit `this` of the enclosing shader class when calling member helpers/operators.
        if (receiverArg is IrGetValue && receiverArg.symbol.owner == shaderClass.thisReceiver) {
            return null
        }
        return mapExpression(receiverArg)
    }

    private fun extractRegularArguments(call: IrCall): List<IrExpression> {
        return call.symbol.owner.parameters
            .filter { it.kind == IrParameterKind.Regular }
            .mapNotNull { call.arguments[it.indexInParameters] }
    }

    private fun extractRegularArguments(call: IrConstructorCall): List<IrExpression> {
        return call.symbol.owner.parameters
            .filter { it.kind == IrParameterKind.Regular }
            .mapNotNull { call.arguments[it.indexInParameters] }
    }

    private fun isOwnedByShaderClass(declaration: IrDeclaration): Boolean {
        return declaration.parent == shaderClass
    }

    private fun readShaderIntrinsic(function: IrSimpleFunction): Builtin? {
        val annotation = function.getAnnotation(SHADER_INTRINSIC_FQ)
            ?: function.correspondingPropertySymbol?.owner?.getAnnotation(SHADER_INTRINSIC_FQ)
            ?: return null
        val entryName = extractEnumEntryName(annotation.arguments.firstOrNull()) ?: return null
        return Builtin.entries.firstOrNull { it.name == entryName }
            ?: error("Unknown Builtin entry '$entryName' in @ShaderIntrinsic on '${function.name}'")
    }

    private fun readIntrinsicType(irClass: IrClass): ShaderType? {
        val annotation = irClass.getAnnotation(SHADER_INTRINSIC_TYPE_FQ) ?: return null
        val entryName = extractEnumEntryName(annotation.arguments.firstOrNull()) ?: return null
        return INTRINSIC_TYPE_MAP[entryName]
            ?: error("Unknown IntrinsicType '$entryName' in @ShaderIntrinsicType on '${irClass.name}'")
    }

    private fun readShaderOperator(function: IrSimpleFunction): String? {
        val annotation = function.getAnnotation(SHADER_OPERATOR_FQ) ?: return null
        val arg = annotation.arguments.firstOrNull()
        return extractEnumEntryName(arg) ?: (arg as? IrConst)?.value as? String
    }

    private fun readSwizzleComponents(function: IrSimpleFunction): List<VectorComponent>? {
        val annotation = function.getAnnotation(SHADER_SWIZZLE_FQ)
            ?: function.correspondingPropertySymbol?.owner?.getAnnotation(SHADER_SWIZZLE_FQ)
            ?: return null
        val raw = ((annotation.arguments.firstOrNull() as? IrConst)?.value as? String)
            ?: error("@ShaderSwizzle on '${function.name}' must specify a string component mask")
        require(raw.length in 1..4) { "Invalid swizzle mask '$raw' on '${function.name}'" }
        return raw.map { ch ->
            when (ch) {
                'x', 'r', 's' -> VectorComponent.X
                'y', 'g', 't' -> VectorComponent.Y
                'z', 'b', 'p' -> VectorComponent.Z
                'w', 'a', 'q' -> VectorComponent.W
                else -> error("Invalid swizzle component '$ch' in '$raw' on '${function.name}'")
            }
        }
    }

    private fun isIndexSetCall(function: IrSimpleFunction): Boolean {
        val op = readShaderOperator(function)
        return op == "SET"
    }

    private fun extractEnumEntryName(arg: IrElement?): String? {
        return (arg as? IrGetEnumValue)?.symbol?.owner?.name?.asString()
    }

    companion object {
        private val SHADER_INTRINSIC_FQ = FqName("dev.emwi.zzz.kshader.common.annotation.ShaderIntrinsic")
        private val SHADER_INTRINSIC_TYPE_FQ = FqName("dev.emwi.zzz.kshader.common.annotation.ShaderIntrinsicType")
        private val SHADER_OPERATOR_FQ = FqName("dev.emwi.zzz.kshader.common.annotation.ShaderOperator")
        private val SHADER_SWIZZLE_FQ = FqName("dev.emwi.zzz.kshader.common.annotation.ShaderSwizzle")

        private val IGNORED_CLASS_FUNCTIONS = setOf("equals", "hashCode", "toString")

        private val INTRINSIC_TYPE_MAP: Map<String, ShaderType> = mapOf(
            "BOOL2" to VectorType(ScalarType.BOOL, 2),
            "BOOL3" to VectorType(ScalarType.BOOL, 3),
            "BOOL4" to VectorType(ScalarType.BOOL, 4),
            "INT2" to VectorType(ScalarType.INT, 2),
            "INT3" to VectorType(ScalarType.INT, 3),
            "INT4" to VectorType(ScalarType.INT, 4),
            "FLOAT2" to VectorType(ScalarType.FLOAT, 2),
            "FLOAT3" to VectorType(ScalarType.FLOAT, 3),
            "FLOAT4" to VectorType(ScalarType.FLOAT, 4),
            "HALF2" to VectorType(ScalarType.HALF, 2),
            "HALF3" to VectorType(ScalarType.HALF, 3),
            "HALF4" to VectorType(ScalarType.HALF, 4),
            "FLOAT2X2" to MatrixType(ScalarType.FLOAT, 2, 2),
            "FLOAT2X3" to MatrixType(ScalarType.FLOAT, 2, 3),
            "FLOAT2X4" to MatrixType(ScalarType.FLOAT, 2, 4),
            "FLOAT3X2" to MatrixType(ScalarType.FLOAT, 3, 2),
            "FLOAT3X3" to MatrixType(ScalarType.FLOAT, 3, 3),
            "FLOAT3X4" to MatrixType(ScalarType.FLOAT, 3, 4),
            "FLOAT4X2" to MatrixType(ScalarType.FLOAT, 4, 2),
            "FLOAT4X3" to MatrixType(ScalarType.FLOAT, 4, 3),
            "FLOAT4X4" to MatrixType(ScalarType.FLOAT, 4, 4),
            "HALF2X2" to MatrixType(ScalarType.HALF, 2, 2),
            "HALF2X3" to MatrixType(ScalarType.HALF, 2, 3),
            "HALF2X4" to MatrixType(ScalarType.HALF, 2, 4),
            "HALF3X2" to MatrixType(ScalarType.HALF, 3, 2),
            "HALF3X3" to MatrixType(ScalarType.HALF, 3, 3),
            "HALF3X4" to MatrixType(ScalarType.HALF, 3, 4),
            "HALF4X2" to MatrixType(ScalarType.HALF, 4, 2),
            "HALF4X3" to MatrixType(ScalarType.HALF, 4, 3),
            "HALF4X4" to MatrixType(ScalarType.HALF, 4, 4),
            "CHILD_SHADER" to ChildShaderType,
        )
    }
}

fun IrClass.toShaderIr(entryPointName: String = SHADER_ENTRY_POINT_NAME): ShaderProgram {
    return KotlinToShaderIRMapper(entryPointName).visit(this)
}
