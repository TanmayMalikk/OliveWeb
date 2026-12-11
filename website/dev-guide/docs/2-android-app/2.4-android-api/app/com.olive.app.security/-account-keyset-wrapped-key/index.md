//[app](../../../index.md)/[com.olive.app.security](../index.md)/[AccountKeysetWrappedKey](index.md)

# AccountKeysetWrappedKey

[release]\
data class [AccountKeysetWrappedKey](index.md)(val keyId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val epoch: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val algorithm: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val wrappedKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Opaque AES-key copy encrypted for one recoverable account keyset.

## Constructors

| | |
|---|---|
| [AccountKeysetWrappedKey](-account-keyset-wrapped-key.md) | [release]<br>constructor(keyId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), epoch: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), algorithm: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), wrappedKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Properties

| Name | Summary |
|---|---|
| [algorithm](algorithm.md) | [release]<br>val [algorithm](algorithm.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [epoch](epoch.md) | [release]<br>val [epoch](epoch.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [keyId](key-id.md) | [release]<br>val [keyId](key-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [wrappedKey](wrapped-key.md) | [release]<br>val [wrappedKey](wrapped-key.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |