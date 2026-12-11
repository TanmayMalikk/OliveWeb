//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[HotlineDirectory](index.md)/[mapLocations](map-locations.md)

# mapLocations

[release]\
fun [mapLocations](map-locations.md)(region: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null, kind: [HotlineResourceKind](../-hotline-resource-kind/index.md)? = null, savedIds: [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;? = null): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[HotlineResource](../-hotline-resource/index.md)&gt;

Returns directory resources that have a validated public address and coordinates for map display.

#### Return

List of mappable directory resources.

#### Parameters

release

| | |
|---|---|
| region | Optional province or territory code filter. |
| kind | Optional service category filter. |
| savedIds | Optional saved resource ID filter. |