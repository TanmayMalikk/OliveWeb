//[app](../../../index.md)/[com.olive.app.notification](../index.md)/[LocalNotificationEventHandler](index.md)

# LocalNotificationEventHandler

[release]\
object [LocalNotificationEventHandler](index.md)

## Functions

| Name | Summary |
|---|---|
| [cancel](cancel.md) | [release]<br>fun [cancel](cancel.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html))<br>Cancels the scheduled notification check and removes the device's FCM token when signing out. |
| [pauseForegroundListeners](pause-foreground-listeners.md) | [release]<br>fun [pauseForegroundListeners](pause-foreground-listeners.md)()<br>The unlocked messaging UI has its own listeners. Pause these to avoid reading the same documents twice. |
| [start](start.md) | [release]<br>fun [start](start.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html))<br>Starts FCM registration and foreground listeners for account events that create local notifications. |