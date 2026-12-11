//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentRepository](index.md)/[ensureChatMediaAccess](ensure-chat-media-access.md)

# ensureChatMediaAccess

[release]\
open suspend override fun [ensureChatMediaAccess](ensure-chat-media-access.md)(documentId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipients: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;)

Ensures every target chat recipient has decryption access and wrapped keys for [documentId](ensure-chat-media-access.md).

#### Parameters

release

| | |
|---|---|
| documentId | The ID of the document. |
| callerUid | Signed in account making the request. It must be an allowed user of the document. |
| recipients | The accounts receiving access to the shared content. |