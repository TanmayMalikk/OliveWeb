//[app](../../../../index.md)/[com.olive.app.location](../../index.md)/[AdminLocationService](../index.md)/[Companion](index.md)/[start](start.md)

# start

[release]\
fun [start](start.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Starts or refreshes tracking for the currently signed in user account.

#### Parameters

release

| | |
|---|---|
| context | Context used to read preferences and start the service. |
| uid | Firebase UID of the account whose location is tracked. |
| name | Name shared with contacts for this location feed. |