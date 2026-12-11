//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[ChatCacheStore](index.md)/[saveMessages](save-messages.md)

# saveMessages

[release]\
fun [saveMessages](save-messages.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), messages: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[EncryptedChatMessage](../-encrypted-chat-message/index.md)&gt;, now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html))

Saves messages.

#### Parameters

release

| | |
|---|---|
| ownerUid | Account that owns the cached messages. |
| conversationId | Conversation whose messages are cached. |
| now | Time in milliseconds when the messages were cached. |