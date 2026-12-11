//[app](../../../index.md)/[com.olive.app.data.news](../index.md)/[NewsFeedCacheStore](index.md)

# NewsFeedCacheStore

[release]\
class [NewsFeedCacheStore](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html))

## Constructors

| | |
|---|---|
| [NewsFeedCacheStore](-news-feed-cache-store.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) |

## Functions

| Name | Summary |
|---|---|
| [load](load.md) | [release]<br>fun [load](load.md)(language: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), scope: [NewsScope](../-news-scope/index.md)): [CachedNewsFeed](../-cached-news-feed/index.md)?<br>Loads cached news stories saved on this phone. |
| [save](save.md) | [release]<br>fun [save](save.md)(language: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), scope: [NewsScope](../-news-scope/index.md), place: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), articles: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[NewsArticle](../-news-article/index.md)&gt;)<br>Saves the latest news response in the local feed cache. |