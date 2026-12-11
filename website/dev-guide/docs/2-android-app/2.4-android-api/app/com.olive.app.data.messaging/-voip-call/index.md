//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipCall](index.md)

# VoipCall

[release]\
data class [VoipCall](index.md)(val callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val callerId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val participants: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[VoipParticipant](../-voip-participant/index.md)&gt;, val callerName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val undeliveredInviteeIds: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; = emptyList(), val conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val status: [VoipCallStatus](../-voip-call-status/index.md) = VoipCallStatus.ACTIVE, val createdAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0, val expiresAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0, val acceptedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0, val endedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0, val endReason: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;)

## Constructors

| | |
|---|---|
| [VoipCall](-voip-call.md) | [release]<br>constructor(callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callerId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), participants: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[VoipParticipant](../-voip-participant/index.md)&gt;, callerName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, undeliveredInviteeIds: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; = emptyList(), conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, status: [VoipCallStatus](../-voip-call-status/index.md) = VoipCallStatus.ACTIVE, createdAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0, expiresAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0, acceptedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0, endedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0, endReason: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;) |

## Properties

| Name | Summary |
|---|---|
| [acceptedAt](accepted-at.md) | [release]<br>val [acceptedAt](accepted-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [callerId](caller-id.md) | [release]<br>val [callerId](caller-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [callerName](caller-name.md) | [release]<br>val [callerName](caller-name.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [callId](call-id.md) | [release]<br>val [callId](call-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [conversationId](conversation-id.md) | [release]<br>val [conversationId](conversation-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [createdAt](created-at.md) | [release]<br>val [createdAt](created-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [endedAt](ended-at.md) | [release]<br>val [endedAt](ended-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [endReason](end-reason.md) | [release]<br>val [endReason](end-reason.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [expiresAt](expires-at.md) | [release]<br>val [expiresAt](expires-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [name](name.md) | [release]<br>val [name](name.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [participants](participants.md) | [release]<br>val [participants](participants.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[VoipParticipant](../-voip-participant/index.md)&gt; |
| [status](status.md) | [release]<br>val [status](status.md): [VoipCallStatus](../-voip-call-status/index.md) |
| [undeliveredInviteeIds](undelivered-invitee-ids.md) | [release]<br>val [undeliveredInviteeIds](undelivered-invitee-ids.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; |

## Functions

| Name | Summary |
|---|---|
| [canBeJoinedBy](../can-be-joined-by.md) | [release]<br>fun [VoipCall](index.md).[canBeJoinedBy](../can-be-joined-by.md)(userId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)<br>Lets an invited chat member enter an active call from its chat log. Pending members accept the invitation, while disconnected members rejoin an established room. |
| [canBeRejoinedBy](../can-be-rejoined-by.md) | [release]<br>fun [VoipCall](index.md).[canBeRejoinedBy](../can-be-rejoined-by.md)(userId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)<br>Checks whether the caller can be rejoined by. |
| [connectedParticipantCount](../connected-participant-count.md) | [release]<br>fun [VoipCall](index.md).[connectedParticipantCount](../connected-participant-count.md)(): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)<br>Computes connected participant count for this VoIP call. |