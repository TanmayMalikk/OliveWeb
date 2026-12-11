//[app](../../../index.md)/[com.olive.app.data.update](../index.md)/[AppUpdateRegistrationWorker](index.md)/[doWork](do-work.md)

# doWork

[release]\
open suspend override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)

Runs the scheduled update check and reports the result to WorkManager.

#### Return

Work result that tells WorkManager whether to finish, retry or fail.