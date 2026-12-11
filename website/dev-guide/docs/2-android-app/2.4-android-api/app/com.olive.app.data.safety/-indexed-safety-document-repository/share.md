//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[IndexedSafetyDocumentRepository](index.md)/[share](share.md)

# share

[release]\
open suspend override fun [share](share.md)(document: [SafetyDocument](../-safety-document/index.md), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipients: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;)

Shares the indexed safety document repository.

#### Parameters

release

| | |
|---|---|
| document | Document to share with the recipients. |
| ownerUid | Account that owns the document. |
| recipients | Recipient UIDs mapped to usernames that receive access. |