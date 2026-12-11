//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[MessageSendWorker](index.md)/[doWork](do-work.md)

# doWork

[release]\
open suspend override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)

Drains the queued messages for one conversation and maps the outcome to a WorkManager result.

#### Return

Success when the queue is drained, retry for transient failures, or failure when blocked.