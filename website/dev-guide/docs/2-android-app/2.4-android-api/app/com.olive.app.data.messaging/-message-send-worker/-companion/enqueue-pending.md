//[app](../../../../index.md)/[com.olive.app.data.messaging](../../index.md)/[MessageSendWorker](../index.md)/[Companion](index.md)/[enqueuePending](enqueue-pending.md)

# enqueuePending

[release]\
fun [enqueuePending](enqueue-pending.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Enqueues pending.

#### Parameters

release

| | |
|---|---|
| context | Context used to access the outbox and WorkManager. |
| ownerUid | Account whose pending messages are queued. |