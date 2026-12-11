//[app](../../../index.md)/[com.olive.app.location](../index.md)/[LiveLocationService](index.md)/[onStartCommand](on-start-command.md)

# onStartCommand

[release]\
open override fun [onStartCommand](on-start-command.md)(intent: [Intent](https://developer.android.com/reference/kotlin/android/content/Intent.html)?, flags: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), startId: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)

Starts or stops GPS updates from the action sent to the foreground service.

#### Parameters

release

| | |
|---|---|
| intent | Command intent carrying the stop or ping action, or the session extras. |