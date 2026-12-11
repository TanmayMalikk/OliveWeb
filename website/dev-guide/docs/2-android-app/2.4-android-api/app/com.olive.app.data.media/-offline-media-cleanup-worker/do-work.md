//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OfflineMediaCleanupWorker](index.md)/[doWork](do-work.md)

# doWork

[release]\
open suspend override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)

Removes expired upload-reuse ciphertext and reports whether the cleanup succeeded.

#### Return

WorkManager Result: success after cleanup, or retry if cleanup throws.