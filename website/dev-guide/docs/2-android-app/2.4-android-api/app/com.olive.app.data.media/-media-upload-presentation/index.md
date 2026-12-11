//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaUploadPresentation](index.md)

# MediaUploadPresentation

[release]\
data class [MediaUploadPresentation](index.md)(val jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val mimeType: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val status: [MediaTransferStatus](../-media-transfer-status/index.md), val bytesTransferred: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val totalBytes: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val error: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)?, val createdAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val voiceConversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null, val chatOnly: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false)

Decrypted, device-local projection of one durable upload for presentation in Compose.

The persisted [MediaUploadJob](../-media-upload-job/index.md) remains the source of truth. This projection deliberately contains no AES/RSA key material and is never sent to Firebase, WorkManager input data, or Cloudflare. Its display name and MIME type are recovered on device from `encryptedMetadata`, which lets an upload remain understandable after process death without persisting plaintext metadata separately.

## Constructors

| | |
|---|---|
| [MediaUploadPresentation](-media-upload-presentation.md) | [release]<br>constructor(jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), mimeType: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), status: [MediaTransferStatus](../-media-transfer-status/index.md), bytesTransferred: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), totalBytes: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), error: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)?, createdAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), voiceConversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null, chatOnly: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false) |

## Properties

| Name | Summary |
|---|---|
| [bytesTransferred](bytes-transferred.md) | [release]<br>val [bytesTransferred](bytes-transferred.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [chatOnly](chat-only.md) | [release]<br>val [chatOnly](chat-only.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) |
| [createdAt](created-at.md) | [release]<br>val [createdAt](created-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [error](error.md) | [release]<br>val [error](error.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? |
| [jobId](job-id.md) | [release]<br>val [jobId](job-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [mediaId](media-id.md) | [release]<br>val [mediaId](media-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [mimeType](mime-type.md) | [release]<br>val [mimeType](mime-type.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [name](name.md) | [release]<br>val [name](name.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [ownerUid](owner-uid.md) | [release]<br>val [ownerUid](owner-uid.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [progress](progress.md) | [release]<br>val [progress](progress.md): [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html)?<br>A bounded fraction suitable for a determinate progress indicator. |
| [status](status.md) | [release]<br>val [status](status.md): [MediaTransferStatus](../-media-transfer-status/index.md) |
| [totalBytes](total-bytes.md) | [release]<br>val [totalBytes](total-bytes.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [voiceConversationId](voice-conversation-id.md) | [release]<br>val [voiceConversationId](voice-conversation-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? |