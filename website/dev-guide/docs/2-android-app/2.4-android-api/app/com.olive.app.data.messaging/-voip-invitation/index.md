//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipInvitation](index.md)

# VoipInvitation

[release]\
data class [VoipInvitation](index.md)(val callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val callerId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val status: [VoipParticipantStatus](../-voip-participant-status/index.md), val expiresAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0)

## Constructors

| | |
|---|---|
| [VoipInvitation](-voip-invitation.md) | [release]<br>constructor(callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callerId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), status: [VoipParticipantStatus](../-voip-participant-status/index.md), expiresAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0) |

## Properties

| Name | Summary |
|---|---|
| [callerId](caller-id.md) | [release]<br>val [callerId](caller-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [callId](call-id.md) | [release]<br>val [callId](call-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [expiresAt](expires-at.md) | [release]<br>val [expiresAt](expires-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [name](name.md) | [release]<br>val [name](name.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [status](status.md) | [release]<br>val [status](status.md): [VoipParticipantStatus](../-voip-participant-status/index.md) |