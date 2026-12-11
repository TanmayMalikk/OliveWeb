//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[AccountRoleSerializer](index.md)

# AccountRoleSerializer

[release]\
object [AccountRoleSerializer](index.md) : KSerializer&lt;[AccountRole](../-account-role/index.md)&gt;

## Properties

| Name | Summary |
|---|---|
| [descriptor](descriptor.md) | [release]<br>open override val [descriptor](descriptor.md): SerialDescriptor |

## Functions

| Name | Summary |
|---|---|
| [deserialize](deserialize.md) | [release]<br>open override fun [deserialize](deserialize.md)(decoder: Decoder): [AccountRole](../-account-role/index.md)<br>Deserializes the account role from stored representation. |
| [serialize](serialize.md) | [release]<br>open override fun [serialize](serialize.md)(encoder: Encoder, value: [AccountRole](../-account-role/index.md))<br>Serializes the account role name. |