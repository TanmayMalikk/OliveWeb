//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[FriendInviteRepository](index.md)/[claim](claim.md)

# claim

[release]\
suspend fun [claim](claim.md)(code: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)

Registers the signed in account's messaging identity and claims a friend invitation.

#### Return

The username of the person who created the invitation.

#### Parameters

release

| | |
|---|---|
| code | The invitation code from the other person. Leading and trailing spaces are ignored. |