//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentRepository](index.md)/[grantAccess](grant-access.md)

# grantAccess

[release]\
open suspend override fun [grantAccess](grant-access.md)(document: [SafetyDocument](../-safety-document/index.md), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipientUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipientUsername: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), forPlan: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false)

Wraps the document key for another approved account without exposing the raw key.

#### Parameters

release

| | |
|---|---|
| document | Document to share with the recipient. |
| ownerUid | Account that owns the document. |
| recipientUid | Account receiving access to the document. |