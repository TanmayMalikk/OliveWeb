//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[OliveFirebaseMessagingService](index.md)

# OliveFirebaseMessagingService

[release]\
class [OliveFirebaseMessagingService](index.md) : FirebaseMessagingService

## Constructors

| | |
|---|---|
| [OliveFirebaseMessagingService](-olive-firebase-messaging-service.md) | [release]<br>constructor() |

## Functions

| Name | Summary |
|---|---|
| [onMessageReceived](on-message-received.md) | [release]<br>open override fun [onMessageReceived](on-message-received.md)(message: RemoteMessage)<br>Processes an incoming Firebase Cloud Messaging data or notification payload. |
| [onRegistered](on-registered.md) | [release]<br>open override fun [onRegistered](on-registered.md)(installationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Handles registration completion with the updated Firebase installation identifier. |