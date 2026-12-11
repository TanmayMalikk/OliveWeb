//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[OutgoingMessage](index.md)

# OutgoingMessage

[release]\
@Serializable

data class [OutgoingMessage](index.md)(val id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val senderUsername: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val ciphertext: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val clientSentAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val clientSequence: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0, val status: [MessageDeliveryStatus](../-message-delivery-status/index.md) = MessageDeliveryStatus.QUEUED, val attemptCount: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 0, val failureCode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null, val attachment: [OutgoingAttachment](../-outgoing-attachment/index.md)? = null)

Durable client side record for one encrypted message.

[ciphertext](ciphertext.md) is produced before persistence. Plaintext and the room key never enter this model, WorkManager input data, or the encrypted outbox file.

## Constructors

| | |
|---|---|
| [OutgoingMessage](-outgoing-message.md) | [release]<br>constructor(id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), ownerUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), senderUsername: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), ciphertext: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), clientSentAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), clientSequence: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = 0, status: [MessageDeliveryStatus](../-message-delivery-status/index.md) = MessageDeliveryStatus.QUEUED, attemptCount: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 0, failureCode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null, attachment: [OutgoingAttachment](../-outgoing-attachment/index.md)? = null) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Properties

| Name | Summary |
|---|---|
| [attachment](attachment.md) | [release]<br>val [attachment](attachment.md): [OutgoingAttachment](../-outgoing-attachment/index.md)? |
| [attemptCount](attempt-count.md) | [release]<br>val [attemptCount](attempt-count.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) |
| [ciphertext](ciphertext.md) | [release]<br>val [ciphertext](ciphertext.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [clientSentAt](client-sent-at.md) | [release]<br>val [clientSentAt](client-sent-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [clientSequence](client-sequence.md) | [release]<br>val [clientSequence](client-sequence.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [conversationId](conversation-id.md) | [release]<br>val [conversationId](conversation-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [failureCode](failure-code.md) | [release]<br>val [failureCode](failure-code.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? |
| [id](id.md) | [release]<br>val [id](id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [ownerUid](owner-uid.md) | [release]<br>val [ownerUid](owner-uid.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [senderUsername](sender-username.md) | [release]<br>val [senderUsername](sender-username.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [status](status.md) | [release]<br>@Required<br>val [status](status.md): [MessageDeliveryStatus](../-message-delivery-status/index.md) |

## Functions

| Name | Summary |
|---|---|
| [toJson](to-json.md) | [release]<br>fun [toJson](to-json.md)(): [JSONObject](https://developer.android.com/reference/kotlin/org/json/JSONObject.html)<br>Serializes this outgoing message into a JSON object. |