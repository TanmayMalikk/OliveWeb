//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaTicketDataSource](index.md)/[shareInChat](share-in-chat.md)

# shareInChat

[release]\
open suspend fun [shareInChat](share-in-chat.md)(mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), outgoing: [OutgoingMessage](../../com.olive.app.data.messaging/-outgoing-message/index.md), recipientUids: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, wrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, deviceWrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, accountWrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [AccountKeysetWrappedKey](../../com.olive.app.security/-account-keyset-wrapped-key/index.md)&gt;)

Sends the media reference into a chat conversation.

#### Parameters

release

| | |
|---|---|
| mediaId | ID of the media object being shared. |
| wrappedKeys | Account primary key wrappers for the chat recipients. |
| deviceWrappedKeys | Key copies wrapped for the chat recipients' devices. |
| accountWrappedKeys | Key value mapping of account keyset wrapped keys entries. |