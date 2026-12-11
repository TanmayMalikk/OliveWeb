//[app](../../../index.md)/[com.olive.app.security](../index.md)/[InputPolicy](index.md)/[validEmail](valid-email.md)

# validEmail

[release]\
fun [validEmail](valid-email.md)(value: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)

Accepts a real contact email while rejecting empty strings and internal aliases.

#### Return

True when the normalized value is a valid contact email and is not an internal alias.

#### Parameters

release

| | |
|---|---|
| value | The contact email address to validate. |