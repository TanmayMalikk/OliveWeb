//[app](../../../index.md)/[com.olive.app.location](../index.md)/[LiveLocationService](index.md)

# LiveLocationService

[release]\
class [LiveLocationService](index.md) : [Service](https://developer.android.com/reference/kotlin/android/app/Service.html)

## Constructors

| | |
|---|---|
| [LiveLocationService](-live-location-service.md) | [release]<br>constructor() |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Functions

| Name | Summary |
|---|---|
| [onBind](on-bind.md) | [release]<br>open override fun [onBind](on-bind.md)(intent: [Intent](https://developer.android.com/reference/kotlin/android/content/Intent.html)?): [IBinder](https://developer.android.com/reference/kotlin/android/os/IBinder.html)?<br>This foreground location service is command-based, so screens do not bind to it. |
| [onCreate](on-create.md) | [release]<br>open override fun [onCreate](on-create.md)()<br>Prepares the foreground notification and GPS client for live sharing. |
| [onDestroy](on-destroy.md) | [release]<br>open override fun [onDestroy](on-destroy.md)()<br>Stops GPS callbacks when Android destroys the live location service. |
| [onStartCommand](on-start-command.md) | [release]<br>open override fun [onStartCommand](on-start-command.md)(intent: [Intent](https://developer.android.com/reference/kotlin/android/content/Intent.html)?, flags: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), startId: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)<br>Starts or stops GPS updates from the action sent to the foreground service. |