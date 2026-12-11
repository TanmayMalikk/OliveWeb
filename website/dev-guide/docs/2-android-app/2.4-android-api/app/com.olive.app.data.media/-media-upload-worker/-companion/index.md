//[app](../../../../index.md)/[com.olive.app.data.media](../../index.md)/[MediaUploadWorker](../index.md)/[Companion](index.md)

# Companion

[release]\
object [Companion](index.md)

## Properties

| Name | Summary |
|---|---|
| [BYTES_SENT](-b-y-t-e-s_-s-e-n-t.md) | [release]<br>const val [BYTES_SENT](-b-y-t-e-s_-s-e-n-t.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [ERROR](-e-r-r-o-r.md) | [release]<br>const val [ERROR](-e-r-r-o-r.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [MEDIA_ID](-m-e-d-i-a_-i-d.md) | [release]<br>const val [MEDIA_ID](-m-e-d-i-a_-i-d.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [TOTAL_BYTES](-t-o-t-a-l_-b-y-t-e-s.md) | [release]<br>const val [TOTAL_BYTES](-t-o-t-a-l_-b-y-t-e-s.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |

## Functions

| Name | Summary |
|---|---|
| [enqueue](enqueue.md) | [release]<br>fun [enqueue](enqueue.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), replaceDelayedWork: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false)<br>Schedules one network-constrained worker per job. KEEP prevents repeated UI taps from creating concurrent writers for the same multipart session. |
| [workName](work-name.md) | [release]<br>fun [workName](work-name.md)(jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Stable unique-work name shared with the controller's observer. |