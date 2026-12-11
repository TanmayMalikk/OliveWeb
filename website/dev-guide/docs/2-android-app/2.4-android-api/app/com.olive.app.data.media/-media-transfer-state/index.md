//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaTransferState](index.md)

# MediaTransferState

sealed interface [MediaTransferState](index.md)

UI-facing projection of preparation and WorkManager state.

This is intentionally separate from [MediaTransferStatus](../-media-transfer-status/index.md), the durable enum records recovery state, while this sealed hierarchy carries progress and user facing failure information.

#### Inheritors

| |
|---|
| [Idle](-idle/index.md) |
| [Preparing](-preparing/index.md) |
| [Queued](-queued/index.md) |
| [Uploading](-uploading/index.md) |
| [Completed](-completed/index.md) |
| [Failed](-failed/index.md) |

## Types

| Name | Summary |
|---|---|
| [Completed](-completed/index.md) | [release]<br>data class [Completed](-completed/index.md)(val jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) : [MediaTransferState](index.md) |
| [Failed](-failed/index.md) | [release]<br>data class [Failed](-failed/index.md)(val jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)?, val message: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val retryable: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)) : [MediaTransferState](index.md) |
| [Idle](-idle/index.md) | [release]<br>data object [Idle](-idle/index.md) : [MediaTransferState](index.md) |
| [Preparing](-preparing/index.md) | [release]<br>data class [Preparing](-preparing/index.md)(val stage: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val progress: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html)? = null) : [MediaTransferState](index.md) |
| [Queued](-queued/index.md) | [release]<br>data class [Queued](-queued/index.md)(val jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) : [MediaTransferState](index.md) |
| [Uploading](-uploading/index.md) | [release]<br>data class [Uploading](-uploading/index.md)(val jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val bytesTransferred: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val totalBytes: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)) : [MediaTransferState](index.md) |