//[app](../../../../index.md)/[com.olive.app.location](../../index.md)/[AdminLocationService](../index.md)/[Companion](index.md)

# Companion

[release]\
object [Companion](index.md)

## Functions

| Name | Summary |
|---|---|
| [active](active.md) | [release]<br>fun [active](active.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)<br>Returns true when this phone has a user location feed to restore. |
| [start](start.md) | [release]<br>fun [start](start.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Starts or refreshes tracking for the currently signed in user account. |
| [stop](stop.md) | [release]<br>fun [stop](stop.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html))<br>Stops the admin location feed when the user signs out of this phone. |