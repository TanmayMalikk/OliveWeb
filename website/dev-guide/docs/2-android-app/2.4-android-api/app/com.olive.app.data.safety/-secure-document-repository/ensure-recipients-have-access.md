//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SecureDocumentRepository](index.md)/[ensureRecipientsHaveAccess](ensure-recipients-have-access.md)

# ensureRecipientsHaveAccess

[release]\
suspend fun [ensureRecipientsHaveAccess](ensure-recipients-have-access.md)(entryId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipientPublicKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html)&gt;)

Grants access to any current conversation participants (such as an escalated Admin or newly added friend) who were not yet wrapped on a previously shared private entry.

#### Parameters

release

| | |
|---|---|
| entryId | The ID of the private entry. |
| callerUid | Signed in account making the request. |
| recipientPublicKeys | The recipients' public keys, indexed by account UID. |