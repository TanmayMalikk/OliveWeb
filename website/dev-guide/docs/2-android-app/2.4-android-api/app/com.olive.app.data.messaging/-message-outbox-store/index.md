//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[MessageOutboxStore](index.md)

# MessageOutboxStore

[release]\
class [MessageOutboxStore](index.md)

Account isolated access to the Keystore encrypted outgoing-message vault.

## Constructors

| | |
|---|---|
| [MessageOutboxStore](-message-outbox-store.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) |

## Functions

| Name | Summary |
|---|---|
| [all](all.md) | [release]<br>fun [all](all.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[OutgoingMessage](../-outgoing-message/index.md)&gt;<br>Computes all. |
| [drainableConversationIds](drainable-conversation-ids.md) | [release]<br>fun [drainableConversationIds](drainable-conversation-ids.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;<br>Computes drainable conversation IDs. |
| [get](get.md) | [release]<br>fun [get](get.md)(id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [OutgoingMessage](../-outgoing-message/index.md)?<br>Returns the message outbox store. |
| [head](head.md) | [release]<br>fun [head](head.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [OutgoingMessage](../-outgoing-message/index.md)?<br>The first unresolved message is a hard barrier for every later sequence. |
| [observe](observe.md) | [release]<br>fun [observe](observe.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): Flow&lt;[List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[OutgoingMessage](../-outgoing-message/index.md)&gt;&gt;<br>Emits an initial snapshot and each process-local update made by the UI or worker. |
| [purge](purge.md) | [release]<br>fun [purge](purge.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Purges the message outbox store. |
| [remove](remove.md) | [release]<br>fun [remove](remove.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Removes the message outbox store. |
| [update](update.md) | [release]<br>fun [update](update.md)(id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), change: ([OutgoingMessage](../-outgoing-message/index.md)) -&gt; [OutgoingMessage](../-outgoing-message/index.md)): [OutgoingMessage](../-outgoing-message/index.md)<br>Updates the message outbox store. |
| [write](write.md) | [release]<br>fun [write](write.md)(message: [OutgoingMessage](../-outgoing-message/index.md)): [OutgoingMessage](../-outgoing-message/index.md)<br>Assigns and persists the next sequence atomically with the ciphertext record. |