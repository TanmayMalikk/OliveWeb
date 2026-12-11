//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaTicketDataSource](index.md)/[downloadTicket](download-ticket.md)

# downloadTicket

[release]\
abstract suspend fun [downloadTicket](download-ticket.md)(mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [MediaDownloadTicket](../-media-download-ticket/index.md)

Returns a short lived GET capability after the callable checks `allowed_users`.

#### Parameters

release

| | |
|---|---|
| mediaId | ID of the media object to download. |