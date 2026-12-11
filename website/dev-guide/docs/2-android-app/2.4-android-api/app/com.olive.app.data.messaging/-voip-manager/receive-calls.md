//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipManager](index.md)/[receiveCalls](receive-calls.md)

# receiveCalls

[release]\
fun [receiveCalls](receive-calls.md)(userId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), pollingIntervalMillis: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = DEFAULT_POLLING_INTERVAL_MILLIS): Flow&lt;[List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[VoipInvitation](../-voip-invitation/index.md)&gt;&gt;

Polls the server and updates the ringing state until the collector stops.

#### Parameters

release

| | |
|---|---|
| pollingIntervalMillis | Duration or timestamp for polling interval, in milliseconds. |