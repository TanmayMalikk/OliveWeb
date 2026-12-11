//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[FieldChange](index.md)

# FieldChange

[release]\
@Serializable

data class [FieldChange](index.md)(val field: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val before: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val after: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;)

## Constructors

| | |
|---|---|
| [FieldChange](-field-change.md) | [release]<br>constructor(field: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), before: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, after: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Properties

| Name | Summary |
|---|---|
| [after](after.md) | [release]<br>val [after](after.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [before](before.md) | [release]<br>val [before](before.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [field](field.md) | [release]<br>val [field](field.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |

## Functions

| Name | Summary |
|---|---|
| [toJson](to-json.md) | [release]<br>fun [toJson](to-json.md)(): [JSONObject](https://developer.android.com/reference/kotlin/org/json/JSONObject.html)<br>Converts this field change into a JSON object. |