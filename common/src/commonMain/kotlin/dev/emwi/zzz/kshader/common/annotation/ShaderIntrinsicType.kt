package dev.emwi.zzz.kshader.common.annotation

@InternalKShaderApi
enum class IntrinsicType {
    BOOL2,
    BOOL3,
    BOOL4,
    INT2,
    INT3,
    INT4,
    FLOAT2,
    FLOAT3,
    FLOAT4,
    HALF2,
    HALF3,
    HALF4,
    FLOAT2X2,
    FLOAT2X3,
    FLOAT2X4,
    FLOAT3X2,
    FLOAT3X3,
    FLOAT3X4,
    FLOAT4X2,
    FLOAT4X3,
    FLOAT4X4,
    HALF2X2,
    HALF2X3,
    HALF2X4,
    HALF3X2,
    HALF3X3,
    HALF3X4,
    HALF4X2,
    HALF4X3,
    HALF4X4,
    CHILD_SHADER,
}

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
@InternalKShaderApi
annotation class ShaderIntrinsicType(val type: IntrinsicType)
