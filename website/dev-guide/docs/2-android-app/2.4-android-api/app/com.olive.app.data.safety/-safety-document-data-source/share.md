//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentDataSource](index.md)/[share](share.md)

# share

[release]\
abstract suspend fun [share](share.md)(document: [SafetyDocument](../-safety-document/index.md), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipients: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;)

Wraps the document key for new recipients before sharing it.

#### Parameters

release

| | |
|---|---|
| document | Document to share with the recipients. |
| ownerUid | Account that owns the document being shared. |
| recipients | Recipient UIDs mapped to usernames that receive access. |