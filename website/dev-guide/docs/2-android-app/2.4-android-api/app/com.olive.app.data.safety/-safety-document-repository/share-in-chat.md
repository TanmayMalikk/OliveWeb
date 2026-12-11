//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentRepository](index.md)/[shareInChat](share-in-chat.md)

# shareInChat

[release]\
open suspend override fun [shareInChat](share-in-chat.md)(document: [SafetyDocument](../-safety-document/index.md), outgoing: [OutgoingMessage](../../com.olive.app.data.messaging/-outgoing-message/index.md), recipients: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;)

Shares the document as a chat attachment with the given recipients.

#### Parameters

release

| | |
|---|---|
| document | Document to send as a chat attachment. |
| recipients | Recipient UIDs mapped to usernames for the chat. |