//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentDataSource](index.md)/[observeFor](observe-for.md)

# observeFor

[release]\
abstract fun [observeFor](observe-for.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), onUpdate: ([DocumentListSnapshot](../-document-list-snapshot/index.md)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html), onError: ([String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html)): [ChatSubscription](../../com.olive.app.data.messaging/-chat-subscription/index.md)

Streams every document the account may open and reports storage-listener failures separately.

#### Return

Registration handle that stops document updates when closed.

#### Parameters

release

| | |
|---|---|
| uid | Account whose documents are observed. |
| onUpdate | Called with the latest document list whenever it changes. |
| onError | Called with the error message when storage updates fail. |