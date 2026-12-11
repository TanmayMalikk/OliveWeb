//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[PrivateEntryKindSerializer](index.md)

# PrivateEntryKindSerializer

[release]\
object [PrivateEntryKindSerializer](index.md) : KSerializer&lt;[PrivateEntryKind](../-private-entry-kind/index.md)&gt;

## Properties

| Name | Summary |
|---|---|
| [descriptor](descriptor.md) | [release]<br>open override val [descriptor](descriptor.md): SerialDescriptor |

## Functions

| Name | Summary |
|---|---|
| [deserialize](deserialize.md) | [release]<br>open override fun [deserialize](deserialize.md)(decoder: Decoder): [PrivateEntryKind](../-private-entry-kind/index.md)<br>Deserializes the entry kind, falling back to [PrivateEntryKind.Note](../-private-entry-kind/-note/index.md). |
| [serialize](serialize.md) | [release]<br>open override fun [serialize](serialize.md)(encoder: Encoder, value: [PrivateEntryKind](../-private-entry-kind/index.md))<br>Serializes the entry kind by name. |