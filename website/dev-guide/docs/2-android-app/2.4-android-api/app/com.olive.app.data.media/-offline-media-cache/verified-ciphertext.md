//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OfflineMediaCache](index.md)/[verifiedCiphertext](verified-ciphertext.md)

# verifiedCiphertext

[release]\

@[Synchronized](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-synchronized/index.html)

fun [verifiedCiphertext](verified-ciphertext.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), document: [SafetyDocument](../../com.olive.app.data.safety/-safety-document/index.md)): [File](https://developer.android.com/reference/kotlin/java/io/File.html)?

Performs the expensive hash check only when bytes are about to be decrypted.

#### Parameters

release

| | |
|---|---|
| uid | Account that owns the cached ciphertext. |
| document | Document whose ciphertext is verified before use. |