//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[ChatCacheStore](index.md)

# ChatCacheStore

[release]\
class [ChatCacheStore](index.md)

Account isolated encrypted index, wrapped room keys, and ciphertext message cache.

## Constructors

| | |
|---|---|
| [ChatCacheStore](-chat-cache-store.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Functions

| Name | Summary |
|---|---|
| [conversations](conversations.md) | [release]<br>fun [conversations](conversations.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[ChatConversation](../-chat-conversation/index.md)&gt;<br>Computes conversations. |
| [open](open.md) | [release]<br>fun [open](open.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), deviceId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)): [CachedChatAccess](../-cached-chat-access/index.md)<br>Opens the chat cache store. |
| [purge](purge.md) | [release]<br>fun [purge](purge.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Purges the chat cache store. |
| [remove](remove.md) | [release]<br>fun [remove](remove.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Removes the chat cache store. |
| [replaceIndex](replace-index.md) | [release]<br>fun [replaceIndex](replace-index.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), authoritative: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[ChatConversation](../-chat-conversation/index.md)&gt;, now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html))<br>A server confirmed list is authoritative, so absent conversations and their keys are purged. |
| [saveAccess](save-access.md) | [release]<br>fun [saveAccess](save-access.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), conversation: [ChatConversation](../-chat-conversation/index.md), wrappedRoomKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), deviceId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), validatedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), requireIndexed: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false)<br>Saves access. |
| [saveMessages](save-messages.md) | [release]<br>fun [saveMessages](save-messages.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), messages: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[EncryptedChatMessage](../-encrypted-chat-message/index.md)&gt;, now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html))<br>Saves messages. |