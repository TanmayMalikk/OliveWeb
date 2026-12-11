//[app](../../../index.md)/[com.olive.app.security](../index.md)/[DeviceStore](index.md)/[enrollWithoutPin](enroll-without-pin.md)

# enrollWithoutPin

[release]\
fun [enrollWithoutPin](enroll-without-pin.md)(identity: [AccountIdentity](../../com.olive.app.data.account/-account-identity/index.md), profile: [UserProfile](../../com.olive.app.data.account/-user-profile/index.md)): [DeviceEnrollment](../-device-enrollment/index.md)

Safe contacts, staff, and admins use account login only, so their local session never stores a device PIN.

#### Parameters

release

| | |
|---|---|
| identity | Account identity enrolled without an app PIN. |
| profile | Profile saved for this account without an app PIN. |