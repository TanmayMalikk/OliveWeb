//[app](../../../index.md)/[com.olive.app.security](../index.md)/[KeyManager](index.md)

# KeyManager

[release]\
object [KeyManager](index.md)

## Types

| Name | Summary |
|---|---|
| [UnwrappedKeyEnvelope](-unwrapped-key-envelope/index.md) | [release]<br>data class [UnwrappedKeyEnvelope](-unwrapped-key-envelope/index.md)(val wrappedKeyBase64: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val secretKey: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)) |

## Properties

| Name | Summary |
|---|---|
| [CURRENT_KEY_WRAP_VERSION](-c-u-r-r-e-n-t_-k-e-y_-w-r-a-p_-v-e-r-s-i-o-n.md) | [release]<br>const val [CURRENT_KEY_WRAP_VERSION](-c-u-r-r-e-n-t_-k-e-y_-w-r-a-p_-v-e-r-s-i-o-n.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 2 |

## Functions

| Name | Summary |
|---|---|
| [decodePublicKey](decode-public-key.md) | [release]<br>fun [decodePublicKey](decode-public-key.md)(base64Key: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html)<br>Converts a Base64 string from Firestore back into an RSA PublicKey. |
| [deviceId](device-id.md) | [release]<br>fun [deviceId](device-id.md)(publicKey: [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html) = getOrCreatePublicKey()): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Secure messaging, identifies this installation without exposing its private key. |
| [generateUserKeyPair](generate-user-key-pair.md) | [release]<br>fun [generateUserKeyPair](generate-user-key-pair.md)(): [KeyPair](https://developer.android.com/reference/kotlin/java/security/KeyPair.html)<br>Generates a persistent RSA Public/Private KeyPair in the Android Keystore. This should be called once when the user first creates their account. |
| [getOrCreatePublicKey](get-or-create-public-key.md) | [release]<br>fun [getOrCreatePublicKey](get-or-create-public-key.md)(): [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html)<br>Loads this device's key pair or creates it the first time it is needed. |
| [getPublicKey](get-public-key.md) | [release]<br>fun [getPublicKey](get-public-key.md)(): [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html)?<br>Retrieves the user's Public Key to encrypt AES keys before sending to Firestore. |
| [unwrapFirst](unwrap-first.md) | [release]<br>fun [unwrapFirst](unwrap-first.md)(wrappedKeysBase64: [Iterable](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-iterable/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, keyWrapVersion: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)? = null): [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)<br>Tries the device specific key first and then the account recovery copy. Historical media can contain keys wrapped at different times with different OAEP profiles, so the record level encryption version must not prevent a compatible recipient key from being considered. |
| [unwrapFirstWithEnvelope](unwrap-first-with-envelope.md) | [release]<br>fun [unwrapFirstWithEnvelope](unwrap-first-with-envelope.md)(wrappedKeysBase64: [Iterable](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-iterable/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, keyWrapVersion: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)? = null): [KeyManager.UnwrappedKeyEnvelope](-unwrapped-key-envelope/index.md)<br>Returns both the successful envelope and its key so callers cache only usable key copies. |
| [unwrapKey](unwrap-key.md) | [release]<br>fun [unwrapKey](unwrap-key.md)(wrappedKeyBase64: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), keyWrapVersion: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)? = null): [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)<br>Unwraps (Decrypts) the Base64 string back into a usable AES SecretKey. Uses the user's secure hardware Private Key.<br>[release]<br>fun [unwrapKey](unwrap-key.md)(wrappedKeyBase64: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), privateKey: [PrivateKey](https://developer.android.com/reference/kotlin/java/security/PrivateKey.html), keyWrapVersion: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)? = null): [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)<br>Opens a File DEK with an unlocked account private key during the keyset migration. |
| [wrapKey](wrap-key.md) | [release]<br>fun [wrapKey](wrap-key.md)(secretKey: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html), publicKey: [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Wraps (Encrypts) the AES SecretKey using an RSA Public Key. Returns a Base64 string safe for Firestore.<br>[release]<br>fun [wrapKey](wrap-key.md)(secretKey: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html), publicKey: [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html), mgf1Digest: [MGF1ParameterSpec](https://developer.android.com/reference/kotlin/java/security/spec/MGF1ParameterSpec.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Secure messaging, uses the mask digest declared by the receiving device. |