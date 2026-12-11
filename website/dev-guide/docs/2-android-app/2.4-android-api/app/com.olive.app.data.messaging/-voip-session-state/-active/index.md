//[app](../../../../index.md)/[com.olive.app.data.messaging](../../index.md)/[VoipSessionState](../index.md)/[Active](index.md)

# Active

[release]\
data class [Active](index.md)(val call: [VoipCall](../../-voip-call/index.md), val microphoneMuted: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html), val speakerEnabled: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, val remoteParticipantCount: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 0, val connectedAtElapsedRealtime: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)? = null) : [VoipSessionState](../index.md)

## Constructors

| | |
|---|---|
| [Active](-active.md) | [release]<br>constructor(call: [VoipCall](../../-voip-call/index.md), microphoneMuted: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html), speakerEnabled: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, remoteParticipantCount: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 0, connectedAtElapsedRealtime: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)? = null) |

## Properties

| Name | Summary |
|---|---|
| [call](call.md) | [release]<br>val [call](call.md): [VoipCall](../../-voip-call/index.md) |
| [connectedAtElapsedRealtime](connected-at-elapsed-realtime.md) | [release]<br>val [connectedAtElapsedRealtime](connected-at-elapsed-realtime.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)? |
| [microphoneMuted](microphone-muted.md) | [release]<br>val [microphoneMuted](microphone-muted.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) |
| [remoteParticipantCount](remote-participant-count.md) | [release]<br>val [remoteParticipantCount](remote-participant-count.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) |
| [speakerEnabled](speaker-enabled.md) | [release]<br>val [speakerEnabled](speaker-enabled.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) |