//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[SecureChatRepository](index.md)/[observeMessages](observe-messages.md)

# observeMessages

[release]\
fun [observeMessages](observe-messages.md)(conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), roomKey: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html), onUpdate: ([List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[ChatMessage](../-chat-message/index.md)&gt;) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html), onError: ([String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html), onServerCiphertext: ([List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[EncryptedChatMessage](../-encrypted-chat-message/index.md)&gt;) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html)? = null): [ChatSubscription](../-chat-subscription/index.md)

Streams encrypted chat records and decrypts each message with the active room key.

#### Return

Chat subscription that stops message listeners and decryption when closed.

#### Parameters

release

| | |
|---|---|
| conversationId | Conversation whose messages are streamed. |
| onUpdate | Receives the decrypted message list after each update. |
| onError | Receives a readable message when streaming fails. |
| onServerCiphertext | Called when server ciphertext is triggered. |