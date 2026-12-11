//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentRepository](index.md)/[share](share.md)

# share

[release]\
open suspend override fun [share](share.md)(document: [SafetyDocument](../-safety-document/index.md), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipients: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;)

Adds encrypted document access for each selected recipient.

#### Parameters

release

| | |
|---|---|
| document | Document whose key is wrapped for the new recipients. |
| ownerUid | Account that owns the document. |
| recipients | Recipient UIDs mapped to usernames that receive encrypted access. |