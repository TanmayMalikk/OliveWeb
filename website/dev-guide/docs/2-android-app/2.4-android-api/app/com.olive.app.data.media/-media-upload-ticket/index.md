//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaUploadTicket](index.md)

# MediaUploadTicket

[release]\
data class [MediaUploadTicket](index.md)(val url: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val headers: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, val expiresAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val partNumber: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html))

Short lived capability for one direct ciphertext PUT to Cloudflare R2.

## Constructors

| | |
|---|---|
| [MediaUploadTicket](-media-upload-ticket.md) | [release]<br>constructor(url: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), headers: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, expiresAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), partNumber: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)) |

## Properties

| Name | Summary |
|---|---|
| [expiresAt](expires-at.md) | [release]<br>val [expiresAt](expires-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [headers](headers.md) | [release]<br>val [headers](headers.md): [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; |
| [partNumber](part-number.md) | [release]<br>val [partNumber](part-number.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) |
| [url](url.md) | [release]<br>val [url](url.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |