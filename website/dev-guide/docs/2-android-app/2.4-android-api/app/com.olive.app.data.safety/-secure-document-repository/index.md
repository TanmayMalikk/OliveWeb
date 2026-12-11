//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SecureDocumentRepository](index.md)

# SecureDocumentRepository

[release]\
class [SecureDocumentRepository](index.md)(firestore: FirebaseFirestore = FirebaseFirestore.getInstance())

## Constructors

| | |
|---|---|
| [SecureDocumentRepository](-secure-document-repository.md) | [release]<br>constructor(firestore: FirebaseFirestore = FirebaseFirestore.getInstance()) |

## Functions

| Name | Summary |
|---|---|
| [ensureRecipientsHaveAccess](ensure-recipients-have-access.md) | [release]<br>suspend fun [ensureRecipientsHaveAccess](ensure-recipients-have-access.md)(entryId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipientPublicKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html)&gt;)<br>Grants access to any current conversation participants (such as an escalated Admin or newly added friend) who were not yet wrapped on a previously shared private entry. |
| [revokeAccessToEntry](revoke-access-to-entry.md) | [release]<br>suspend fun [revokeAccessToEntry](revoke-access-to-entry.md)(entryId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipientUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Revokes a recipient's access to a shared entry. Deletes their wrapped AES key and removes them from the Firestore security rules array. |
| [revokeAllRecipients](revoke-all-recipients.md) | [release]<br>suspend fun [revokeAllRecipients](revoke-all-recipients.md)(entryId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Deletes the shared cloud record for an owned entry when the entry is trashed or all recipients are revoked. |
| [saveMultiRecipientEntry](save-multi-recipient-entry.md) | [release]<br>suspend fun [saveMultiRecipientEntry](save-multi-recipient-entry.md)(entry: [PrivateEntry](../../com.olive.app.data.account/-private-entry/index.md), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipientPublicKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html)&gt;)<br>Encrypts and uploads a Private Entry or Incident Report for multiple recipients. |
| [updateMultiRecipientEntry](update-multi-recipient-entry.md) | [release]<br>suspend fun [updateMultiRecipientEntry](update-multi-recipient-entry.md)(entry: [PrivateEntry](../../com.olive.app.data.account/-private-entry/index.md), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipientPublicKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html)&gt;)<br>Replaces the non owner recipient list for a shared private entry, or deletes the cloud copy when all recipients are revoked so revoked contacts immediately lose access. |