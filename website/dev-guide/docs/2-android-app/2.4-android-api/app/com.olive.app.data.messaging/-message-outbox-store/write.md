//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[MessageOutboxStore](index.md)/[write](write.md)

# write

[release]\
fun [write](write.md)(message: [OutgoingMessage](../-outgoing-message/index.md)): [OutgoingMessage](../-outgoing-message/index.md)

Assigns and persists the next sequence atomically with the ciphertext record.

#### Parameters

release

| | |
|---|---|
| message | Outgoing message to store with its assigned sequence. |