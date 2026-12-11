//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaTransferStore](index.md)/[update](update.md)

# update

[release]\
fun [update](update.md)(id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), change: ([MediaUploadJob](../-media-upload-job/index.md)) -&gt; [MediaUploadJob](../-media-upload-job/index.md)): [MediaUploadJob](../-media-upload-job/index.md)

Atomically derives and persists the next state from the current state.

#### Parameters

release

| | |
|---|---|
| change | Transformation that produces the next job state. |