//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaUploadWorker](index.md)

# MediaUploadWorker

[release]\
class [MediaUploadWorker](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), parameters: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) : [CoroutineWorker](https://developer.android.com/reference/kotlin/androidx/work/CoroutineWorker.html)

WorkManager executor for durable, network-constrained ciphertext uploads.

Collaborators

- 
   [MediaTransferStore](../-media-transfer-store/index.md) is the source of truth for restart and resume state.
- 
   [MediaTicketDataSource](../-media-ticket-data-source/index.md) supplies short lived Firebase authorized R2 capabilities.
- 
   OkHttpClient streams encrypted file slices directly to Cloudflare R2.
- 
   WorkManager supplies connectivity constraints, exponential backoff, and process recovery.

State transition `QUEUED -> CREATING_SESSION -> UPLOADING -> FINALIZING -> COMPLETE`. Retryable failures return the durable job to `QUEUED`. Validation and authorization failures become `FAILED`. Multipart progress is committed after each accepted ETag, so retrying never retransmits a completed part. Single PUTs have one part and therefore restart from byte zero.

Plaintext invariant, this worker only opens the app private `.olive` ciphertext file created by `MediaTransferController`. It has no decryption or key management dependency.

## Constructors

| | |
|---|---|
| [MediaUploadWorker](-media-upload-worker.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), parameters: [WorkerParameters](https://developer.android.com/reference/kotlin/androidx/work/WorkerParameters.html)) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Functions

| Name | Summary |
|---|---|
| [doWork](do-work.md) | [release]<br>open suspend override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)<br>Uploads one encrypted file in the background and saves its cloud record. |
| [getForegroundInfo](get-foreground-info.md) | [release]<br>open suspend override fun [getForegroundInfo](get-foreground-info.md)(): [ForegroundInfo](https://developer.android.com/reference/kotlin/androidx/work/ForegroundInfo.html)<br>Provides the foreground notification used when WorkManager promotes an encrypted upload. |