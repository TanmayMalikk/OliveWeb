//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentDataSource](index.md)/[delete](delete.md)

# delete

[release]\
abstract suspend fun [delete](delete.md)(document: [SafetyDocument](../-safety-document/index.md), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Deletes a safety document owned by the current user.

#### Parameters

release

| | |
|---|---|
| document | Document to delete from storage. |
| ownerUid | Account that owns the document being deleted. |