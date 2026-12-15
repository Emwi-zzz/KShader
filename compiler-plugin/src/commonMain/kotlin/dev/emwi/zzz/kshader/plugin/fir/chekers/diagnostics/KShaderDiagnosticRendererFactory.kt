package dev.emwi.zzz.kshader.plugin.fir.chekers.diagnostics

import org.jetbrains.kotlin.diagnostics.KtDiagnosticFactoryToRendererMap
import org.jetbrains.kotlin.diagnostics.rendering.BaseDiagnosticRendererFactory
import org.jetbrains.kotlin.fir.analysis.diagnostics.FirDiagnosticRenderers

object KShaderDiagnosticRendererFactory : BaseDiagnosticRendererFactory() {
    override val MAP by KtDiagnosticFactoryToRendererMap("KShader"){ map ->
        map.put(
            factory = KShaderFirDiagnostics.WRONG_SHADER_ANNOTATION_TARGET,
            message = "@{0} annotation is only applicable to classes",
            rendererA = FirDiagnosticRenderers.RENDER_TYPE
        )
    }
}