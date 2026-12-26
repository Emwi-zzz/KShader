# KShader

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)

> **Status: Experimental Prototype**  
> KShader is under active development and the API is not yet stable.

**KShader** is a Kotlin Multiplatform **K2 compiler plugin** + runtime + Compose integration for authoring [SkSL (Skia Shading Language)](https://skia.org/docs/user/sksl/) / AGSL shaders directly in type-safe Kotlin classes.

---

## Why KShader?

In Compose Multiplatform (Android, Desktop, JS, WebAssembly), shaders are traditionally written as **raw strings** passed to `RuntimeEffect.makeForShader(...)` or `android.graphics.RuntimeShader(...)`:

- **No compile-time checking:** Typos, invalid swizzles, or type mismatches only fail at runtime.
- **No IDE autocomplete:** No completion for vector/matrix types, swizzles, or math built-ins.
- **Fragile maintenance:** Renaming uniforms or helpers requires manual string edits.

With KShader, you write a regular Kotlin class annotated with `@Shader`:

- **Compile-time safety:** Types, swizzles (`xyzw`, `rgba`, `stpq`), operators, and recursion are validated at compile time (including `RECURSION_NOT_ALLOWED_IN_SHADER`).
- **Compiler-generated SkSL & uniform packing:** The K2 compiler plugin lowers Kotlin IR → `ShaderProgram` IR → SkSL, makes the primary constructor `private`, and generates `Companion.shaderCode` + `Companion.invoke(...)` returning `ShaderEffect`.
- **Zero-recomposition Compose integration:** `Modifier.drawWithShader { ... }` reads Compose `State` in the **draw phase** and caches compiled Skia/Android shaders by `shaderCode` (including nested `ChildShader` uniforms).

---

## Example

```kotlin
@Shader
class TunnelShader(
    val iTime: Float,
    val iResolution: Float2,
) {
    fun f(p: Float3): Double {
        val pz = p.z - iTime * 10.0
        val a = pz * 0.1
        val pxy = p.xy * Float2x2(cos(a), sin(a), -sin(a), cos(a))
        return 0.1 - length(cos(pxy) + sin(Float2(p.y, pz)))
    }

    fun main(fragCoord: Float2): Half4 {
        val d = 0.5 - Float3(fragCoord.xy, 1.0) / iResolution.y
        var p = Float3(0.0)
        for (i in 0 until 32) {
            p = p + d * f(p)
        }
        val col = (sin(p) + Float3(2.0, 5.0, 12.0)) / length(p)
        return Half4(col.x.toFloat(), col.y.toFloat(), col.z.toFloat(), 1.0f)
    }
}

// Use in Compose Multiplatform (Android / Desktop / JS / WasmJs):
Box(
    modifier = Modifier
        .fillMaxSize()
        .drawWithShader {
            TunnelShader(time, Float2(size.width.toDouble(), size.height.toDouble()))
        }
)
```

---

## Live Preview

A live WebAssembly preview running the shader gallery is hosted on **GitHub Pages**:

**[Launch Live Demo](https://emwi-zzz.github.io/KShader/)**

---

## Running Samples Locally

Both samples consume KShader modules from `mavenLocal()`. Publish them first:

```bash
./gradlew publishToMavenLocal
```

### Shader Gallery (`samples/wasm`)
```bash
./gradlew -p samples/wasm wasmJsBrowserDevelopmentRun
```

To build the static distribution:
```bash
./gradlew -p samples/wasm wasmJsBrowserDistribution
```

### Interactive Mandelbrot (`samples/mandelbrot` — Android & Web)
- **Web:** `./gradlew -p samples/mandelbrot wasmJsBrowserDevelopmentRun`
- **Android:** `./gradlew -p samples/mandelbrot installDebug` (or open in Android Studio)

---

## Project Structure

- [`common`](common): Shared annotations (`@Shader`, `@ShaderIntrinsic`, `@ShaderIntrinsicType`, `@ShaderOperator`, `@ShaderSwizzle`), `Builtin` enum, `CompiledShader`, `ShaderEffect`, and `ShaderUniformValue`.
- [`core`](core): `ShaderProgram` IR model and `SkslIrVisitor` (IR → SkSL code generator).
- [`run-time`](run-time): Shader built-in types (`Bool`/`Int`/`Float`/`Half` vectors, `Float2x2..4x4` matrices, `ChildShader`), generated full swizzles, and core math built-in functions.
- [`compiler-plugin`](compiler-plugin): K2 FIR extensions (`KShaderFirDeclarationGenerationExtension`, `KShaderFirStatusTransformerExtension`, annotation & recursion checkers) and IR lowering (`KotlinToShaderIRMapper`, `KShaderIrExtension`).
- [`compose`](compose): Compose Multiplatform integration (`Modifier.drawWithShader`, `shaderOverlay`, `shaderRenderEffect`) backed by Skia (`skiaMain`) and Android AGSL (`androidMain`).
- [`samples/wasm`](samples/wasm): WebAssembly shader gallery (Tunnel, Plasma, Ripple, Metaballs, Checker Warp).
- [`samples/mandelbrot`](samples/mandelbrot): Multiplatform (Android + Web) interactive Mandelbrot explorer.

---

## Running Tests

```bash
# Core IR & SkSL visitor tests
./gradlew :core:test

# Compiler plugin tests (Kotlin -> ShaderProgram IR, FIR diagnostics, box tests)
./gradlew :compiler-plugin:k2420Test
```

---

## License

This project is licensed under the Apache License, Version 2.0. See the [LICENSE](LICENSE) file for details.
