//[app](../../../../index.md)/[com.olive.app.data.safety](../../index.md)/[SafetyPlanSyncWorker](../index.md)/[Companion](index.md)/[enqueue](enqueue.md)

# enqueue

[release]\
fun [enqueue](enqueue.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), actor: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), owner: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Queues a background safety plan sync without creating duplicate work.

#### Parameters

release

| | |
|---|---|
| context | Context used to schedule the sync work. |