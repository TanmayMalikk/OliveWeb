//[app](../../../../index.md)/[com.olive.app.data.sync](../../index.md)/[PriorityReconciliationWorker](../index.md)/[Companion](index.md)/[enqueue](enqueue.md)

# enqueue

[release]\
fun [enqueue](enqueue.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), revision: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)? = null, expedited: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false)

Enqueues the priority reconciliation worker.

#### Parameters

release

| | |
|---|---|
| context | Context used to schedule the reconciliation work. |
| uid | Account to reconcile. |