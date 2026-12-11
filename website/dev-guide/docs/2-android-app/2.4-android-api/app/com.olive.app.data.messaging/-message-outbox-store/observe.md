//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[MessageOutboxStore](index.md)/[observe](observe.md)

# observe

[release]\
fun [observe](observe.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): Flow&lt;[List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[OutgoingMessage](../-outgoing-message/index.md)&gt;&gt;

Emits an initial snapshot and each process-local update made by the UI or worker.

#### Return

Flow that emits the account's outbox whenever it changes.

#### Parameters

release

| | |
|---|---|
| ownerUid | Account whose outbox changes are observed. |