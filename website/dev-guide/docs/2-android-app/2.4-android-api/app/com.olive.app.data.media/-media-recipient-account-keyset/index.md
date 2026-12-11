//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaRecipientAccountKeyset](index.md)

# MediaRecipientAccountKeyset

[release]\
data class [MediaRecipientAccountKeyset](index.md)(val keyId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val epoch: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val algorithm: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val publicKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Public account keyset descriptor for an authorized recipient of an encrypted upload.

## Constructors

| | |
|---|---|
| [MediaRecipientAccountKeyset](-media-recipient-account-keyset.md) | [release]<br>constructor(keyId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), epoch: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), algorithm: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), publicKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) |

## Properties

| Name | Summary |
|---|---|
| [algorithm](algorithm.md) | [release]<br>val [algorithm](algorithm.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Asymmetric key-wrapping algorithm identifier. |
| [epoch](epoch.md) | [release]<br>val [epoch](epoch.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)<br>Keyset rotation epoch expected when unwrapping the key. |
| [keyId](key-id.md) | [release]<br>val [keyId](key-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Unique identifier of the recipient's account keyset. |
| [publicKey](public-key.md) | [release]<br>val [publicKey](public-key.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Base64 encoded RSA public key for the account keyset. |