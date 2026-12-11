//[app](../../../../index.md)/[com.olive.app.data.messaging](../../index.md)/[MessageSendWorker](../index.md)/[Companion](index.md)

# Companion

[release]\
object [Companion](index.md)

## Functions

| Name | Summary |
|---|---|
| [cancelOwner](cancel-owner.md) | [release]<br>fun [cancelOwner](cancel-owner.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Cancels owner. |
| [enqueue](enqueue.md) | [release]<br>fun [enqueue](enqueue.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), message: [OutgoingMessage](../../-outgoing-message/index.md))<br>Enqueues the message send worker. |
| [enqueuePending](enqueue-pending.md) | [release]<br>fun [enqueuePending](enqueue-pending.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Enqueues pending. |
| [retryNow](retry-now.md) | [release]<br>fun [retryNow](retry-now.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), message: [OutgoingMessage](../../-outgoing-message/index.md))<br>Replaces only this conversation's backed-off drain after an explicit user retry. |
| [workName](work-name.md) | [release]<br>fun [workName](work-name.md)(ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Computes work name. |