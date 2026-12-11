//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentRepository](index.md)/[SafetyDocumentRepository](-safety-document-repository.md)

# SafetyDocumentRepository

[release]\
constructor(firestore: FirebaseFirestore = FirebaseFirestore.getInstance(), storage: FirebaseStorage = FirebaseStorage.getInstance(), media: [MediaTicketDataSource](../../com.olive.app.data.media/-media-ticket-data-source/index.md), authorizePeer: suspend ([String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html) = { com.olive.app.data.messaging.authorizeMessagingPeer(it) })