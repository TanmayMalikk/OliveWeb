//[app](../../index.md)/[com.olive.app.data.account](index.md)/[trashDaysRemaining](trash-days-remaining.md)

# trashDaysRemaining

[release]\
fun [PrivateEntry](-private-entry/index.md).[trashDaysRemaining](trash-days-remaining.md)(now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis()): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)

Calculates how many full days remain before a trashed entry is deleted.

#### Receiver

The trashed private entry whose retention period is checked.

#### Parameters

release

| | |
|---|---|
| now | Reference time in epoch milliseconds, defaulting to the system clock. |