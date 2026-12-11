//[app](../../../index.md)/[com.olive.app.notification](../index.md)/[SafeUpdateNotificationWorker](index.md)

# SafeUpdateNotificationWorker

[release]\
class [SafeUpdateNotificationWorker](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), parameters: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) : [Worker](https://developer.android.com/reference/kotlin/androidx/work/Worker.html)

## Constructors

| | |
|---|---|
| [SafeUpdateNotificationWorker](-safe-update-notification-worker.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), parameters: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) |

## Functions

| Name | Summary |
|---|---|
| [doWork](do-work.md) | [release]<br>open override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)<br>Shows the safe update notification when the account in the input is still signed in. |