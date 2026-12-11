//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[PreparedEncryptedMedia](index.md)

# PreparedEncryptedMedia

[release]\
data class [PreparedEncryptedMedia](index.md)(val filePath: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val ciphertextSize: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val ciphertextSha256: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val encryptedMetadata: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val wrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, val allowedUsers: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, val encryptionVersion: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 1, val kind: [MediaKind](../-media-kind/index.md), val ocrReview: [OcrReview](../-ocr-review/index.md), val deviceWrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; = emptyMap(), val accountWrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [AccountKeysetWrappedKey](../../com.olive.app.security/-account-keyset-wrapped-key/index.md)&gt; = emptyMap())

Immutable hand-off from device-side preparation to the background uploader.

Relationship summary for architecture tooling

- 
   created by `MediaTransferController` after preprocessing and encryption.
- 
   embedded in [MediaUploadJob](../-media-upload-job/index.md).
- 
   read by [MediaUploadWorker](../-media-upload-worker/index.md).
- 
   described to Firebase by [MediaRepository](../-media-repository/index.md), while [filePath](file-path.md) itself stays on device.

## Constructors

| | |
|---|---|
| [PreparedEncryptedMedia](-prepared-encrypted-media.md) | [release]<br>constructor(filePath: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), ciphertextSize: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), ciphertextSha256: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), encryptedMetadata: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), wrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, allowedUsers: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, encryptionVersion: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 1, kind: [MediaKind](../-media-kind/index.md), ocrReview: [OcrReview](../-ocr-review/index.md), deviceWrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; = emptyMap(), accountWrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [AccountKeysetWrappedKey](../../com.olive.app.security/-account-keyset-wrapped-key/index.md)&gt; = emptyMap()) |

## Properties

| Name | Summary |
|---|---|
| [accountWrappedKeys](account-wrapped-keys.md) | [release]<br>val [accountWrappedKeys](account-wrapped-keys.md): [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [AccountKeysetWrappedKey](../../com.olive.app.security/-account-keyset-wrapped-key/index.md)&gt; |
| [allowedUsers](allowed-users.md) | [release]<br>val [allowedUsers](allowed-users.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;<br>UIDs authorized to request a download ticket. Must match [wrappedKeys](wrapped-keys.md) exactly. |
| [ciphertextSha256](ciphertext-sha256.md) | [release]<br>val [ciphertextSha256](ciphertext-sha256.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>integrity checksum of the complete encrypted object. |
| [ciphertextSize](ciphertext-size.md) | [release]<br>val [ciphertextSize](ciphertext-size.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)<br>exact encrypted byte count used for upload validation and part planning. |
| [deviceWrappedKeys](device-wrapped-keys.md) | [release]<br>val [deviceWrappedKeys](device-wrapped-keys.md): [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; |
| [encryptedMetadata](encrypted-metadata.md) | [release]<br>val [encryptedMetadata](encrypted-metadata.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>AES-GCM encrypted JSON containing display name, MIME type, kind, and OCR result. |
| [encryptionVersion](encryption-version.md) | [release]<br>val [encryptionVersion](encryption-version.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)<br>format/key-contract version stored with the remote metadata. |
| [filePath](file-path.md) | [release]<br>val [filePath](file-path.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>app private path containing ciphertext in the [com.olive.app.security.MediaCipher](../../com.olive.app.security/-media-cipher/index.md) container format. |
| [kind](kind.md) | [release]<br>val [kind](kind.md): [MediaKind](../-media-kind/index.md) |
| [ocrReview](ocr-review.md) | [release]<br>val [ocrReview](ocr-review.md): [OcrReview](../-ocr-review/index.md) |
| [wrappedKeys](wrapped-keys.md) | [release]<br>val [wrappedKeys](wrapped-keys.md): [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;<br>per-user copies of the media AES key, wrapped with each allowed user's public key. |