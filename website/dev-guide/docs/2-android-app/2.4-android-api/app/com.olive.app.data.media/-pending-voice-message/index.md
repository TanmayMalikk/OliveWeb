//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[PendingVoiceMessage](index.md)

# PendingVoiceMessage

[release]\
@Serializable

data class [PendingVoiceMessage](index.md)(val conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val senderUsername: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val wrappedRoomKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val metadata: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;)

A requested send waiting for the upload service to assign the encrypted media ID.

## Constructors

| | |
|---|---|
| [PendingVoiceMessage](-pending-voice-message.md) | [release]<br>constructor(conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), senderUsername: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), wrappedRoomKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), metadata: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Properties

| Name | Summary |
|---|---|
| [conversationId](conversation-id.md) | [release]<br>val [conversationId](conversation-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [metadata](metadata.md) | [release]<br>val [metadata](metadata.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [senderUsername](sender-username.md) | [release]<br>val [senderUsername](sender-username.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [wrappedRoomKey](wrapped-room-key.md) | [release]<br>val [wrappedRoomKey](wrapped-room-key.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |