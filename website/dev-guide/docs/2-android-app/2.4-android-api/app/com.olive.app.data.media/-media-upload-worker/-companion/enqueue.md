//[app](../../../../index.md)/[com.olive.app.data.media](../../index.md)/[MediaUploadWorker](../index.md)/[Companion](index.md)/[enqueue](enqueue.md)

# enqueue

[release]\
fun [enqueue](enqueue.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), replaceDelayedWork: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false)

Schedules one network-constrained worker per job. KEEP prevents repeated UI taps from creating concurrent writers for the same multipart session.

#### Parameters

release

| | |
|---|---|
| context | Context used to reach WorkManager. |
| jobId | Durable job ID whose work is scheduled. |