//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[IndexedSafetyDocumentRepository](index.md)/[observeFor](observe-for.md)

# observeFor

[release]\
open override fun [observeFor](observe-for.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), onUpdate: ([DocumentListSnapshot](../-document-list-snapshot/index.md)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html), onError: ([String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html)): [ChatSubscription](../../com.olive.app.data.messaging/-chat-subscription/index.md)

Starts observing for.

#### Return

Registration handle that stops observation when closed.

#### Parameters

release

| | |
|---|---|
| uid | Account whose documents are observed. |
| onUpdate | Called with the latest document list whenever it changes. |
| onError | Called with the error message when observation fails. |