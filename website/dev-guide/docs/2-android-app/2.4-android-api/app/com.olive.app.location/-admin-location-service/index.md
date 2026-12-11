//[app](../../../index.md)/[com.olive.app.location](../index.md)/[AdminLocationService](index.md)

# AdminLocationService

[release]\
class [AdminLocationService](index.md) : [Service](https://developer.android.com/reference/kotlin/android/app/Service.html)

Runs the user location feed even when the cover app is not on screen.

## Constructors

| | |
|---|---|
| [AdminLocationService](-admin-location-service.md) | [release]<br>constructor() |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Functions

| Name | Summary |
|---|---|
| [onBind](on-bind.md) | [release]<br>open override fun [onBind](on-bind.md)(intent: [Intent](https://developer.android.com/reference/kotlin/android/content/Intent.html)?): [IBinder](https://developer.android.com/reference/kotlin/android/os/IBinder.html)?<br>Returns the binder interface for clients connecting to this service. |
| [onCreate](on-create.md) | [release]<br>open override fun [onCreate](on-create.md)()<br>Creates the notification channels used by the admin location feed. |
| [onDestroy](on-destroy.md) | [release]<br>open override fun [onDestroy](on-destroy.md)()<br>Cleans up listeners and allocated resources before the component is destroyed. |
| [onStartCommand](on-start-command.md) | [release]<br>open override fun [onStartCommand](on-start-command.md)(intent: [Intent](https://developer.android.com/reference/kotlin/android/content/Intent.html)?, flags: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), startId: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)<br>Restores the signed in user and begins high-accuracy updates for the admin map. |