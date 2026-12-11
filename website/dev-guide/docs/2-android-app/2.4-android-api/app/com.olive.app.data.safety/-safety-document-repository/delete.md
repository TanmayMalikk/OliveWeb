//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentRepository](index.md)/[delete](delete.md)

# delete

[release]\
open suspend override fun [delete](delete.md)(document: [SafetyDocument](../-safety-document/index.md), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Removes an owned document from cloud storage and Firebase.

#### Parameters

release

| | |
|---|---|
| document | Document to delete from Firebase and cloud storage. |
| ownerUid | Account that owns the document being deleted. |