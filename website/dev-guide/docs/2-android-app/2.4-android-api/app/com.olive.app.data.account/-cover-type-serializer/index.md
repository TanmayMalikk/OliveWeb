//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[CoverTypeSerializer](index.md)

# CoverTypeSerializer

[release]\
object [CoverTypeSerializer](index.md) : KSerializer&lt;[CoverType](../-cover-type/index.md)&gt;

## Properties

| Name | Summary |
|---|---|
| [descriptor](descriptor.md) | [release]<br>open override val [descriptor](descriptor.md): SerialDescriptor |

## Functions

| Name | Summary |
|---|---|
| [deserialize](deserialize.md) | [release]<br>open override fun [deserialize](deserialize.md)(decoder: Decoder): [CoverType](../-cover-type/index.md)<br>Deserializes the cover type from stored representation. |
| [serialize](serialize.md) | [release]<br>open override fun [serialize](serialize.md)(encoder: Encoder, value: [CoverType](../-cover-type/index.md))<br>Serializes the cover type name. |