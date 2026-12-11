//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[AccountRepository](index.md)/[recordDeviceSignIn](record-device-sign-in.md)

# recordDeviceSignIn

[release]\
open suspend fun [recordDeviceSignIn](record-device-sign-in.md)(deviceId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), registerOnly: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false)

Records one device sign in for cross device security alerts.

#### Parameters

release

| | |
|---|---|
| deviceId | The ID of the device participating in the operation. |
| registerOnly | Whether the request should only register this device. |