//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaUploadWorker](index.md)/[doWork](do-work.md)

# doWork

[release]\
open suspend override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)

Uploads one encrypted file in the background and saves its cloud record.

#### Return

WorkManager Result: success when the upload finished or was skipped, retry when it should run again, or failure.