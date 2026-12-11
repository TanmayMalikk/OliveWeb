//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentDataSource](index.md)/[approveCurrentAccountDevices](approve-current-account-devices.md)

# approveCurrentAccountDevices

[release]\
abstract suspend fun [approveCurrentAccountDevices](approve-current-account-devices.md)(document: [SafetyDocument](../-safety-document/index.md), currentUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Gives this account's registered phones and browsers encrypted copies of the document key.

#### Parameters

release

| | |
|---|---|
| document | Document whose key copies are issued to this account's devices. |
| username | Username of the current account. |