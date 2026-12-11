//[app](../../index.md)/[com.olive.app.data.messaging](index.md)/[canBeJoinedBy](can-be-joined-by.md)

# canBeJoinedBy

[release]\
fun [VoipCall](-voip-call/index.md).[canBeJoinedBy](can-be-joined-by.md)(userId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)

Lets an invited chat member enter an active call from its chat log. Pending members accept the invitation, while disconnected members rejoin an established room.

#### Receiver

The voice call whose participants or join state are inspected.

#### Return

True when can be joined by.