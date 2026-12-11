//[app](../../../index.md)/[com.olive.app.security](../index.md)/[DeviceStore](index.md)/[updateTrigger](update-trigger.md)

# updateTrigger

[release]\
fun [updateTrigger](update-trigger.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), profile: [UserProfile](../../com.olive.app.data.account/-user-profile/index.md), pending: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html), audit: [SettingsEvent](../../com.olive.app.data.account/-settings-event/index.md)? = null)

Saves the discreet trigger phrase and whether matching should ignore letter case.

#### Parameters

release

| | |
|---|---|
| uid | Account whose trigger phrase is updated. |
| profile | Profile whose trigger hash is saved. |