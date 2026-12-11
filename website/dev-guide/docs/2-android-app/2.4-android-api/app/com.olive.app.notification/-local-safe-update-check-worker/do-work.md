//[app](../../../index.md)/[com.olive.app.notification](../index.md)/[LocalSafeUpdateCheckWorker](index.md)/[doWork](do-work.md)

# doWork

[release]\
open suspend override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)

Runs the token sync or conversation marker check and reports the outcome.

#### Return

WorkManager [Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html) indicating success, retry, or failure.