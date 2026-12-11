//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OfflineMediaCache](index.md)/[promoteUploadCandidateAsRecent](promote-upload-candidate-as-recent.md)

# promoteUploadCandidateAsRecent

[release]\

@[Synchronized](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-synchronized/index.html)

fun [promoteUploadCandidateAsRecent](promote-upload-candidate-as-recent.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), document: [SafetyDocument](../../com.olive.app.data.safety/-safety-document/index.md)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)

Promotes upload candidate as recent.

#### Return

True when promote upload candidate as recent.

#### Parameters

release

| | |
|---|---|
| uid | Account whose upload candidate is kept as a recent copy. |
| document | Document whose candidate ciphertext is kept as a recent copy. |