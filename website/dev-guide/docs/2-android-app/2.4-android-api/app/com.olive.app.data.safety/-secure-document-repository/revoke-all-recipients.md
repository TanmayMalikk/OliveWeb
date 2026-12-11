//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SecureDocumentRepository](index.md)/[revokeAllRecipients](revoke-all-recipients.md)

# revokeAllRecipients

[release]\
suspend fun [revokeAllRecipients](revoke-all-recipients.md)(entryId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Deletes the shared cloud record for an owned entry when the entry is trashed or all recipients are revoked.

#### Parameters

release

| | |
|---|---|
| entryId | The ID of the private entry. |
| ownerUid | Account that owns the entry. Only the owner may revoke access. |