//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[PrivateEntry](index.md)

# PrivateEntry

[release]\
@Serializable

data class [PrivateEntry](index.md)(val id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = UUID.randomUUID().toString(), val timestamp: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis(), val updatedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = timestamp, val kind: [PrivateEntryKind](../-private-entry-kind/index.md) = PrivateEntryKind.Note, val title: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val body: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val incidentDate: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val incidentTime: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val incidentLocation: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val incidentLatitude: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)? = null, val incidentLongitude: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)? = null, val attachmentIds: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; = emptyList(), val pinned: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, val edits: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[PrivateEntryEdit](../-private-entry-edit/index.md)&gt; = emptyList(), val deletedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)? = null, val purgedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)? = null)

## Constructors

| | |
|---|---|
| [PrivateEntry](-private-entry.md) | [release]<br>constructor(id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = UUID.randomUUID().toString(), timestamp: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis(), updatedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = timestamp, kind: [PrivateEntryKind](../-private-entry-kind/index.md) = PrivateEntryKind.Note, title: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, body: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), incidentDate: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, incidentTime: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, incidentLocation: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, incidentLatitude: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)? = null, incidentLongitude: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)? = null, attachmentIds: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; = emptyList(), pinned: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, edits: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[PrivateEntryEdit](../-private-entry-edit/index.md)&gt; = emptyList(), deletedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)? = null, purgedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)? = null) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Properties

| Name | Summary |
|---|---|
| [attachmentIds](attachment-ids.md) | [release]<br>val [attachmentIds](attachment-ids.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; |
| [body](body.md) | [release]<br>val [body](body.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [deletedAt](deleted-at.md) | [release]<br>val [deletedAt](deleted-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)? |
| [edits](edits.md) | [release]<br>val [edits](edits.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[PrivateEntryEdit](../-private-entry-edit/index.md)&gt; |
| [id](id.md) | [release]<br>val [id](id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [incidentDate](incident-date.md) | [release]<br>val [incidentDate](incident-date.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [incidentLatitude](incident-latitude.md) | [release]<br>val [incidentLatitude](incident-latitude.md): [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)? |
| [incidentLocation](incident-location.md) | [release]<br>val [incidentLocation](incident-location.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [incidentLongitude](incident-longitude.md) | [release]<br>val [incidentLongitude](incident-longitude.md): [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)? |
| [incidentTime](incident-time.md) | [release]<br>val [incidentTime](incident-time.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [kind](kind.md) | [release]<br>val [kind](kind.md): [PrivateEntryKind](../-private-entry-kind/index.md) |
| [pinned](pinned.md) | [release]<br>val [pinned](pinned.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) |
| [purgedAt](purged-at.md) | [release]<br>val [purgedAt](purged-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)? |
| [timestamp](timestamp.md) | [release]<br>val [timestamp](timestamp.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [title](title.md) | [release]<br>val [title](title.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [updatedAt](updated-at.md) | [release]<br>val [updatedAt](updated-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |

## Functions

| Name | Summary |
|---|---|
| [toJson](to-json.md) | [release]<br>fun [toJson](to-json.md)(): [JSONObject](https://developer.android.com/reference/kotlin/org/json/JSONObject.html)<br>Converts this entry into JSON with readable timestamps, and deletion or purge times when set. |
| [trashDaysRemaining](../trash-days-remaining.md) | [release]<br>fun [PrivateEntry](index.md).[trashDaysRemaining](../trash-days-remaining.md)(now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis()): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)<br>Calculates how many full days remain before a trashed entry is deleted. |
| [trashExpired](../trash-expired.md) | [release]<br>fun [PrivateEntry](index.md).[trashExpired](../trash-expired.md)(now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis()): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)<br>Returns true after a trashed entry reaches the deletion limit. |
| [trashSecondsRemaining](../trash-seconds-remaining.md) | [release]<br>fun [PrivateEntry](index.md).[trashSecondsRemaining](../trash-seconds-remaining.md)(now: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System.currentTimeMillis()): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)<br>Calculates the remaining trash time for the live countdown. |