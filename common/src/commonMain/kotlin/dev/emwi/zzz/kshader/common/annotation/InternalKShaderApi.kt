package dev.emwi.zzz.kshader.common.annotation

@Retention(AnnotationRetention.BINARY)
@RequiresOptIn(
    level = RequiresOptIn.Level.ERROR,
    message = "Internal KShader contract, do not use this annotation outside of KShader modules."
)
annotation class InternalKShaderApi