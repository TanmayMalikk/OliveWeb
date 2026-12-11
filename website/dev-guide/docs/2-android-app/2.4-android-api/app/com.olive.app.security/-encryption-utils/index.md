//[app](../../../index.md)/[com.olive.app.security](../index.md)/[EncryptionUtils](index.md)

# EncryptionUtils

[release]\
object [EncryptionUtils](index.md)

## Functions

| Name | Summary |
|---|---|
| [decodeStringToKey](decode-string-to-key.md) | [release]<br>fun [decodeStringToKey](decode-string-to-key.md)(base64Key: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)<br>Encryption utils. Converts string to key. |
| [decryptBytes](decrypt-bytes.md) | [release]<br>fun [decryptBytes](decrypt-bytes.md)(encryptedPayload: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html), secretKey: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)): [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)<br>Decrypts and authenticates a payload produced by [encryptBytes](encrypt-bytes.md). |
| [decryptText](decrypt-text.md) | [release]<br>fun [decryptText](decrypt-text.md)(encryptedBase64: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), key: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Decrypts a Base64 encoded string back into readable plaintext. |
| [encodeKeyToString](encode-key-to-string.md) | [release]<br>fun [encodeKeyToString](encode-key-to-string.md)(key: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Helper functions to convert the raw AES key into a string so it can be securely wrapped/stored later. |
| [encryptBytes](encrypt-bytes.md) | [release]<br>fun [encryptBytes](encrypt-bytes.md)(plaintext: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html), secretKey: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)): [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)<br>Encrypts binary data with AES-GCM. |
| [encryptText](encrypt-text.md) | [release]<br>fun [encryptText](encrypt-text.md)(plaintext: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), key: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Encrypts a plaintext string and returns a Base64 encoded string. Safe to store directly in Firestore NoSQL documents. |
| [generateSymmetricKey](generate-symmetric-key.md) | [release]<br>fun [generateSymmetricKey](generate-symmetric-key.md)(): [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)<br>Generates a secure symmetric key. Used for encrypting notes or generating the Group Chat Room Key. |