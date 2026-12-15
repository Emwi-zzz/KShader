package dev.emwi.zzz.kshader.plugin.fir

import dev.emwi.zzz.kshader.plugin.fir.chekers.KShaderFirDeclarationCheckers
import dev.emwi.zzz.kshader.plugin.fir.chekers.KShaderFirExpressionCheckers
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.DeclarationCheckers
import org.jetbrains.kotlin.fir.analysis.checkers.expression.ExpressionCheckers
import org.jetbrains.kotlin.fir.analysis.extensions.FirAdditionalCheckersExtension
import org.jetbrains.kotlin.fir.extensions.FirDeclarationPredicateRegistrar

class KShaderFirAdditionalCheckers(
    session: FirSession,
):  FirAdditionalCheckersExtension(session) {
    override fun FirDeclarationPredicateRegistrar.registerPredicates() {
        register(KShaderFirPredicates.shader)
    }

    override val declarationCheckers: DeclarationCheckers = KShaderFirDeclarationCheckers()
    override val expressionCheckers: ExpressionCheckers = KShaderFirExpressionCheckers()
}