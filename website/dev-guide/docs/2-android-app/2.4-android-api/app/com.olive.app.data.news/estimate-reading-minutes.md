//[app](../../index.md)/[com.olive.app.data.news](index.md)/[estimateReadingMinutes](estimate-reading-minutes.md)

# estimateReadingMinutes

[release]\
fun [estimateReadingMinutes](estimate-reading-minutes.md)(title: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), summary: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), wordCount: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)? = null): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)

Estimates reading time in minutes based on actual article word count. Standard adult reading speed for news prose is ~200 words per minute.

#### Return

Estimated minutes to read the full story (minimum 1 minute).

#### Parameters

release

| | |
|---|---|
| title | Article title string. |
| summary | Article summary string. |
| wordCount | Actual article body word count when extracted from publisher metadata. |

[release]\
fun [estimateReadingMinutes](estimate-reading-minutes.md)(article: [NewsArticle](-news-article/index.md)): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)

Estimates reading time in minutes for a [NewsArticle](-news-article/index.md) using its actual word count when available.

#### Return

Estimated reading minutes.

#### Parameters

release

| | |
|---|---|
| article | News article to evaluate. |