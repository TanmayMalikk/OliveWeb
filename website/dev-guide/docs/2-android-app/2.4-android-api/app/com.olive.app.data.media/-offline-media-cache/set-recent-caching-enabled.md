//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OfflineMediaCache](index.md)/[setRecentCachingEnabled](set-recent-caching-enabled.md)

# setRecentCachingEnabled

[release]\

@[Synchronized](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-synchronized/index.html)

fun [setRecentCachingEnabled](set-recent-caching-enabled.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), enabled: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html))

Disabling the preference removes only evictable recent copies, never manually pinned files.

#### Parameters

release

| | |
|---|---|
| uid | Account whose recent-caching preference is changed. |
| enabled | True to keep recently opened media cached. |