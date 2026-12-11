//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[FirebaseAccountRepository](index.md)/[recordDeviceSignIn](record-device-sign-in.md)

# recordDeviceSignIn

[release]\
open suspend override fun [recordDeviceSignIn](record-device-sign-in.md)(deviceId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), registerOnly: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false)

Records this Android installation for cross device sign in notifications.

#### Parameters

release

| | |
|---|---|
| deviceId | The ID of the device participating in the operation. |
| registerOnly | Whether the request should only register this device. |