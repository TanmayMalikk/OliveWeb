//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[LocalAccountRepository](index.md)/[historyRecords](history-records.md)

# historyRecords

[release]\
open suspend override fun [historyRecords](history-records.md)(identity: [AccountIdentity](../-account-identity/index.md)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[HistoryRecord](../-history-record/index.md)&gt;

Loads private activity history records for this account.

#### Parameters

release

| | |
|---|---|
| identity | Identity whose history is requested. Local accounts keep no history. |