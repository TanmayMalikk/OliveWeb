//[app](../../../index.md)/[com.olive.app.security](../index.md)/[KeyManager](index.md)/[wrapKey](wrap-key.md)

# wrapKey

[release]\
fun [wrapKey](wrap-key.md)(secretKey: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html), publicKey: [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)

Wraps (Encrypts) the AES SecretKey using an RSA Public Key. Returns a Base64 string safe for Firestore.

[release]\
fun [wrapKey](wrap-key.md)(secretKey: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html), publicKey: [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html), mgf1Digest: [MGF1ParameterSpec](https://developer.android.com/reference/kotlin/java/security/spec/MGF1ParameterSpec.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)

Secure messaging, uses the mask digest declared by the receiving device.