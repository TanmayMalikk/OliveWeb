//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaUploadJob](index.md)

# MediaUploadJob

[release]\
data class [MediaUploadJob](index.md)(val id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val source: [PreparedEncryptedMedia](../-prepared-encrypted-media/index.md), val status: [MediaTransferStatus](../-media-transfer-status/index.md) = MediaTransferStatus.QUEUED, val mode: [MediaUploadMode](../-media-upload-mode/index.md)? = null, val mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val objectKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val uploadId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val partSize: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0, val completedParts: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; = emptyMap(), val error: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null, val createdAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis(), val attachToSafetyPlan: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, val voiceDraft: [PendingVoiceMessage](../-pending-voice-message/index.md)? = null, val voiceMessage: [OutgoingMessage](../../com.olive.app.data.messaging/-outgoing-message/index.md)? = null)

Complete, restartable state machine for one encrypted upload.

The job is written before WorkManager starts. For multipart transfers, [completedParts](completed-parts.md) is updated after every successful PUT, allowing a later worker instance or process to skip confirmed parts. A single-part upload deliberately restarts because the extra multipart control-plane requests cost more than retransmitting a small object in the common case.

## Constructors

| | |
|---|---|
| [MediaUploadJob](-media-upload-job.md) | [release]<br>constructor(id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), source: [PreparedEncryptedMedia](../-prepared-encrypted-media/index.md), status: [MediaTransferStatus](../-media-transfer-status/index.md) = MediaTransferStatus.QUEUED, mode: [MediaUploadMode](../-media-upload-mode/index.md)? = null, mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, objectKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, uploadId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, partSize: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0, completedParts: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; = emptyMap(), error: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null, createdAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis(), attachToSafetyPlan: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, voiceDraft: [PendingVoiceMessage](../-pending-voice-message/index.md)? = null, voiceMessage: [OutgoingMessage](../../com.olive.app.data.messaging/-outgoing-message/index.md)? = null) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Properties

| Name | Summary |
|---|---|
| [attachToSafetyPlan](attach-to-safety-plan.md) | [release]<br>val [attachToSafetyPlan](attach-to-safety-plan.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) |
| [completedParts](completed-parts.md) | [release]<br>val [completedParts](completed-parts.md): [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;<br>map of one-based part numbers to R2 ETags used during finalization/resume. |
| [createdAt](created-at.md) | [release]<br>val [createdAt](created-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [error](error.md) | [release]<br>val [error](error.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? |
| [id](id.md) | [release]<br>val [id](id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>client generated idempotency key shared by WorkManager and the Firebase upload session. |
| [mediaId](media-id.md) | [release]<br>val [mediaId](media-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>server-generated stable identifier for the final `files` document and R2 object. |
| [mode](mode.md) | [release]<br>val [mode](mode.md): [MediaUploadMode](../-media-upload-mode/index.md)? |
| [objectKey](object-key.md) | [release]<br>val [objectKey](object-key.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>opaque R2 key returned by Firebase. The client never constructs or changes it. |
| [ownerUid](owner-uid.md) | [release]<br>val [ownerUid](owner-uid.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [partSize](part-size.md) | [release]<br>val [partSize](part-size.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [source](source.md) | [release]<br>val [source](source.md): [PreparedEncryptedMedia](../-prepared-encrypted-media/index.md)<br>prepared ciphertext and encrypted metadata. |
| [status](status.md) | [release]<br>val [status](status.md): [MediaTransferStatus](../-media-transfer-status/index.md) |
| [uploadId](upload-id.md) | [release]<br>val [uploadId](upload-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>R2 multipart session identifier. Blank for single PUT uploads. |
| [voiceDraft](voice-draft.md) | [release]<br>val [voiceDraft](voice-draft.md): [PendingVoiceMessage](../-pending-voice-message/index.md)? |
| [voiceMessage](voice-message.md) | [release]<br>val [voiceMessage](voice-message.md): [OutgoingMessage](../../com.olive.app.data.messaging/-outgoing-message/index.md)? |

## Functions

| Name | Summary |
|---|---|
| [toJson](to-json.md) | [release]<br>fun [toJson](to-json.md)(): [JSONObject](https://developer.android.com/reference/kotlin/org/json/JSONObject.html)<br>Serializes the entire resumable state for storage inside the Keystore-backed vault. |