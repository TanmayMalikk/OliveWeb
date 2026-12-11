//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaTicketDataSource](index.md)/[uploadTicket](upload-ticket.md)

# uploadTicket

[release]\
abstract suspend fun [uploadTicket](upload-ticket.md)(jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), partNumber: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)): [MediaUploadTicket](../-media-upload-ticket/index.md)

Requests a short lived PUT capability for exactly one single/multipart part.

#### Parameters

release

| | |
|---|---|
| jobId | ID of the upload job the PUT capability is issued for. |