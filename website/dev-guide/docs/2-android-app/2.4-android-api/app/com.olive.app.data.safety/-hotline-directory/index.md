//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[HotlineDirectory](index.md)

# HotlineDirectory

[release]\
class [HotlineDirectory](index.md)

Searchable view of Lars's province-specific hotline and shelter datasets.

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Properties

| Name | Summary |
|---|---|
| [checkedOn](checked-on.md) | [release]<br>val [checkedOn](checked-on.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [resources](resources.md) | [release]<br>val [resources](resources.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[HotlineResource](../-hotline-resource/index.md)&gt; |

## Functions

| Name | Summary |
|---|---|
| [isCanada](is-canada.md) | [release]<br>fun [isCanada](is-canada.md)(address: [DeliveryAddress](../../com.olive.app.data.account/-delivery-address/index.md)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)<br>Uses the Canadian hotline list when the selected country is Canada. |
| [mapLocations](map-locations.md) | [release]<br>fun [mapLocations](map-locations.md)(region: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null, kind: [HotlineResourceKind](../-hotline-resource-kind/index.md)? = null, savedIds: [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;? = null): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[HotlineResource](../-hotline-resource/index.md)&gt;<br>Returns directory resources that have a validated public address and coordinates for map display. |
| [matching](matching.md) | [release]<br>fun [matching](matching.md)(region: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), city: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), query: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, kind: [HotlineResourceKind](../-hotline-resource-kind/index.md)? = null, savedIds: [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;? = null, onlyAlwaysOpen: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[HotlineResource](../-hotline-resource/index.md)&gt;<br>Checks whether a hotline serves the selected province or territory and optional filters. |
| [regionFor](region-for.md) | [release]<br>fun [regionFor](region-for.md)(address: [DeliveryAddress](../../com.olive.app.data.account/-delivery-address/index.md)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)?<br>Normalizes the province or territory name before looking up local hotlines. |