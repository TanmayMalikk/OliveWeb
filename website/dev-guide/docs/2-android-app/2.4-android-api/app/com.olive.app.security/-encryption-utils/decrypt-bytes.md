//[app](../../../index.md)/[com.olive.app.security](../index.md)/[EncryptionUtils](index.md)/[decryptBytes](decrypt-bytes.md)

# decryptBytes

[release]\
fun [decryptBytes](decrypt-bytes.md)(encryptedPayload: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html), secretKey: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)): [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)

Decrypts and authenticates a payload produced by [encryptBytes](encrypt-bytes.md).

#### Parameters

release

| | |
|---|---|
| encryptedPayload | Payload produced by encryptBytes, including its IV. |