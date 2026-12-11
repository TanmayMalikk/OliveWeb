//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaTicketDataSource](index.md)/[abortUpload](abort-upload.md)

# abortUpload

[release]\
abstract suspend fun [abortUpload](abort-upload.md)(jobId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Aborts a pending R2 multipart session and removes its pending Firestore state.

#### Parameters

release

| | |
|---|---|
| jobId | ID of the upload job to abort. |