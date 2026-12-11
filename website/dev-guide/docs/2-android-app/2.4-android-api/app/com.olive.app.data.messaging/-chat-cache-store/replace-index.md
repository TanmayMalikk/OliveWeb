//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[ChatCacheStore](index.md)/[replaceIndex](replace-index.md)

# replaceIndex

[release]\
fun [replaceIndex](replace-index.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), authoritative: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[ChatConversation](../-chat-conversation/index.md)&gt;, now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html))

A server confirmed list is authoritative, so absent conversations and their keys are purged.

#### Parameters

release

| | |
|---|---|
| ownerUid | Account whose cached conversation index is replaced. |
| now | Time in milliseconds when the index was confirmed. |