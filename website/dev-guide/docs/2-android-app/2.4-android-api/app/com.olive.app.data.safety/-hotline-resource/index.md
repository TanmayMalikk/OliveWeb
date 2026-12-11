//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[HotlineResource](index.md)

# HotlineResource

[release]\
data class [HotlineResource](index.md)(val id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val region: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val city: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val description: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val kind: [HotlineResourceKind](../-hotline-resource-kind/index.md), val phone: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val website: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val source: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val phoneUri: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val hours: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val address: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val latitude: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)? = null, val longitude: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)? = null, val textNumber: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;)

## Constructors

| | |
|---|---|
| [HotlineResource](-hotline-resource.md) | [release]<br>constructor(id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), region: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), city: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), description: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), kind: [HotlineResourceKind](../-hotline-resource-kind/index.md), phone: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), website: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), source: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), phoneUri: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), hours: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, address: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, latitude: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)? = null, longitude: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)? = null, textNumber: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;) |

## Properties

| Name | Summary |
|---|---|
| [address](address.md) | [release]<br>val [address](address.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [city](city.md) | [release]<br>val [city](city.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [description](description.md) | [release]<br>val [description](description.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [hasMapLocation](has-map-location.md) | [release]<br>val [hasMapLocation](has-map-location.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)<br>Whether the service has a validated public street address and map coordinates. |
| [hours](hours.md) | [release]<br>val [hours](hours.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [id](id.md) | [release]<br>val [id](id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [is247](is247.md) | [release]<br>val [is247](is247.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)<br>Whether the service operates 24/7. |
| [kind](kind.md) | [release]<br>val [kind](kind.md): [HotlineResourceKind](../-hotline-resource-kind/index.md) |
| [latitude](latitude.md) | [release]<br>val [latitude](latitude.md): [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)? |
| [longitude](longitude.md) | [release]<br>val [longitude](longitude.md): [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)? |
| [name](name.md) | [release]<br>val [name](name.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [phone](phone.md) | [release]<br>val [phone](phone.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [phoneUri](phone-uri.md) | [release]<br>val [phoneUri](phone-uri.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [region](region.md) | [release]<br>val [region](region.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [source](source.md) | [release]<br>val [source](source.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [textNumber](text-number.md) | [release]<br>val [textNumber](text-number.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [website](website.md) | [release]<br>val [website](website.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |