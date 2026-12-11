//[app](../../../index.md)/[com.olive.app.notification](../index.md)/[LocalSafeUpdateCheckWorker](index.md)

# LocalSafeUpdateCheckWorker

[release]\
class [LocalSafeUpdateCheckWorker](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), parameters: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) : [CoroutineWorker](https://developer.android.com/reference/kotlin/androidx/work/CoroutineWorker.html)

## Constructors

| | |
|---|---|
| [LocalSafeUpdateCheckWorker](-local-safe-update-check-worker.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), parameters: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Functions

| Name | Summary |
|---|---|
| [doWork](do-work.md) | [release]<br>open suspend override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)<br>Runs the token sync or conversation marker check and reports the outcome. |