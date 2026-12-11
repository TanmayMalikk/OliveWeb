//[app](../../../index.md)/[com.olive.app.data.news](../index.md)/[NewsReadingHistoryStore](index.md)

# NewsReadingHistoryStore

class [NewsReadingHistoryStore](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html))

Manages local on device reading history for the Daily Digest news cover.

#### Parameters

release

| | |
|---|---|
| context | Android application or activity context. |

## Constructors

| | |
|---|---|
| [NewsReadingHistoryStore](-news-reading-history-store.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) |

## Functions

| Name | Summary |
|---|---|
| [clear](clear.md) | [release]<br>fun [clear](clear.md)()<br>Clears all recorded reading history. |
| [load](load.md) | [release]<br>fun [load](load.md)(): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[NewsArticle](../-news-article/index.md)&gt;<br>Loads the list of recently read articles. |
| [record](record.md) | [release]<br>fun [record](record.md)(article: [NewsArticle](../-news-article/index.md))<br>Adds an article to recent reading history, deduplicating and keeping the newest at the front. |