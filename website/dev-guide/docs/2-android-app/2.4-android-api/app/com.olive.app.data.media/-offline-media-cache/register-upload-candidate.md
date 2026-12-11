//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OfflineMediaCache](index.md)/[registerUploadCandidate](register-upload-candidate.md)

# registerUploadCandidate

[release]\

@[Synchronized](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-synchronized/index.html)

fun [registerUploadCandidate](register-upload-candidate.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), documentId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), source: [File](https://developer.android.com/reference/kotlin/java/io/File.html), size: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), checksum: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Registers upload candidate.

#### Parameters

release

| | |
|---|---|
| uid | Account that registers the upload candidate. |
| documentId | Document that the encrypted upload belongs to. |
| source | App private file holding the encrypted upload. |
| size | Ciphertext size in bytes. |