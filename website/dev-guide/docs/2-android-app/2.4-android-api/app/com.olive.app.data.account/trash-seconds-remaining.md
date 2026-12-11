//[app](../../index.md)/[com.olive.app.data.account](index.md)/[trashSecondsRemaining](trash-seconds-remaining.md)

# trashSecondsRemaining

[release]\
fun [PrivateEntry](-private-entry/index.md).[trashSecondsRemaining](trash-seconds-remaining.md)(now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis()): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)

Calculates the remaining trash time for the live countdown.

#### Receiver

The trashed private entry whose retention period is checked.

#### Parameters

release

| | |
|---|---|
| now | Reference time in epoch milliseconds for the countdown. |