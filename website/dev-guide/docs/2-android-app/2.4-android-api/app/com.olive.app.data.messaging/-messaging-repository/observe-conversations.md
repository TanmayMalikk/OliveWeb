//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[MessagingRepository](index.md)/[observeConversations](observe-conversations.md)

# observeConversations

[release]\
fun [observeConversations](observe-conversations.md)(currentUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), onUpdate: ([List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[ChatConversation](../-chat-conversation/index.md)&gt;) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html), onError: ([String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html), onServerUpdate: ([List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[ChatConversation](../-chat-conversation/index.md)&gt;) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html)? = null): [ChatSubscription](../-chat-subscription/index.md)

Streams direct and support conversations visible to the signed in participant.

#### Return

Subscription that removes the conversation listener when closed.

#### Parameters

release

| | |
|---|---|
| onUpdate | Receives each confirmed list of visible conversations. |
| onError | Receives a readable message when the conversation query fails. |
| onServerUpdate | Called when server update is triggered. |