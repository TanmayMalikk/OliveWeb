//[app](../../../../index.md)/[com.olive.app.data.sync](../../index.md)/[PriorityReconciliationWorker](../index.md)/[Companion](index.md)

# Companion

[release]\
object [Companion](index.md)

## Functions

| Name | Summary |
|---|---|
| [cancel](cancel.md) | [release]<br>fun [cancel](cancel.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Cancels the priority reconciliation worker. |
| [enqueue](enqueue.md) | [release]<br>fun [enqueue](enqueue.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), revision: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)? = null, expedited: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false)<br>Enqueues the priority reconciliation worker. |