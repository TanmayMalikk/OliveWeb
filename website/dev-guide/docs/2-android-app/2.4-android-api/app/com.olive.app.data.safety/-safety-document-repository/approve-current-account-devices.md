//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentRepository](index.md)/[approveCurrentAccountDevices](approve-current-account-devices.md)

# approveCurrentAccountDevices

[release]\
open suspend override fun [approveCurrentAccountDevices](approve-current-account-devices.md)(document: [SafetyDocument](../-safety-document/index.md), currentUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Gives every registered device on this account its own wrapped document key.

#### Parameters

release

| | |
|---|---|
| document | Document whose key copies are issued to this account's devices. |
| username | Username of the current account. |