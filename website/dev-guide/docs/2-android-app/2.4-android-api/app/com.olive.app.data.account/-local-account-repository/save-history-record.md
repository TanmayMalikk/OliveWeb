//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[LocalAccountRepository](index.md)/[saveHistoryRecord](save-history-record.md)

# saveHistoryRecord

[release]\
open suspend override fun [saveHistoryRecord](save-history-record.md)(identity: [AccountIdentity](../-account-identity/index.md), record: [HistoryRecord](../-history-record/index.md))

Adds one account activity record to storage.

#### Parameters

release

| | |
|---|---|
| identity | Identity that owns the record. Local accounts do not keep history. |