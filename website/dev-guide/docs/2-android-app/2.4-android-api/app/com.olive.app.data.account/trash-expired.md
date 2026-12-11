//[app](../../index.md)/[com.olive.app.data.account](index.md)/[trashExpired](trash-expired.md)

# trashExpired

[release]\
fun [PrivateEntry](-private-entry/index.md).[trashExpired](trash-expired.md)(now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis()): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)

Returns true after a trashed entry reaches the deletion limit.

#### Receiver

The trashed private entry whose retention period is checked.

#### Parameters

release

| | |
|---|---|
| now | Reference time in epoch milliseconds, defaulting to the system clock. |