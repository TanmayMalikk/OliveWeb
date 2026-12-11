//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[MessagingRepository](index.md)/[searchUsers](search-users.md)

# searchUsers

[release]\
suspend fun [searchUsers](search-users.md)(query: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), currentUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[DirectoryUser](../-directory-user/index.md)&gt;

Resolves encryption identities only for existing authorized connections.

#### Parameters

release

| | |
|---|---|
| query | Exact username to look up. |