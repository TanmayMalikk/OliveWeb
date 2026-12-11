//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SecureDocumentRepository](index.md)/[revokeAccessToEntry](revoke-access-to-entry.md)

# revokeAccessToEntry

[release]\
suspend fun [revokeAccessToEntry](revoke-access-to-entry.md)(entryId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipientUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Revokes a recipient's access to a shared entry. Deletes their wrapped AES key and removes them from the Firestore security rules array.

#### Parameters

release

| | |
|---|---|
| entryId | ID of the private entry to remove the recipient from. |
| recipientUid | Account losing access to the entry. |