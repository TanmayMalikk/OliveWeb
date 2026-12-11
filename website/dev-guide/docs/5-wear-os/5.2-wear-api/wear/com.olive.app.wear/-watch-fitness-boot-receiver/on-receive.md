//[wear](../../../index.md)/[com.olive.app.wear](../index.md)/[WatchFitnessBootReceiver](index.md)/[onReceive](on-receive.md)

# onReceive

[release]\
open override fun [onReceive](on-receive.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), intent: [Intent](https://developer.android.com/reference/kotlin/android/content/Intent.html))

Reschedules passive registration after boot or app update.

#### Parameters

release

| | |
|---|---|
| context | Context used to enqueue the passive registration work. |
| intent | Broadcast that started the receiver, such as boot completed or package replaced. |