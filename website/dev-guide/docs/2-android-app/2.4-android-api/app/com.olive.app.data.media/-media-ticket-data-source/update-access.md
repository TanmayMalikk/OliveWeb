//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaTicketDataSource](index.md)/[updateAccess](update-access.md)

# updateAccess

[release]\
abstract suspend fun [updateAccess](update-access.md)(mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), wrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, deviceWrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, accountWrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [AccountKeysetWrappedKey](../../com.olive.app.security/-account-keyset-wrapped-key/index.md)&gt;, grantIndependentRecipients: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; = emptyList(), revokeIndependentRecipients: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; = emptyList()): [CloudMediaRecord](../-cloud-media-record/index.md)

Atomically replaces recipients plus their account/device-wrapped AES keys.

#### Parameters

release

| | |
|---|---|
| mediaId | ID of the media object whose access list is replaced. |
| wrappedKeys | Account primary key wrappers, keyed by recipient UID. |
| deviceWrappedKeys | Key copies wrapped for each recipient device. |
| accountWrappedKeys | Key value mapping of account keyset wrapped keys entries. |