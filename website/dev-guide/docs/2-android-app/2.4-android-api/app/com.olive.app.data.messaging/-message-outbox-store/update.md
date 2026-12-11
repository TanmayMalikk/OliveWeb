//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[MessageOutboxStore](index.md)/[update](update.md)

# update

[release]\
fun [update](update.md)(id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), change: ([OutgoingMessage](../-outgoing-message/index.md)) -&gt; [OutgoingMessage](../-outgoing-message/index.md)): [OutgoingMessage](../-outgoing-message/index.md)

Updates the message outbox store.

#### Parameters

release

| | |
|---|---|
| change | Transformation that produces the updated message. |