//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentDataSource](index.md)/[ensureChatMediaAccess](ensure-chat-media-access.md)

# ensureChatMediaAccess

[release]\
open suspend fun [ensureChatMediaAccess](ensure-chat-media-access.md)(documentId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recipients: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;)

Ensures every current participant in an active chat can open a previously shared document.

#### Parameters

release

| | |
|---|---|
| documentId | ID of the chat media document whose access is checked. |
| callerUid | Firebase UID of the authorized caller wrapping keys for missing participants. |
| recipients | Map of recipient UID to username. |