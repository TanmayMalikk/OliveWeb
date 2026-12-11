//[app](../../../index.md)/[com.olive.app.security](../index.md)/[MediaCipher](index.md)/[encrypt](encrypt.md)

# encrypt

[release]\
fun [encrypt](encrypt.md)(input: [InputStream](https://developer.android.com/reference/kotlin/java/io/InputStream.html), output: [OutputStream](https://developer.android.com/reference/kotlin/java/io/OutputStream.html), key: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html), onProgress: ([Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html) = {})

Streams plaintext from [input](encrypt.md) and writes one complete authenticated container to [output](encrypt.md). Neither the whole plaintext nor ciphertext is retained in memory.

#### Parameters

release

| | |
|---|---|
| input | Plaintext stream to encrypt. |
| output | Stream that receives the encrypted container. |
| key | Content key used for AES-GCM encryption. |
| onProgress | Called with the number of bytes processed so far. |