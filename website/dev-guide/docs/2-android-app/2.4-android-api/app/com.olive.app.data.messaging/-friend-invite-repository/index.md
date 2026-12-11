//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[FriendInviteRepository](index.md)

# FriendInviteRepository

[release]\
class [FriendInviteRepository](index.md)(expectedUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null, functions: () -&gt; FirebaseFunctions = { FirebaseFunctions.getInstance(&quot;northamerica-northeast1&quot;) })

## Constructors

| | |
|---|---|
| [FriendInviteRepository](-friend-invite-repository.md) | [release]<br>constructor(expectedUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null, functions: () -&gt; FirebaseFunctions = { FirebaseFunctions.getInstance(&quot;northamerica-northeast1&quot;) }) |

## Functions

| Name | Summary |
|---|---|
| [claim](claim.md) | [release]<br>suspend fun [claim](claim.md)(code: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Registers the signed in account's messaging identity and claims a friend invitation. |
| [create](create.md) | [release]<br>suspend fun [create](create.md)(refresh: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false): [FriendInvite](../-friend-invite/index.md)<br>Requests a shareable friend invitation for the signed in account. |
| [observeUnavailable](observe-unavailable.md) | [release]<br>fun [observeUnavailable](observe-unavailable.md)(code: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), onUnavailable: () -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html)): [ChatSubscription](../-chat-subscription/index.md)<br>Watches the invitation for the account this repository was created for. |