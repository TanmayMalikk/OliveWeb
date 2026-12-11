//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentRepository](index.md)/[revokeAccess](revoke-access.md)

# revokeAccess

[release]\
open suspend override fun [revokeAccess](revoke-access.md)(documentId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipientUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Removes access from the safety plan.

#### Parameters

release

| | |
|---|---|
| documentId | ID of the document to remove access from. |
| ownerUid | Account that owns the document. |
| recipientUid | Account losing access to the document. |