//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipState](index.md)

# VoipState

sealed interface [VoipState](index.md)

#### Inheritors

| |
|---|
| [Idle](-idle/index.md) |
| [Ringing](-ringing/index.md) |
| [Active](-active/index.md) |
| [Error](-error/index.md) |

## Types

| Name | Summary |
|---|---|
| [Active](-active/index.md) | [release]<br>data class [Active](-active/index.md)(val callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val participantCount: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)) : [VoipState](index.md) |
| [Error](-error/index.md) | [release]<br>data class [Error](-error/index.md)(val message: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) : [VoipState](index.md) |
| [Idle](-idle/index.md) | [release]<br>data object [Idle](-idle/index.md) : [VoipState](index.md) |
| [Ringing](-ringing/index.md) | [release]<br>data class [Ringing](-ringing/index.md)(val callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val callName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val callerId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;) : [VoipState](index.md) |