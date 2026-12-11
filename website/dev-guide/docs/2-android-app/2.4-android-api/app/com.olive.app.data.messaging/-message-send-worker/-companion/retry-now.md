//[app](../../../../index.md)/[com.olive.app.data.messaging](../../index.md)/[MessageSendWorker](../index.md)/[Companion](index.md)/[retryNow](retry-now.md)

# retryNow

[release]\
fun [retryNow](retry-now.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), message: [OutgoingMessage](../../-outgoing-message/index.md))

Replaces only this conversation's backed-off drain after an explicit user retry.

#### Parameters

release

| | |
|---|---|
| context | Context used to access WorkManager. |
| message | Message whose drain is retried immediately. |