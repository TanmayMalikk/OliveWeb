//[app](../../index.md)/[com.olive.app.data.news](index.md)/[curatedOfflineArticles](curated-offline-articles.md)

# curatedOfflineArticles

[release]\
fun [curatedOfflineArticles](curated-offline-articles.md)(place: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[NewsArticle](-news-article/index.md)&gt;

Builds evergreen in-house stories shown when no live or cached feed is available, so the cover never looks empty offline. Stories are credited to Daily Digest (never to real outlets) and link to a live Google News search for their topic once the connection returns.

#### Return

Offline evergreen articles, newest first.

#### Parameters

release

| | |
|---|---|
| place | City or region used to label the local feature. |