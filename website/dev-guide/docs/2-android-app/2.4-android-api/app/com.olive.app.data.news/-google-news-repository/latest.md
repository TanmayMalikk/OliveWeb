//[app](../../../index.md)/[com.olive.app.data.news](../index.md)/[GoogleNewsRepository](index.md)/[latest](latest.md)

# latest

[release]\
suspend fun [latest](latest.md)(language: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), scope: [NewsScope](../-news-scope/index.md), place: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), category: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;All&quot;): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[NewsArticle](../-news-article/index.md)&gt;

Loads the newest news articles from cache and available feeds.

#### Parameters

release

| | |
|---|---|
| category | Category chip. &quot;All&quot; keeps the default local search or world headlines. |