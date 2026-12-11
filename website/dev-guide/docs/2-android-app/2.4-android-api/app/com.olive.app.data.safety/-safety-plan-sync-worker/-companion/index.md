//[app](../../../../index.md)/[com.olive.app.data.safety](../../index.md)/[SafetyPlanSyncWorker](../index.md)/[Companion](index.md)

# Companion

[release]\
object [Companion](index.md)

## Functions

| Name | Summary |
|---|---|
| [enqueue](enqueue.md) | [release]<br>fun [enqueue](enqueue.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), actor: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), owner: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Queues a background safety plan sync without creating duplicate work. |
| [enqueueAttachment](enqueue-attachment.md) | [release]<br>fun [enqueueAttachment](enqueue-attachment.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), owner: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), documentId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Enqueues attachment. |