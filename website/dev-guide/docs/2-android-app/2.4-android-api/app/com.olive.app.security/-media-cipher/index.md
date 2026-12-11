//[app](../../../index.md)/[com.olive.app.security](../index.md)/[MediaCipher](index.md)

# MediaCipher

[release]\
object [MediaCipher](index.md)

Versioned streaming AES-256-GCM container for media stored outside Firestore.

Binary layout, `magic(4) | version(1) | ivLength(1) | random IV(12) | ciphertext | GCM tag(16)`. The IV is generated independently for every encryption operation and is intentionally stored in the clear. Confidentiality comes from the secret key, while IV uniqueness protects GCM security. Authentication failure is reported by [Cipher.doFinal](https://developer.android.com/reference/kotlin/javax/crypto/Cipher.html#dofinal) during [decrypt](decrypt.md).

This object owns byte-format cryptography only. Key generation/wrapping belongs to [EncryptionUtils](../-encryption-utils/index.md)/[KeyManager](../-key-manager/index.md), preprocessing belongs to `MediaPreprocessor`, and network transfer belongs to `MediaUploadWorker`. That separation keeps cryptographic code independent of Android UI, Firebase, Cloudflare, and file-selection concerns.

## Properties

| Name | Summary |
|---|---|
| [AUTHENTICATIONTAGBYTES](-a-u-t-h-e-n-t-i-c-a-t-i-o-n-t-a-g-b-y-t-e-s.md) | [release]<br>const val [AUTHENTICATIONTAGBYTES](-a-u-t-h-e-n-t-i-c-a-t-i-o-n-t-a-g-b-y-t-e-s.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) |
| [HEADERBYTES](-h-e-a-d-e-r-b-y-t-e-s.md) | [release]<br>const val [HEADERBYTES](-h-e-a-d-e-r-b-y-t-e-s.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) |

## Functions

| Name | Summary |
|---|---|
| [decrypt](decrypt.md) | [release]<br>fun [decrypt](decrypt.md)(input: [InputStream](https://developer.android.com/reference/kotlin/java/io/InputStream.html), output: [OutputStream](https://developer.android.com/reference/kotlin/java/io/OutputStream.html), key: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html), onProgress: ([Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html) = {})<br>Validates the versioned header and streams authenticated plaintext to [output](decrypt.md). Callers should write to a temporary file and publish it only after this method returns, because GCM authenticates the final tag at the end of the stream. |
| [encrypt](encrypt.md) | [release]<br>fun [encrypt](encrypt.md)(input: [InputStream](https://developer.android.com/reference/kotlin/java/io/InputStream.html), output: [OutputStream](https://developer.android.com/reference/kotlin/java/io/OutputStream.html), key: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html), onProgress: ([Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html) = {})<br>Streams plaintext from [input](encrypt.md) and writes one complete authenticated container to [output](encrypt.md). Neither the whole plaintext nor ciphertext is retained in memory. |
| [encryptedSize](encrypted-size.md) | [release]<br>fun [encryptedSize](encrypted-size.md)(plainSize: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)<br>Returns the exact container size without reading or allocating the plaintext. |