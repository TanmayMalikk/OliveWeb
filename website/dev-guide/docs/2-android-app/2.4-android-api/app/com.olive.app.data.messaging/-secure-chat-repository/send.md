//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[SecureChatRepository](index.md)/[send](send.md)

# send

[release]\
suspend fun [send](send.md)(conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), sender: [AccountIdentity](../../com.olive.app.data.account/-account-identity/index.md), text: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), roomKey: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html))

Encrypts and sends one chat message to every current participant.

#### Parameters

release

| | |
|---|---|
| conversationId | Conversation that receives the message. |
| text | Plain message text to encrypt and send. |