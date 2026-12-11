//[app](../../../index.md)/[com.olive.app.security](../index.md)/[DeviceStore](index.md)/[restoreActive](restore-active.md)

# restoreActive

[release]\
fun [restoreActive](restore-active.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [DeviceEnrollment](../-device-enrollment/index.md)?

A package update can leave Firebase signed in while the local active pointer is missing. Relink only a saved enrollment.

#### Parameters

release

| | |
|---|---|
| uid | Account to relink as the active account. |