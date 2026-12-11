//[app](../../../index.md)/[com.olive.app.security](../index.md)/[DeviceEnrollment](index.md)

# DeviceEnrollment

[release]\
data class [DeviceEnrollment](index.md)(val uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val triggerHash: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val role: [AccountRole](../../com.olive.app.data.account/-account-role/index.md) = AccountRole.USER, val entryMethod: [SafeEntryMethod](../-safe-entry-method/index.md) = SafeEntryMethod.APP_PIN, val hasAppPin: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = true, val pinLength: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)? = null)

## Constructors

| | |
|---|---|
| [DeviceEnrollment](-device-enrollment.md) | [release]<br>constructor(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), triggerHash: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../../com.olive.app.data.account/-account-role/index.md) = AccountRole.USER, entryMethod: [SafeEntryMethod](../-safe-entry-method/index.md) = SafeEntryMethod.APP_PIN, hasAppPin: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = true, pinLength: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)? = null) |

## Properties

| Name | Summary |
|---|---|
| [entryMethod](entry-method.md) | [release]<br>val [entryMethod](entry-method.md): [SafeEntryMethod](../-safe-entry-method/index.md) |
| [hasAppPin](has-app-pin.md) | [release]<br>val [hasAppPin](has-app-pin.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) |
| [pinLength](pin-length.md) | [release]<br>val [pinLength](pin-length.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)? |
| [role](role.md) | [release]<br>val [role](role.md): [AccountRole](../../com.olive.app.data.account/-account-role/index.md) |
| [triggerHash](trigger-hash.md) | [release]<br>val [triggerHash](trigger-hash.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [uid](uid.md) | [release]<br>val [uid](uid.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |