package dev.emwi.zzz.kshader.common.annotation

import dev.emwi.zzz.kshader.common.Builtin


@Target(
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY,
    AnnotationTarget.CLASS
)
@Retention(AnnotationRetention.BINARY)
@InternalKShaderApi
annotation class ShaderIntrinsic(val builtIn: Builtin)