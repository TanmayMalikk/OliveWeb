//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[FriendInviteRepository](index.md)/[observeUnavailable](observe-unavailable.md)

# observeUnavailable

[release]\
fun [observeUnavailable](observe-unavailable.md)(code: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), onUnavailable: () -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html)): [ChatSubscription](../-chat-subscription/index.md)

Watches the invitation for the account this repository was created for.

#### Return

A subscription to close when observation ends, or an empty subscription if no account was supplied.

#### Parameters

release

| | |
|---|---|
| code | The invitation code currently shown to the account owner. |
| onUnavailable | Runs when Firebase reports that the code changed or was claimed. |