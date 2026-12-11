//[app](../../../index.md)/[com.olive.app.security](../index.md)/[EncryptionUtils](index.md)/[encodeKeyToString](encode-key-to-string.md)

# encodeKeyToString

[release]\
fun [encodeKeyToString](encode-key-to-string.md)(key: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)

Helper functions to convert the raw AES key into a string so it can be securely wrapped/stored later.

#### Parameters

release

| | |
|---|---|
| key | Key whose raw bytes are encoded. |