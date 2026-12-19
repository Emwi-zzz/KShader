# Shader IR

This package contains the typed, target-neutral representation of a shader program.
It has no dependency on Kotlin compiler APIs, Compose, Android, or Skia runtime types.

## Pipeline

```text
@Shader Kotlin class -> compiler-plugin lowering -> ShaderProgram
                                                     |
                                           semantic/target validation
                                                     |
                                            SkSL and AGSL emission
```

Uniform values, `State<T>`, brush behavior, and native effects belong to the runtime and
rendering layers. `ShaderProgram` describes only code and its external input interface.

## Packages

- `type`: semantic scalar, vector, matrix, and opaque types. No backend spellings.
- `symbol`: resolved declaration identities and types. References use symbols, not name lookup.
  `SymbolKey` compares declarations by ID only; names and types are not identity.
- `expression`: typed constants, references, constructors, conversions, calls, swizzles, and access.
- `statement`: blocks, locals, assignments, control flow, loops, and returns.
- `ShaderProgram.kt`: inputs, constants, functions, and the selected entry point.

## Invariants

The compiler plugin is responsible for rejecting unsupported Kotlin syntax. The IR represents
resolved shader semantics, not a direct copy of Kotlin IR.

- Expression types and operator overloads are resolved before emission.
- Function calls point to a selected `FunctionSymbol`.
- Value references point to a `ValueSymbol`; names do not define identity.
- `Swizzle` is used for vector components. `FieldAccess` is reserved for future structs.
- `AssignableExpression` describes syntactic l-values only. Semantic validation must also
  check root mutability and reject duplicated components in swizzle assignments.
- `IndexAccess` currently supports vectors and matrices; array support is deliberately deferred.
- `SourceLocation` is optional diagnostic metadata and must not affect program semantics.
- Data-class copy constructors can break invariants; transformations and backends must validate
  the resulting program instead of treating node constructors as a semantic checker.

The initial model supports scalar/vector math, matrices, constructors, user and built-in calls,
structured conditionals, counted loops, and basic control flow. Arrays, structs, while loops,
and unsigned arithmetic should be added deliberately with corresponding target capabilities.
