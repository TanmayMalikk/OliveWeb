//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipPushTokenRegistrationWorker](index.md)/[doWork](do-work.md)

# doWork

[release]\
open suspend override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)

Uploads the saved call-invitation token and maps failures to a retry or failure result.

#### Return

Success when registered or no longer needed, retry for transient errors, otherwise failure.