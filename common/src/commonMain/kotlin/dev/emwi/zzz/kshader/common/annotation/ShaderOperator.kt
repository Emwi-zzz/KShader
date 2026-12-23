package dev.emwi.zzz.kshader.common.annotation

@InternalKShaderApi
enum class ShaderOperatorKind {
    PLUS,
    MINUS,
    NOT,
    TIMES,
    DIV,
    REM,
    LESS,
    LESS_EQUAL,
    GREATER,
    GREATER_EQUAL,
    EQUAL,
    NOT_EQUAL,
    AND,
    OR,
    GET,
    SET,
}

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.BINARY)
@InternalKShaderApi
annotation class ShaderOperator(val operator: ShaderOperatorKind)
