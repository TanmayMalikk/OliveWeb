//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipPushTokenRegistrationWorker](index.md)

# VoipPushTokenRegistrationWorker

[release]\
class [VoipPushTokenRegistrationWorker](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), parameters: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) : [CoroutineWorker](https://developer.android.com/reference/kotlin/androidx/work/CoroutineWorker.html)

## Constructors

| | |
|---|---|
| [VoipPushTokenRegistrationWorker](-voip-push-token-registration-worker.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), parameters: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) |

## Functions

| Name | Summary |
|---|---|
| [doWork](do-work.md) | [release]<br>open suspend override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)<br>Uploads the saved call-invitation token and maps failures to a retry or failure result. |