//[app](../../../index.md)/[com.olive.app.location](../index.md)/[LiveLocationService](index.md)/[onBind](on-bind.md)

# onBind

[release]\
open override fun [onBind](on-bind.md)(intent: [Intent](https://developer.android.com/reference/kotlin/android/content/Intent.html)?): [IBinder](https://developer.android.com/reference/kotlin/android/os/IBinder.html)?

This foreground location service is command-based, so screens do not bind to it.

#### Parameters

release

| | |
|---|---|
| intent | Intent used to bind. It is ignored because this service returns no binder. |