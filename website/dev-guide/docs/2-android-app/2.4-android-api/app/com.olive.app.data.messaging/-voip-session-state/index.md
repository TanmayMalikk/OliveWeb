//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipSessionState](index.md)

# VoipSessionState

sealed interface [VoipSessionState](index.md)

Represents the current state of a VoIP session.

#### Inheritors

| |
|---|
| [Idle](-idle/index.md) |
| [Connecting](-connecting/index.md) |
| [Active](-active/index.md) |
| [Leaving](-leaving/index.md) |
| [Error](-error/index.md) |

## Types

| Name | Summary |
|---|---|
| [Active](-active/index.md) | [release]<br>data class [Active](-active/index.md)(val call: [VoipCall](../-voip-call/index.md), val microphoneMuted: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html), val speakerEnabled: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, val remoteParticipantCount: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 0, val connectedAtElapsedRealtime: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)? = null) : [VoipSessionState](index.md) |
| [Connecting](-connecting/index.md) | [release]<br>data class [Connecting](-connecting/index.md)(val call: [VoipCall](../-voip-call/index.md)) : [VoipSessionState](index.md) |
| [Error](-error/index.md) | [release]<br>data class [Error](-error/index.md)(val call: [VoipCall](../-voip-call/index.md)?, val message: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) : [VoipSessionState](index.md) |
| [Idle](-idle/index.md) | [release]<br>data object [Idle](-idle/index.md) : [VoipSessionState](index.md) |
| [Leaving](-leaving/index.md) | [release]<br>data class [Leaving](-leaving/index.md)(val call: [VoipCall](../-voip-call/index.md)) : [VoipSessionState](index.md) |