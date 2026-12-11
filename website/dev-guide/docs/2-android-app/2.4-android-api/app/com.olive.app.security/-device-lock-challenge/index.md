//[app](../../../index.md)/[com.olive.app.security](../index.md)/[DeviceLockChallenge](index.md)

# DeviceLockChallenge

[release]\
class [DeviceLockChallenge](index.md) : DeviceAuthenticationChallenge

## Properties

| Name | Summary |
|---|---|
| [enrolling](enrolling.md) | [release]<br>open override val [enrolling](enrolling.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) |
| [promptCipher](prompt-cipher.md) | [release]<br>open override val [promptCipher](prompt-cipher.md): [Cipher](https://developer.android.com/reference/kotlin/javax/crypto/Cipher.html)? |

## Functions

| Name | Summary |
|---|---|
| [legacyCipher](legacy-cipher.md) | [release]<br>open override fun [legacyCipher](legacy-cipher.md)(): [Cipher](https://developer.android.com/reference/kotlin/javax/crypto/Cipher.html)<br>Creates the legacy cipher that protects app security. |