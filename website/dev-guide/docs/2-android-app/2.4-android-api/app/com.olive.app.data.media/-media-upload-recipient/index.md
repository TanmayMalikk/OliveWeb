//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaUploadRecipient](index.md)

# MediaUploadRecipient

[release]\
data class [MediaUploadRecipient](index.md)(val uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val accountKeyset: [MediaRecipientAccountKeyset](../-media-recipient-account-keyset/index.md)? = null, val publicKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val devices: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[MediaRecipientDeviceKey](../-media-recipient-device-key/index.md)&gt; = emptyList())

Public encryption keys for an additional recipient authorized on initial media upload.

## Constructors

| | |
|---|---|
| [MediaUploadRecipient](-media-upload-recipient.md) | [release]<br>constructor(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), accountKeyset: [MediaRecipientAccountKeyset](../-media-recipient-account-keyset/index.md)? = null, publicKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, devices: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[MediaRecipientDeviceKey](../-media-recipient-device-key/index.md)&gt; = emptyList()) |

## Properties

| Name | Summary |
|---|---|
| [accountKeyset](account-keyset.md) | [release]<br>val [accountKeyset](account-keyset.md): [MediaRecipientAccountKeyset](../-media-recipient-account-keyset/index.md)?<br>Optional enrolled account keyset public key descriptor. |
| [devices](devices.md) | [release]<br>val [devices](devices.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[MediaRecipientDeviceKey](../-media-recipient-device-key/index.md)&gt;<br>Registered device public keys for immediate device decryption. |
| [publicKey](public-key.md) | [release]<br>val [publicKey](public-key.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Primary directory public key for the recipient, if published. |
| [uid](uid.md) | [release]<br>val [uid](uid.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>UID of the additional recipient account. |