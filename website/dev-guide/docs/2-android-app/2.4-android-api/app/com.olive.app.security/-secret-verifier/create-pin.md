//[app](../../../index.md)/[com.olive.app.security](../index.md)/[SecretVerifier](index.md)/[createPin](create-pin.md)

# createPin

[release]\
fun [createPin](create-pin.md)(pin: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)

The PIN stays in the Keystore encrypted phone vault. Fewer rounds make local unlock quick.

#### Parameters

release

| | |
|---|---|
| pin | PIN to hash into a verifier. |