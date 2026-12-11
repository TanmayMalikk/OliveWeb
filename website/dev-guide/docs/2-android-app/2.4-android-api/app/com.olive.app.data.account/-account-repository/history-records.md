//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[AccountRepository](index.md)/[historyRecords](history-records.md)

# historyRecords

[release]\
abstract suspend fun [historyRecords](history-records.md)(identity: [AccountIdentity](../-account-identity/index.md)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[HistoryRecord](../-history-record/index.md)&gt;

Loads the private activity history saved for this account.

#### Parameters

release

| | |
|---|---|
| identity | Identity whose history records are loaded. |