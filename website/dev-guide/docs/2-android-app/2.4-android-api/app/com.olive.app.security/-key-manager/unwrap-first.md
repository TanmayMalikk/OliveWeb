//[app](../../../index.md)/[com.olive.app.security](../index.md)/[KeyManager](index.md)/[unwrapFirst](unwrap-first.md)

# unwrapFirst

[release]\
fun [unwrapFirst](unwrap-first.md)(wrappedKeysBase64: [Iterable](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-iterable/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, keyWrapVersion: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)? = null): [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)

Tries the device specific key first and then the account recovery copy. Historical media can contain keys wrapped at different times with different OAEP profiles, so the record level encryption version must not prevent a compatible recipient key from being considered.