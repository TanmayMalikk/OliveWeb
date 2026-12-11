//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaUploadSession](index.md)

# MediaUploadSession

[release]\
data class [MediaUploadSession](index.md)(val jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val objectKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val mode: [MediaUploadMode](../-media-upload-mode/index.md), val uploadId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val partSize: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html))

Server-approved upload session and transfer strategy returned by `mediaCreateUpload`.

## Constructors

| | |
|---|---|
| [MediaUploadSession](-media-upload-session.md) | [release]<br>constructor(jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), objectKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), mode: [MediaUploadMode](../-media-upload-mode/index.md), uploadId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), partSize: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)) |

## Properties

| Name | Summary |
|---|---|
| [jobId](job-id.md) | [release]<br>val [jobId](job-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [mediaId](media-id.md) | [release]<br>val [mediaId](media-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [mode](mode.md) | [release]<br>val [mode](mode.md): [MediaUploadMode](../-media-upload-mode/index.md) |
| [objectKey](object-key.md) | [release]<br>val [objectKey](object-key.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [partSize](part-size.md) | [release]<br>val [partSize](part-size.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [uploadId](upload-id.md) | [release]<br>val [uploadId](upload-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |