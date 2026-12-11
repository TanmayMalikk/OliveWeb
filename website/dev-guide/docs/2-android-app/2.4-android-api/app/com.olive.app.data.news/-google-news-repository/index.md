//[app](../../../index.md)/[com.olive.app.data.news](../index.md)/[GoogleNewsRepository](index.md)

# GoogleNewsRepository

[release]\
class [GoogleNewsRepository](index.md)(openConnection: ([URL](https://developer.android.com/reference/kotlin/java/net/URL.html)) -&gt; [HttpsURLConnection](https://developer.android.com/reference/kotlin/javax/net/ssl/HttpsURLConnection.html) = { it.openConnection() as HttpsURLConnection })

## Constructors

| | |
|---|---|
| [GoogleNewsRepository](-google-news-repository.md) | [release]<br>constructor(openConnection: ([URL](https://developer.android.com/reference/kotlin/java/net/URL.html)) -&gt; [HttpsURLConnection](https://developer.android.com/reference/kotlin/javax/net/ssl/HttpsURLConnection.html) = { it.openConnection() as HttpsURLConnection }) |

## Functions

| Name | Summary |
|---|---|
| [latest](latest.md) | [release]<br>suspend fun [latest](latest.md)(language: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), scope: [NewsScope](../-news-scope/index.md), place: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), category: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;All&quot;): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[NewsArticle](../-news-article/index.md)&gt;<br>Loads the newest news articles from cache and available feeds. |
| [rssLocaleQuery](rss-locale-query.md) | [release]<br>fun [rssLocaleQuery](rss-locale-query.md)(languageTag: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Builds the Google News language and country query for the selected locale. |