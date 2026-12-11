//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipSessionController](index.md)/[startAndJoin](start-and-join.md)

# startAndJoin

[release]\
suspend fun [startAndJoin](start-and-join.md)(name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callerId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), participantIds: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, callerName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = name, conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;direct&quot;): [VoipCall](../-voip-call/index.md)

Starts and join.

#### Parameters

release

| | |
|---|---|
| name | Display name for the new call. |
| callerId | Firebase UID of the caller initiating the call. |
| conversationId | Conversation the call belongs to, or &quot;direct&quot; for a one-to-one call. |