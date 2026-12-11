//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[ChatCacheStore](index.md)/[saveAccess](save-access.md)

# saveAccess

[release]\
fun [saveAccess](save-access.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), conversation: [ChatConversation](../-chat-conversation/index.md), wrappedRoomKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), deviceId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), validatedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), requireIndexed: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false)

Saves access.

#### Parameters

release

| | |
|---|---|
| ownerUid | Account that owns the cached access record. |
| conversation | Conversation whose access record is saved. |
| deviceId | Device whose wrapped room key is saved. |