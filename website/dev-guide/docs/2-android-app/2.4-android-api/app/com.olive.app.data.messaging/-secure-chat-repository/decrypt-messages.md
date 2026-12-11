//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[SecureChatRepository](index.md)/[decryptMessages](decrypt-messages.md)

# decryptMessages

[release]\
fun [decryptMessages](decrypt-messages.md)(messages: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[EncryptedChatMessage](../-encrypted-chat-message/index.md)&gt;, roomKey: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[ChatMessage](../-chat-message/index.md)&gt;

Authenticates ciphertext before any message is exposed to the UI.