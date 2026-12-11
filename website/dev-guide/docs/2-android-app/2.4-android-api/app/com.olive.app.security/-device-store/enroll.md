//[app](../../../index.md)/[com.olive.app.security](../index.md)/[DeviceStore](index.md)/[enroll](enroll.md)

# enroll

[release]\
fun [enroll](enroll.md)(identity: [AccountIdentity](../../com.olive.app.data.account/-account-identity/index.md), profile: [UserProfile](../../com.olive.app.data.account/-user-profile/index.md), pin: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [DeviceEnrollment](../-device-enrollment/index.md)

Creates a PIN-based device enrollment and saves the protected account key.

#### Parameters

release

| | |
|---|---|
| identity | Account identity whose UID becomes the active enrollment. |
| profile | Profile saved with the new enrollment. |
| pin | New app PIN to verify and store. |