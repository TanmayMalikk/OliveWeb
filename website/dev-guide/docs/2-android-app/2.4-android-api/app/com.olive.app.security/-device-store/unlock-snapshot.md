//[app](../../../index.md)/[com.olive.app.security](../index.md)/[DeviceStore](index.md)/[unlockSnapshot](unlock-snapshot.md)

# unlockSnapshot

[release]\
fun [unlockSnapshot](unlock-snapshot.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [Triple](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-triple/index.html)&lt;[UserProfile](../../com.olive.app.data.account/-user-profile/index.md), [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[FailedAttempt](../../com.olive.app.data.account/-failed-attempt/index.md)&gt;, [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)&gt;

Loads the profile, failed PIN attempts, and pending-sync state together.

#### Parameters

release

| | |
|---|---|
| uid | Account whose unlock data is loaded. |