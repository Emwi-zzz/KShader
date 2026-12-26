package dev.emwi.zzz.kshader.common.annotation

@Target(
    AnnotationTarget.PROPERTY,
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
)
@Retention(AnnotationRetention.BINARY)
@InternalKShaderApi
annotation class ShaderSwizzle(val components: String)
