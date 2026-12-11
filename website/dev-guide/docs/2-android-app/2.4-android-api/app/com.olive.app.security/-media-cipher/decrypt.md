//[app](../../../index.md)/[com.olive.app.security](../index.md)/[MediaCipher](index.md)/[decrypt](decrypt.md)

# decrypt

[release]\
fun [decrypt](decrypt.md)(input: [InputStream](https://developer.android.com/reference/kotlin/java/io/InputStream.html), output: [OutputStream](https://developer.android.com/reference/kotlin/java/io/OutputStream.html), key: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html), onProgress: ([Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html) = {})

Validates the versioned header and streams authenticated plaintext to [output](decrypt.md). Callers should write to a temporary file and publish it only after this method returns, because GCM authenticates the final tag at the end of the stream.

#### Parameters

release

| | |
|---|---|
| input | Encrypted container stream to read. |
| output | Stream that receives the authenticated plaintext. |
| key | Content key used for AES-GCM decryption. |
| onProgress | Called with the number of bytes processed so far. |