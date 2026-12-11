//[app](../../../index.md)/[com.olive.app.security](../index.md)/[DeviceStore](index.md)/[purgeExpiredPrivateEntries](purge-expired-private-entries.md)

# purgeExpiredPrivateEntries

[release]\
fun [purgeExpiredPrivateEntries](purge-expired-private-entries.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis()): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)

Permanently removes private entries whose trash timer has ended.

#### Parameters

release

| | |
|---|---|
| uid | Account whose expired entries are purged. |
| now | Time used to decide which trash timers have ended. |