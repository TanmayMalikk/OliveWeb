//[app](../../../index.md)/[com.olive.app.notification](../index.md)/[SafeUpdateNotificationWorker](index.md)/[doWork](do-work.md)

# doWork

[release]\
open override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)

Shows the safe update notification when the account in the input is still signed in.

#### Return

WorkManager [Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html) indicating success, retry, or failure.