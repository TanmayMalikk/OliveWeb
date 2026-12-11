//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipPushTokenRegistration](index.md)/[configureForRole](configure-for-role.md)

# configureForRole

[release]\
suspend fun [configureForRole](configure-for-role.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), role: [AccountRole](../../com.olive.app.data.account/-account-role/index.md))

Personal accounts can receive calls. Organization accounts remove any token left by a previous user.

#### Parameters

release

| | |
|---|---|
| context | Context used to store the enabled flag and manage registration work. |
| role | Role that decides whether call invitations are enabled. |