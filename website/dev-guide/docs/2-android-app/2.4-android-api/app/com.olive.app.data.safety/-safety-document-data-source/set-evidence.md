//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentDataSource](index.md)/[setEvidence](set-evidence.md)

# setEvidence

[release]\
open suspend fun [setEvidence](set-evidence.md)(document: [SafetyDocument](../-safety-document/index.md), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), evidence: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html))

Marks an owned file as evidence or returns it to a normal document.

#### Parameters

release

| | |
|---|---|
| document | Document to mark or unmark as evidence. |
| ownerUid | Account that owns the document. |