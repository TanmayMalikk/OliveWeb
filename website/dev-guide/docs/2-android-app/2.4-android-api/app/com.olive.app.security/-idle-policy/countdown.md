//[app](../../../index.md)/[com.olive.app.security](../index.md)/[IdlePolicy](index.md)/[countdown](countdown.md)

# countdown

[release]\
fun [countdown](countdown.md)(elapsedMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), warningDurationMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), idleDurationMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)?

Computes countdown.

#### Return

The computed countdown number, or `null` if unavailable.

#### Parameters

release

| | |
|---|---|
| elapsedMs | Time since the last user activity, in milliseconds. |
| warningDurationMs | Duration or timestamp for warning duration, in milliseconds. |
| idleDurationMs | Duration or timestamp for idle duration, in milliseconds. |