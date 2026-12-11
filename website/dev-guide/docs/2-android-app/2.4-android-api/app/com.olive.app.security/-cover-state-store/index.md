//[app](../../../index.md)/[com.olive.app.security](../index.md)/[CoverStateStore](index.md)

# CoverStateStore

[release]\
class [CoverStateStore](index.md)(vault: [EncryptedVault](../-encrypted-vault/index.md))

## Constructors

| | |
|---|---|
| [CoverStateStore](-cover-state-store.md) | [release]<br>constructor(vault: [EncryptedVault](../-encrypted-vault/index.md)) |

## Functions

| Name | Summary |
|---|---|
| [news](news.md) | [release]<br>fun [news](news.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[NewsArticle](../../com.olive.app.data.news/-news-article/index.md)&gt;<br>Reads cached news articles from the encrypted local vault. |
| [restore](restore.md) | [release]<br>fun [restore](restore.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[NewsArticle](../../com.olive.app.data.news/-news-article/index.md)&gt;<br>Restores the saved news feed for the given account. |
| [saveNews](save-news.md) | [release]<br>fun [saveNews](save-news.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), articles: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[NewsArticle](../../com.olive.app.data.news/-news-article/index.md)&gt;)<br>Saves cached news articles into the encrypted local vault. |