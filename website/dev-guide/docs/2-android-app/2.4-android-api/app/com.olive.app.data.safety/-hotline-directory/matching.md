//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[HotlineDirectory](index.md)/[matching](matching.md)

# matching

[release]\
fun [matching](matching.md)(region: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), city: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), query: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, kind: [HotlineResourceKind](../-hotline-resource-kind/index.md)? = null, savedIds: [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;? = null, onlyAlwaysOpen: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[HotlineResource](../-hotline-resource/index.md)&gt;

Checks whether a hotline serves the selected province or territory and optional filters.

#### Parameters

release

| | |
|---|---|
| query | Search text matched against hotline names and keywords. |
| kind | Optional category filter. |
| savedIds | Optional set of saved resource IDs to filter by. |
| onlyAlwaysOpen | Whether to restrict results to 24/7 services. |