//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaRepository](index.md)/[updatePlanAccess](update-plan-access.md)

# updatePlanAccess

[release]\
open suspend override fun [updatePlanAccess](update-plan-access.md)(mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), wrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, deviceWrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, accountWrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [AccountKeysetWrappedKey](../../com.olive.app.security/-account-keyset-wrapped-key/index.md)&gt;): [CloudMediaRecord](../-cloud-media-record/index.md)

Updates plan access.

#### Parameters

release

| | |
|---|---|
| mediaId | ID of the attachment whose plan access list is replaced. |
| wrappedKeys | Account primary key wrappers for plan recipients. |
| deviceWrappedKeys | Key copies wrapped for each plan recipient device. |
| accountWrappedKeys | The account keyset wrappers indexed by recipient UID. |