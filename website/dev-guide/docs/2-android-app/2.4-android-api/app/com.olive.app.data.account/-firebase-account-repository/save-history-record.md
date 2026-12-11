//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[FirebaseAccountRepository](index.md)/[saveHistoryRecord](save-history-record.md)

# saveHistoryRecord

[release]\
open suspend override fun [saveHistoryRecord](save-history-record.md)(identity: [AccountIdentity](../-account-identity/index.md), record: [HistoryRecord](../-history-record/index.md))

One object per event avoids overwriting another device's history.

#### Parameters

release

| | |
|---|---|
| identity | Identity that owns the history record. |