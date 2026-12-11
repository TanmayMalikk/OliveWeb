//[app](../../../index.md)/[com.olive.app.security](../index.md)/[EncryptionUtils](index.md)/[decryptText](decrypt-text.md)

# decryptText

[release]\
fun [decryptText](decrypt-text.md)(encryptedBase64: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), key: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)

Decrypts a Base64 encoded string back into readable plaintext.

#### Parameters

release

| | |
|---|---|
| key | AES key used to decrypt the text. |