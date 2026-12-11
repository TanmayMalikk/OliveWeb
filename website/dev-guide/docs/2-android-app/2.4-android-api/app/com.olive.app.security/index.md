//[app](../../index.md)/[com.olive.app.security](index.md)

# Package-level declarations

## Types

| Name | Summary |
|---|---|
| [AccountKeysetWrappedKey](-account-keyset-wrapped-key/index.md) | [release]<br>data class [AccountKeysetWrappedKey](-account-keyset-wrapped-key/index.md)(val keyId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val epoch: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val algorithm: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val wrappedKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Opaque AES-key copy encrypted for one recoverable account keyset. |
| [CoverStateStore](-cover-state-store/index.md) | [release]<br>class [CoverStateStore](-cover-state-store/index.md)(vault: [EncryptedVault](-encrypted-vault/index.md)) |
| [DeviceEnrollment](-device-enrollment/index.md) | [release]<br>data class [DeviceEnrollment](-device-enrollment/index.md)(val uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val triggerHash: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val role: [AccountRole](../com.olive.app.data.account/-account-role/index.md) = AccountRole.USER, val entryMethod: [SafeEntryMethod](-safe-entry-method/index.md) = SafeEntryMethod.APP_PIN, val hasAppPin: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = true, val pinLength: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)? = null) |
| [DeviceLockChallenge](-device-lock-challenge/index.md) | [release]<br>class [DeviceLockChallenge](-device-lock-challenge/index.md) : DeviceAuthenticationChallenge |
| [DeviceSession](-device-session/index.md) | [release]<br>data class [DeviceSession](-device-session/index.md)(val enrollment: [DeviceEnrollment](-device-enrollment/index.md), val profile: [UserProfile](../com.olive.app.data.account/-user-profile/index.md)) |
| [DeviceStore](-device-store/index.md) | [release]<br>class [DeviceStore](-device-store/index.md)(vault: [EncryptedVault](-encrypted-vault/index.md), activityVault: [EncryptedVault](-encrypted-vault/index.md)) |
| [EncryptedVault](-encrypted-vault/index.md) | [release]<br>class [EncryptedVault](-encrypted-vault/index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), mode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) : [JsonVault](-json-vault/index.md) |
| [EncryptionUtils](-encryption-utils/index.md) | [release]<br>object [EncryptionUtils](-encryption-utils/index.md) |
| [GateState](-gate-state/index.md) | [release]<br>data class [GateState](-gate-state/index.md)(val failures: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 0) |
| [IdlePolicy](-idle-policy/index.md) | [release]<br>object [IdlePolicy](-idle-policy/index.md) |
| [InputPolicy](-input-policy/index.md) | [release]<br>object [InputPolicy](-input-policy/index.md) |
| [JsonVault](-json-vault/index.md) | [release]<br>interface [JsonVault](-json-vault/index.md)<br>Small JSON persistence contract that keeps cache/index tests independent from Android Keystore. |
| [KeyManager](-key-manager/index.md) | [release]<br>object [KeyManager](-key-manager/index.md) |
| [MediaCipher](-media-cipher/index.md) | [release]<br>object [MediaCipher](-media-cipher/index.md)<br>Versioned streaming AES-256-GCM container for media stored outside Firestore. |
| [PinResult](-pin-result/index.md) | [release]<br>sealed interface [PinResult](-pin-result/index.md) |
| [SafeEntryMethod](-safe-entry-method/index.md) | [release]<br>enum class [SafeEntryMethod](-safe-entry-method/index.md) : [Enum](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-enum/index.html)&lt;[SafeEntryMethod](-safe-entry-method/index.md)&gt; |
| [SecretVerifier](-secret-verifier/index.md) | [release]<br>object [SecretVerifier](-secret-verifier/index.md) |

## Functions

| Name | Summary |
|---|---|
| [child](child.md) | [release]<br>fun [JSONObject](https://developer.android.com/reference/kotlin/org/json/JSONObject.html).[child](child.md)(name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [JSONObject](https://developer.android.com/reference/kotlin/org/json/JSONObject.html)<br>Returns an existing JSON section or adds an empty one when it is missing. |