//[app](../../../index.md)/[com.olive.app.data.sync](../index.md)/[PriorityReconciliationWorker](index.md)

# PriorityReconciliationWorker

[release]\
class [PriorityReconciliationWorker](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), parameters: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) : [CoroutineWorker](https://developer.android.com/reference/kotlin/androidx/work/CoroutineWorker.html)

## Constructors

| | |
|---|---|
| [PriorityReconciliationWorker](-priority-reconciliation-worker.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), parameters: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Functions

| Name | Summary |
|---|---|
| [doWork](do-work.md) | [release]<br>open suspend override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)<br>Runs the queued reconciliation and reports its result to WorkManager. |