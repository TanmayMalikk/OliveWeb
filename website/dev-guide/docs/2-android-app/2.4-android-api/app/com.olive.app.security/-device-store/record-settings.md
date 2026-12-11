//[app](../../../index.md)/[com.olive.app.security](../index.md)/[DeviceStore](index.md)/[recordSettings](record-settings.md)

# recordSettings

[release]\
fun [recordSettings](record-settings.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), event: [SettingsEvent](../../com.olive.app.data.account/-settings-event/index.md))

Delegate activity storage so PIN/account state remains isolated from history merging.

#### Parameters

release

| | |
|---|---|
| uid | Account that owns the settings change. |
| event | Settings change to record. |