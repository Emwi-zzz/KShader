package dev.emwi.zzz.kshader.core.visitor

abstract class ShaderAstVisitor<T> {
    internal fun execute(node: dev.emwi.zzz.kshader.core.ast.statement.Statement): Unit = when (node) {
        is dev.emwi.zzz.kshader.core.ast.statement.FunctionDeclaration -> visitFunctionDeclaration(node)
        is dev.emwi.zzz.kshader.core.ast.statement.Return -> visitReturn(node)
        is dev.emwi.zzz.kshader.core.ast.statement.UniformDeclaration -> visitUniformDeclaration(node)
        is dev.emwi.zzz.kshader.core.ast.statement.VarAssignment -> visitVarAssignment(node)
        is dev.emwi.zzz.kshader.core.ast.statement.VarDeclaration -> visitVarDeclaration(node)
        is dev.emwi.zzz.kshader.core.ast.statement.If -> visitIf(node)
        is dev.emwi.zzz.kshader.core.ast.statement.For -> visitFor(node)
        is dev.emwi.zzz.kshader.core.ast.statement.While -> visitWhile(node)
        is dev.emwi.zzz.kshader.core.ast.statement.ExpressionStatement -> visitExpressionStatement(node)
    }

    internal fun evaluate(expression: dev.emwi.zzz.kshader.core.ast.expression.Expression): T = when (expression) {
        is dev.emwi.zzz.kshader.core.ast.expression.FunctionCall -> visitFunctionCall(expression)
        is dev.emwi.zzz.kshader.core.ast.expression.MemberCall -> visitMemberCall(expression)
        is dev.emwi.zzz.kshader.core.ast.expression.Identifier -> visitIdentifier(expression)
        is dev.emwi.zzz.kshader.core.ast.expression.Literal -> visitLiteral(expression)
        is dev.emwi.zzz.kshader.core.ast.expression.BinaryOperator -> visitBinaryOperator(expression)
        is dev.emwi.zzz.kshader.core.ast.expression.UnaryOperator -> visitUnaryOperator(expression)
        is dev.emwi.zzz.kshader.core.ast.expression.FieldAccess -> visitFieldAccess(expression)
        is dev.emwi.zzz.kshader.core.ast.expression.IndexAccess -> visitIndexAccess(expression)
    }

    fun visitBlock(block: dev.emwi.zzz.kshader.core.ast.Block) {
        block.statements.forEach { execute(it) }
    }

    internal abstract fun visitFunctionDeclaration(node: dev.emwi.zzz.kshader.core.ast.statement.FunctionDeclaration)
    internal abstract fun visitReturn(node: dev.emwi.zzz.kshader.core.ast.statement.Return)
    internal abstract fun visitUniformDeclaration(node: dev.emwi.zzz.kshader.core.ast.statement.UniformDeclaration)
    internal abstract fun visitVarAssignment(node: dev.emwi.zzz.kshader.core.ast.statement.VarAssignment)
    internal abstract fun visitIf(node: dev.emwi.zzz.kshader.core.ast.statement.If)
    internal abstract fun visitFor(node: dev.emwi.zzz.kshader.core.ast.statement.For)
    internal abstract fun visitWhile(node: dev.emwi.zzz.kshader.core.ast.statement.While)
    internal abstract fun visitExpressionStatement(node: dev.emwi.zzz.kshader.core.ast.statement.ExpressionStatement)
    internal abstract fun visitVarDeclaration(node: dev.emwi.zzz.kshader.core.ast.statement.VarDeclaration)

    internal abstract fun visitFunctionCall(node: dev.emwi.zzz.kshader.core.ast.expression.FunctionCall): T
    internal abstract fun visitMemberCall(node: dev.emwi.zzz.kshader.core.ast.expression.MemberCall): T
    internal abstract fun visitIdentifier(node: dev.emwi.zzz.kshader.core.ast.expression.Identifier): T
    internal abstract fun visitLiteral(node: dev.emwi.zzz.kshader.core.ast.expression.Literal): T
    internal abstract fun visitBinaryOperator(node: dev.emwi.zzz.kshader.core.ast.expression.BinaryOperator): T
    internal abstract fun visitUnaryOperator(node: dev.emwi.zzz.kshader.core.ast.expression.UnaryOperator): T
    internal abstract fun visitFieldAccess(node: dev.emwi.zzz.kshader.core.ast.expression.FieldAccess): T
    internal abstract fun visitIndexAccess(node: dev.emwi.zzz.kshader.core.ast.expression.IndexAccess): T

    abstract fun getResult(): T
}
