//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[SecureChatRepository](index.md)/[deliver](deliver.md)

# deliver

[release]\
suspend fun [deliver](deliver.md)(outgoing: [OutgoingMessage](../-outgoing-message/index.md))

Sends a previously encrypted outbox record using its deterministic idempotency key.