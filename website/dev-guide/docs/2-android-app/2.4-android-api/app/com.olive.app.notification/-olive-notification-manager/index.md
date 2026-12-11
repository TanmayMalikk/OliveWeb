//[app](../../../index.md)/[com.olive.app.notification](../index.md)/[OliveNotificationManager](index.md)

# OliveNotificationManager

[release]\
object [OliveNotificationManager](index.md)

## Properties

| Name | Summary |
|---|---|
| [EXTRA_INCOMING_CALL_CALLER_ID](-e-x-t-r-a_-i-n-c-o-m-i-n-g_-c-a-l-l_-c-a-l-l-e-r_-i-d.md) | [release]<br>const val [EXTRA_INCOMING_CALL_CALLER_ID](-e-x-t-r-a_-i-n-c-o-m-i-n-g_-c-a-l-l_-c-a-l-l-e-r_-i-d.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [EXTRA_INCOMING_CALL_ID](-e-x-t-r-a_-i-n-c-o-m-i-n-g_-c-a-l-l_-i-d.md) | [release]<br>const val [EXTRA_INCOMING_CALL_ID](-e-x-t-r-a_-i-n-c-o-m-i-n-g_-c-a-l-l_-i-d.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [EXTRA_INCOMING_CALL_NAME](-e-x-t-r-a_-i-n-c-o-m-i-n-g_-c-a-l-l_-n-a-m-e.md) | [release]<br>const val [EXTRA_INCOMING_CALL_NAME](-e-x-t-r-a_-i-n-c-o-m-i-n-g_-c-a-l-l_-n-a-m-e.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |

## Functions

| Name | Summary |
|---|---|
| [createNotificationChannels](create-notification-channels.md) | [release]<br>fun [createNotificationChannels](create-notification-channels.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html))<br>Creates notification channels. |
| [showIncomingCall](show-incoming-call.md) | [release]<br>fun [showIncomingCall](show-incoming-call.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callerId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Displays a high priority incoming call notification with a 20-second timeout. |
| [showSafeUpdate](show-safe-update.md) | [release]<br>fun [showSafeUpdate](show-safe-update.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), body: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = R.string.notification_safe_app_activity, tag: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null)<br>Displays safe update. |