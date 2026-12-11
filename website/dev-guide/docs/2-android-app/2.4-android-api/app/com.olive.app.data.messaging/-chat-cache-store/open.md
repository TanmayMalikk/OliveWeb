//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[ChatCacheStore](index.md)/[open](open.md)

# open

[release]\
fun [open](open.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), deviceId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)): [CachedChatAccess](../-cached-chat-access/index.md)

Opens the chat cache store.

#### Parameters

release

| | |
|---|---|
| ownerUid | Account that owns the cached conversation. |
| conversationId | Conversation to open from the cache. |
| deviceId | Device whose cached room key is opened. |
| now | Current time in milliseconds for access checks. |