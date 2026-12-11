//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[MessagingRepository](index.md)/[observeSocial](observe-social.md)

# observeSocial

[release]\
fun [observeSocial](observe-social.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), onUpdate: ([SocialSnapshot](../-social-snapshot/index.md)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html), onError: ([String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html), onServerReady: () -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html)? = null): [ChatSubscription](../-chat-subscription/index.md)

Streams friend requests, accepted friends, and directory changes for one signed in account.

#### Return

Subscription that removes the social listeners when closed.

#### Parameters

release

| | |
|---|---|
| uid | Account whose friends and requests are observed. |
| onUpdate | Receives the latest friends and request lists. |
| onError | Receives a readable message when loading fails. |
| onServerReady | Called when server ready is triggered. |