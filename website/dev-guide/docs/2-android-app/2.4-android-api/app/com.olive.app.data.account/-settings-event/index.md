//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[SettingsEvent](index.md)

# SettingsEvent

[release]\
@Serializable

data class [SettingsEvent](index.md)(val id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = UUID.randomUUID().toString(), val timestamp: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis(), val area: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val action: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val changes: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[FieldChange](../-field-change/index.md)&gt; = emptyList())

## Constructors

| | |
|---|---|
| [SettingsEvent](-settings-event.md) | [release]<br>constructor(id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = UUID.randomUUID().toString(), timestamp: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis(), area: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), action: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), changes: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[FieldChange](../-field-change/index.md)&gt; = emptyList()) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Properties

| Name | Summary |
|---|---|
| [action](action.md) | [release]<br>val [action](action.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [area](area.md) | [release]<br>val [area](area.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [changes](changes.md) | [release]<br>val [changes](changes.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[FieldChange](../-field-change/index.md)&gt; |
| [id](id.md) | [release]<br>val [id](id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [timestamp](timestamp.md) | [release]<br>val [timestamp](timestamp.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |

## Functions

| Name | Summary |
|---|---|
| [toJson](to-json.md) | [release]<br>fun [toJson](to-json.md)(): [JSONObject](https://developer.android.com/reference/kotlin/org/json/JSONObject.html)<br>Converts this settings event into JSON with a readable timestamp. |