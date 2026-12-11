//[app](../../../../index.md)/[com.olive.app.data.safety](../../index.md)/[HotlineDirectory](../index.md)/[Companion](index.md)

# Companion

[release]\
object [Companion](index.md)

## Functions

| Name | Summary |
|---|---|
| [normalize](normalize.md) | [release]<br>fun [normalize](normalize.md)(value: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Formats a hotline phone number for display. |
| [parseProvinceFiles](parse-province-files.md) | [release]<br>fun [parseProvinceFiles](parse-province-files.md)(files: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;): [HotlineDirectory](../index.md)<br>Parses province files. |
| [readBundled](read-bundled.md) | [release]<br>fun [readBundled](read-bundled.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html)): [HotlineDirectory](../index.md)<br>Reads province files from saved text. |