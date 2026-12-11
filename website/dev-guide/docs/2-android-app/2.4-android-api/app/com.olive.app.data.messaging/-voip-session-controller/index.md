//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipSessionController](index.md)

# VoipSessionController

[release]\
class [VoipSessionController](index.md)(voipManager: [VoipManager](../-voip-manager/index.md), audioSession: [VoipAudioSession](../-voip-audio-session/index.md), elapsedRealtime: () -&gt; [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = android.os.SystemClock::elapsedRealtime)

Coordinates VoIP API calls and LiveKit audio sessions.

## Constructors

| | |
|---|---|
| [VoipSessionController](-voip-session-controller.md) | [release]<br>constructor(voipManager: [VoipManager](../-voip-manager/index.md), audioSession: [VoipAudioSession](../-voip-audio-session/index.md), elapsedRealtime: () -&gt; [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = android.os.SystemClock::elapsedRealtime) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Properties

| Name | Summary |
|---|---|
| [state](state.md) | [release]<br>val [state](state.md): StateFlow&lt;[VoipSessionState](../-voip-session-state/index.md)&gt; |

## Functions

| Name | Summary |
|---|---|
| [acceptAndJoin](accept-and-join.md) | [release]<br>suspend fun [acceptAndJoin](accept-and-join.md)(callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), userId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [VoipCall](../-voip-call/index.md)<br>Accepts and join. |
| [dismiss](dismiss.md) | [release]<br>suspend fun [dismiss](dismiss.md)()<br>Closes an unrecoverable/stale call screen without making another failing server request. |
| [endCall](end-call.md) | [release]<br>suspend fun [endCall](end-call.md)()<br>Ends call. |
| [joinCall](join-call.md) | [release]<br>suspend fun [joinCall](join-call.md)(call: [VoipCall](../-voip-call/index.md)): [VoipCall](../-voip-call/index.md)<br>Joins call. |
| [leaveCall](leave-call.md) | [release]<br>suspend fun [leaveCall](leave-call.md)()<br>Leaves call. |
| [rejoinCall](rejoin-call.md) | [release]<br>suspend fun [rejoinCall](rejoin-call.md)(callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [VoipCall](../-voip-call/index.md)<br>Computes rejoin call. |
| [setMicrophoneMuted](set-microphone-muted.md) | [release]<br>suspend fun [setMicrophoneMuted](set-microphone-muted.md)(muted: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html))<br>Sets microphone muted. |
| [setSpeakerEnabled](set-speaker-enabled.md) | [release]<br>suspend fun [setSpeakerEnabled](set-speaker-enabled.md)(enabled: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html))<br>Sets speaker enabled. |
| [startAndJoin](start-and-join.md) | [release]<br>suspend fun [startAndJoin](start-and-join.md)(name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callerId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), participantIds: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, callerName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = name, conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;direct&quot;): [VoipCall](../-voip-call/index.md)<br>Starts and join. |