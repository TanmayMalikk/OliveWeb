//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[ChatMessage](index.md)

# ChatMessage

[release]\
data class [ChatMessage](index.md)(val id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val senderUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val senderUsername: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val body: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val sentAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val unsent: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, val deliveryStatus: [MessageDeliveryStatus](../-message-delivery-status/index.md) = MessageDeliveryStatus.SENT, val deliveryFailureCode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null)

## Constructors

| | |
|---|---|
| [ChatMessage](-chat-message.md) | [release]<br>constructor(id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), senderUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), senderUsername: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), body: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), sentAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), unsent: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, deliveryStatus: [MessageDeliveryStatus](../-message-delivery-status/index.md) = MessageDeliveryStatus.SENT, deliveryFailureCode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null) |

## Properties

| Name | Summary |
|---|---|
| [body](body.md) | [release]<br>val [body](body.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [deliveryFailureCode](delivery-failure-code.md) | [release]<br>val [deliveryFailureCode](delivery-failure-code.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? |
| [deliveryStatus](delivery-status.md) | [release]<br>val [deliveryStatus](delivery-status.md): [MessageDeliveryStatus](../-message-delivery-status/index.md) |
| [id](id.md) | [release]<br>val [id](id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [senderUid](sender-uid.md) | [release]<br>val [senderUid](sender-uid.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [senderUsername](sender-username.md) | [release]<br>val [senderUsername](sender-username.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [sentAt](sent-at.md) | [release]<br>val [sentAt](sent-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [unsent](unsent.md) | [release]<br>val [unsent](unsent.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) |