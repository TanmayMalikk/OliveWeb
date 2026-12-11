//[app](../../../index.md)/[com.olive.app.security](../index.md)/[DeviceStore](index.md)/[cacheProfile](cache-profile.md)

# cacheProfile

[release]\
fun [cacheProfile](cache-profile.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), profile: [UserProfile](../../com.olive.app.data.account/-user-profile/index.md), pending: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, audit: [SettingsEvent](../../com.olive.app.data.account/-settings-event/index.md)? = null)

Replaces the phone's saved copy of an account profile.

#### Parameters

release

| | |
|---|---|
| uid | Account whose saved profile is replaced. |
| profile | Profile to save on this phone. |