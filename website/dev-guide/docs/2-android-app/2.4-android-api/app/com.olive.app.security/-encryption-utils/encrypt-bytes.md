//[app](../../../index.md)/[com.olive.app.security](../index.md)/[EncryptionUtils](index.md)/[encryptBytes](encrypt-bytes.md)

# encryptBytes

[release]\
fun [encryptBytes](encrypt-bytes.md)(plaintext: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html), secretKey: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)): [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)

Encrypts binary data with AES-GCM.

The returned payload contains the random IV followed by the authenticated ciphertext ciphertext and 16-byte authentication tag.

#### Parameters

release

| | |
|---|---|
| plaintext | Plaintext bytes to encrypt. |