//[app](../../../index.md)/[com.olive.app.security](../index.md)/[DeviceStore](index.md)/[verify](verify.md)

# verify

[release]\
fun [verify](verify.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), pin: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis()): [PinResult](../-pin-result/index.md)

Verify only the active User enrollment and count failures here. SessionAccess handles routing after the result.

#### Parameters

release

| | |
|---|---|
| uid | Account whose PIN is checked. |
| pin | PIN the user entered for verification. |
| now | Time used to check whether the PIN lockout has ended. |