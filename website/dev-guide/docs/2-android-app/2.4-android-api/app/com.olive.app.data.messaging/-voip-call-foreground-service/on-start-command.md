//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipCallForegroundService](index.md)/[onStartCommand](on-start-command.md)

# onStartCommand

[release]\
open override fun [onStartCommand](on-start-command.md)(intent: [Intent](https://developer.android.com/reference/kotlin/android/content/Intent.html)?, flags: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), startId: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)

Android requires the foreground notification immediately after the call service starts.

#### Parameters

release

| | |
|---|---|
| intent | Start request carrying the call ID and quick-exit flag. |