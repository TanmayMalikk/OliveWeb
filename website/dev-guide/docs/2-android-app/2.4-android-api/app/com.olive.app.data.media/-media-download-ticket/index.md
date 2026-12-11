//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaDownloadTicket](index.md)

# MediaDownloadTicket

[release]\
data class [MediaDownloadTicket](index.md)(val mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val url: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val headers: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, val expiresAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html))

Short lived capability for one authorized direct ciphertext GET from Cloudflare R2.

## Constructors

| | |
|---|---|
| [MediaDownloadTicket](-media-download-ticket.md) | [release]<br>constructor(mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), url: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), headers: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, expiresAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)) |

## Properties

| Name | Summary |
|---|---|
| [expiresAt](expires-at.md) | [release]<br>val [expiresAt](expires-at.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [headers](headers.md) | [release]<br>val [headers](headers.md): [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; |
| [mediaId](media-id.md) | [release]<br>val [mediaId](media-id.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [url](url.md) | [release]<br>val [url](url.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |