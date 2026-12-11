//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[FriendInviteRepository](index.md)/[create](create.md)

# create

[release]\
suspend fun [create](create.md)(refresh: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false): [FriendInvite](../-friend-invite/index.md)

Requests a shareable friend invitation for the signed in account.

#### Return

The invitation code, download link, and expiration timestamp supplied by Firebase.

#### Parameters

release

| | |
|---|---|
| refresh | True to replace the current invitation before it expires or is claimed. |