//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaRecipientDeviceKey](index.md)

# MediaRecipientDeviceKey

[release]\
data class [MediaRecipientDeviceKey](index.md)(val deviceId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val publicKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val mgf1Digest: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;SHA-1&quot;)

Public device encryption key descriptor for an authorized upload recipient.

## Constructors

| | |
|---|---|
| [MediaRecipientDeviceKey](-media-recipient-device-key.md) | [release]<br>constructor(deviceId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), publicKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), mgf1Digest: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;SHA-1&quot;) |

## Properties

| Name | Summary |
|---|---|
| [deviceId](device-id.md) | [release]<br>val [deviceId](device-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Recipient device identifier registered in Firestore. |
| [mgf1Digest](mgf1-digest.md) | [release]<br>val [mgf1Digest](mgf1-digest.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>OAEP mask-generation digest declared by the recipient device. |
| [publicKey](public-key.md) | [release]<br>val [publicKey](public-key.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Base64 encoded RSA public key for that device. |