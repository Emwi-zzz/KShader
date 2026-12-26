package dev.emwi.zzz.kshader.plugin.fir

import dev.emwi.zzz.kshader.plugin.common.KShaderClassId
import org.jetbrains.kotlin.fir.extensions.predicate.DeclarationPredicate

object KShaderFirPredicates {
    val shaderClass = DeclarationPredicate.create {
        annotated(KShaderClassId.shaderAnnotation.asSingleFqName())
    }
    val shaderPart = DeclarationPredicate.create {
        hasAnnotated(KShaderClassId.shaderAnnotation.asSingleFqName())
    }
}