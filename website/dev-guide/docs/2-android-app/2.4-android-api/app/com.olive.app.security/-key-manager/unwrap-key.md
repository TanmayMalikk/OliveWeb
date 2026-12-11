//[app](../../../index.md)/[com.olive.app.security](../index.md)/[KeyManager](index.md)/[unwrapKey](unwrap-key.md)

# unwrapKey

[release]\
fun [unwrapKey](unwrap-key.md)(wrappedKeyBase64: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), keyWrapVersion: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)? = null): [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)

Unwraps (Decrypts) the Base64 string back into a usable AES SecretKey. Uses the user's secure hardware Private Key.

[release]\
fun [unwrapKey](unwrap-key.md)(wrappedKeyBase64: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), privateKey: [PrivateKey](https://developer.android.com/reference/kotlin/java/security/PrivateKey.html), keyWrapVersion: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)? = null): [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)

Opens a File DEK with an unlocked account private key during the keyset migration.

#### Return

The symmetric encryption key recovered from the wrapper.

#### Parameters

release

| | |
|---|---|
| wrappedKeyBase64 | The Base64 encoded wrapped encryption key. |
| privateKey | The private key used to unwrap the symmetric key. |
| keyWrapVersion | The wrapping format version used to select compatible OAEP settings. |