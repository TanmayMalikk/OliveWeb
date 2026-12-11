//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SecureDocumentRepository](index.md)/[saveMultiRecipientEntry](save-multi-recipient-entry.md)

# saveMultiRecipientEntry

[release]\
suspend fun [saveMultiRecipientEntry](save-multi-recipient-entry.md)(entry: [PrivateEntry](../../com.olive.app.data.account/-private-entry/index.md), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipientPublicKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html)&gt;)

Encrypts and uploads a Private Entry or Incident Report for multiple recipients.

#### Parameters

release

| | |
|---|---|
| entry | The full note or incident report that the recipient will read. |
| ownerUid | The UID of the creator. |
| recipientPublicKeys | Map of UID -> RSA PublicKey for everyone who needs access (including the owner). |