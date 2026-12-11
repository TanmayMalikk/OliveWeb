//[app](../../../index.md)/[com.olive.app.security](../index.md)/[EncryptionUtils](index.md)/[encryptText](encrypt-text.md)

# encryptText

[release]\
fun [encryptText](encrypt-text.md)(plaintext: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), key: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)

Encrypts a plaintext string and returns a Base64 encoded string. Safe to store directly in Firestore NoSQL documents.

#### Parameters

release

| | |
|---|---|
| key | AES key used to encrypt the text. |