//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentRepository](index.md)/[setEvidence](set-evidence.md)

# setEvidence

[release]\
open suspend override fun [setEvidence](set-evidence.md)(document: [SafetyDocument](../-safety-document/index.md), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), evidence: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html))

Stores evidence as document metadata, so the same setting appears on every signed in device.

#### Parameters

release

| | |
|---|---|
| document | Document whose evidence flag is changed. |
| ownerUid | Account that owns the document. |