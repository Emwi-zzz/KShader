package dev.emwi.zzz.kshader.plugin.fir.chekers

import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.DeclarationCheckers
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.FirRegularClassChecker
import org.jetbrains.kotlin.fir.analysis.checkers.expression.ExpressionCheckers

class KShaderFirDeclarationCheckers : DeclarationCheckers() {
    override val regularClassCheckers: Set<FirRegularClassChecker> = setOf(
        KShaderFirAnnotationChecker(),
        KShaderFirRecursionChecker(),
    )
}

class KShaderFirExpressionCheckers : ExpressionCheckers() {
}