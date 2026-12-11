//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipManager](index.md)/[declineCall](decline-call.md)

# declineCall

[release]\
suspend fun [declineCall](decline-call.md)(callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), userId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [VoipCall](../-voip-call/index.md)

Declines the incoming VoIP call and closes its session.

#### Parameters

release

| | |
|---|---|
| callId | Incoming call to decline. |