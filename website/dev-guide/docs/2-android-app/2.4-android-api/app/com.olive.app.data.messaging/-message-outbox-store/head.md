//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[MessageOutboxStore](index.md)/[head](head.md)

# head

[release]\
fun [head](head.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [OutgoingMessage](../-outgoing-message/index.md)?

The first unresolved message is a hard barrier for every later sequence.

#### Parameters

release

| | |
|---|---|
| ownerUid | Account whose queue is inspected. |
| conversationId | Conversation whose next unresolved message is returned. |