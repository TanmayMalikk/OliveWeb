//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SecureDocumentRepository](index.md)/[updateMultiRecipientEntry](update-multi-recipient-entry.md)

# updateMultiRecipientEntry

[release]\
suspend fun [updateMultiRecipientEntry](update-multi-recipient-entry.md)(entry: [PrivateEntry](../../com.olive.app.data.account/-private-entry/index.md), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipientPublicKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html)&gt;)

Replaces the non owner recipient list for a shared private entry, or deletes the cloud copy when all recipients are revoked so revoked contacts immediately lose access.

#### Parameters

release

| | |
|---|---|
| entry | Private entry to save with the updated recipients. |
| ownerUid | Account that owns the entry. |
| recipientPublicKeys | The recipients' public keys, indexed by account UID. |