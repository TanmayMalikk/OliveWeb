//[app](../../../index.md)/[com.olive.app.security](../index.md)/[SecretVerifier](index.md)

# SecretVerifier

[release]\
object [SecretVerifier](index.md)

## Functions

| Name | Summary |
|---|---|
| [create](create.md) | [release]<br>fun [create](create.md)(secret: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Creates a salted PIN verifier without storing the PIN itself. |
| [createPin](create-pin.md) | [release]<br>fun [createPin](create-pin.md)(pin: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>The PIN stays in the Keystore encrypted phone vault. Fewer rounds make local unlock quick. |
| [createTrigger](create-trigger.md) | [release]<br>fun [createTrigger](create-trigger.md)(normalized: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Creates trigger. |
| [matches](matches.md) | [release]<br>fun [matches](matches.md)(secret: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), encoded: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)<br>Checks entered text against a saved verifier in constant time. |
| [pinNeedsUpgrade](pin-needs-upgrade.md) | [release]<br>fun [pinNeedsUpgrade](pin-needs-upgrade.md)(encoded: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)<br>Detects older PIN records that need stronger hashing after a valid sign in. |