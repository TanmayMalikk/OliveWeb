//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OfflineMediaCleanupWorker](index.md)

# OfflineMediaCleanupWorker

[release]\
class [OfflineMediaCleanupWorker](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), parameters: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) : [CoroutineWorker](https://developer.android.com/reference/kotlin/androidx/work/CoroutineWorker.html)

Deletes expired, unpinned upload-reuse ciphertext even if no document screen is opened.

## Constructors

| | |
|---|---|
| [OfflineMediaCleanupWorker](-offline-media-cleanup-worker.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), parameters: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Functions

| Name | Summary |
|---|---|
| [doWork](do-work.md) | [release]<br>open suspend override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)<br>Removes expired upload-reuse ciphertext and reports whether the cleanup succeeded. |