//[app](../../../index.md)/[com.olive.app.security](../index.md)/[KeyManager](index.md)/[unwrapFirstWithEnvelope](unwrap-first-with-envelope.md)

# unwrapFirstWithEnvelope

[release]\
fun [unwrapFirstWithEnvelope](unwrap-first-with-envelope.md)(wrappedKeysBase64: [Iterable](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-iterable/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, keyWrapVersion: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)? = null): [KeyManager.UnwrappedKeyEnvelope](-unwrapped-key-envelope/index.md)

Returns both the successful envelope and its key so callers cache only usable key copies.