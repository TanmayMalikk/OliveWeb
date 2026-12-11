//[app](../../../index.md)/[com.olive.app.location](../index.md)/[AdminLocationService](index.md)/[onStartCommand](on-start-command.md)

# onStartCommand

[release]\
open override fun [onStartCommand](on-start-command.md)(intent: [Intent](https://developer.android.com/reference/kotlin/android/content/Intent.html)?, flags: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), startId: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)

Restores the signed in user and begins high-accuracy updates for the admin map.

#### Parameters

release

| | |
|---|---|
| intent | Command intent carrying the stop action, or the saved uid and name extras. |