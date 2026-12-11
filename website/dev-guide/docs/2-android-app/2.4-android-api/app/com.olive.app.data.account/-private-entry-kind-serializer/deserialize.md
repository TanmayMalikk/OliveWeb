//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[PrivateEntryKindSerializer](index.md)/[deserialize](deserialize.md)

# deserialize

[release]\
open override fun [deserialize](deserialize.md)(decoder: Decoder): [PrivateEntryKind](../-private-entry-kind/index.md)

Deserializes the entry kind, falling back to [PrivateEntryKind.Note](../-private-entry-kind/-note/index.md).

#### Return

The decoded entry type, defaulting to Note when the stored name is unknown.

#### Parameters

release

| | |
|---|---|
| decoder | Decoder that reads the stored entry kind string. |