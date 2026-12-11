//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaRepository](index.md)/[completeUpload](complete-upload.md)

# completeUpload

[release]\
open suspend override fun [completeUpload](complete-upload.md)(jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), parts: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[MediaCompletedPart](../-media-completed-part/index.md)&gt;): [CloudMediaRecord](../-cloud-media-record/index.md)

Saves a pending media upload so WorkManager can resume it later.

#### Parameters

release

| | |
|---|---|
| jobId | ID of the upload job whose accepted parts are committed. |