//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipManager](index.md)/[startCall](start-call.md)

# startCall

[release]\
suspend fun [startCall](start-call.md)(name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callerId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), participantIds: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, callerName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = name, conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [VoipCall](../-voip-call/index.md)

Creates a new call record and invites each selected participant.

#### Parameters

release

| | |
|---|---|
| name | Display name for the new call. |
| callerId | Firebase UID of the caller initiating the call. |
| conversationId | Conversation whose participants are invited to the call. |