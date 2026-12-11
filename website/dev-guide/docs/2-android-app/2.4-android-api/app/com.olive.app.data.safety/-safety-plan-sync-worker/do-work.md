//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyPlanSyncWorker](index.md)/[doWork](do-work.md)

# doWork

[release]\
open suspend override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)

Uploads safety plan changes that were queued while the app was offline.

#### Return

Result that tells WorkManager whether the sync succeeded, should retry, or failed.