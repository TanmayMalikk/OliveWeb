//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OfflineMediaCache](index.md)/[promoteUploadCandidate](promote-upload-candidate.md)

# promoteUploadCandidate

[release]\

@[Synchronized](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-synchronized/index.html)

fun [promoteUploadCandidate](promote-upload-candidate.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), document: [SafetyDocument](../../com.olive.app.data.safety/-safety-document/index.md)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)

Promotes upload candidate.

#### Return

True when promote upload candidate.

#### Parameters

release

| | |
|---|---|
| uid | Account whose upload candidate is promoted. |
| document | Document whose candidate ciphertext is promoted to a manual copy. |