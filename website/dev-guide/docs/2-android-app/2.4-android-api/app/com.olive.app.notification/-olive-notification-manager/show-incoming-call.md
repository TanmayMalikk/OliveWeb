//[app](../../../index.md)/[com.olive.app.notification](../index.md)/[OliveNotificationManager](index.md)/[showIncomingCall](show-incoming-call.md)

# showIncomingCall

[release]\
fun [showIncomingCall](show-incoming-call.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callerId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Displays a high priority incoming call notification with a 20-second timeout.

#### Parameters

release

| | |
|---|---|
| context | Context used to build and post the call notification. |
| callId | ID of the incoming VoIP call, used for the notification and intent. |
| callerId | Firebase UID of the caller, passed to the call screen. |