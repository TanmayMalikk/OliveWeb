//[wear](../../../index.md)/[com.olive.app.wear](../index.md)/[WatchPassiveRegistrationWorker](index.md)

# WatchPassiveRegistrationWorker

[release]\
class [WatchPassiveRegistrationWorker](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), params: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) : [Worker](https://developer.android.com/reference/kotlin/androidx/work/Worker.html)

## Constructors

| | |
|---|---|
| [WatchPassiveRegistrationWorker](-watch-passive-registration-worker.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), params: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) |

## Functions

| Name | Summary |
|---|---|
| [doWork](do-work.md) | [release]<br>open override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)<br>Registers the passive step and heart-rate listeners that the permissions allow. |