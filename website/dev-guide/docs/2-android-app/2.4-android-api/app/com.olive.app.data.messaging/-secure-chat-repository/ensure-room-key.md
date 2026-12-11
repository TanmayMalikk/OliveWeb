//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[SecureChatRepository](index.md)/[ensureRoomKey](ensure-room-key.md)

# ensureRoomKey

[release]\
suspend fun [ensureRoomKey](ensure-room-key.md)(conversation: [ChatConversation](../-chat-conversation/index.md), currentUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), participantPublicKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html)&gt;): [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html)

Creates or unwraps the encrypted room key required before this participant can read messages.

#### Parameters

release

| | |
|---|---|
| conversation | Conversation that needs a room key. |
| participantPublicKeys | Key value mapping of participant public keys entries. |