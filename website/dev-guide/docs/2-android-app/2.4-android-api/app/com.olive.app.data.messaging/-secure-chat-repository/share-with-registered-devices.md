//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[SecureChatRepository](index.md)/[shareWithRegisteredDevices](share-with-registered-devices.md)

# shareWithRegisteredDevices

[release]\
suspend fun [shareWithRegisteredDevices](share-with-registered-devices.md)(conversation: [ChatConversation](../-chat-conversation/index.md), roomKey: [SecretKey](https://developer.android.com/reference/kotlin/javax/crypto/SecretKey.html))

Secure messaging, gives each registered phone or browser its own wrapped copy of the room key.

#### Parameters

release

| | |
|---|---|
| conversation | Conversation whose room key is shared with registered devices. |