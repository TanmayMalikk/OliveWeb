//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipPushTokenRegistration](index.md)

# VoipPushTokenRegistration

[release]\
object [VoipPushTokenRegistration](index.md)

## Functions

| Name | Summary |
|---|---|
| [configureForRole](configure-for-role.md) | [release]<br>suspend fun [configureForRole](configure-for-role.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), role: [AccountRole](../../com.olive.app.data.account/-account-role/index.md))<br>Personal accounts can receive calls. Organization accounts remove any token left by a previous user. |
| [registerCurrentToken](register-current-token.md) | [release]<br>suspend fun [registerCurrentToken](register-current-token.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html))<br>Registers the current device token once the user is signed in. |
| [registerForTokenUpdates](register-for-token-updates.md) | [release]<br>suspend fun [registerForTokenUpdates](register-for-token-updates.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html))<br>Subscribes to Firebase messaging updates and uploads the latest push token. |
| [rotateCurrentToken](rotate-current-token.md) | [release]<br>suspend fun [rotateCurrentToken](rotate-current-token.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html))<br>Replaces the existing push token with a fresh installation ID. |
| [unregisterCurrentDevice](unregister-current-device.md) | [release]<br>suspend fun [unregisterCurrentDevice](unregister-current-device.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html))<br>Removes this device's call-invitation token from the server on sign out. |