//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaTransferStatus](index.md)

# MediaTransferStatus

[release]\
enum class [MediaTransferStatus](index.md) : [Enum](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-enum/index.html)&lt;[MediaTransferStatus](index.md)&gt; 

Durable upload state persisted by [MediaTransferStore](../-media-transfer-store/index.md) and advanced by [MediaUploadWorker](../-media-upload-worker/index.md).

## Entries

| | |
|---|---|
| [QUEUED](-q-u-e-u-e-d/index.md) | [release]<br>[QUEUED](-q-u-e-u-e-d/index.md) |
| [CREATING_SESSION](-c-r-e-a-t-i-n-g_-s-e-s-s-i-o-n/index.md) | [release]<br>[CREATING_SESSION](-c-r-e-a-t-i-n-g_-s-e-s-s-i-o-n/index.md) |
| [UPLOADING](-u-p-l-o-a-d-i-n-g/index.md) | [release]<br>[UPLOADING](-u-p-l-o-a-d-i-n-g/index.md) |
| [FINALIZING](-f-i-n-a-l-i-z-i-n-g/index.md) | [release]<br>[FINALIZING](-f-i-n-a-l-i-z-i-n-g/index.md) |
| [COMPLETE](-c-o-m-p-l-e-t-e/index.md) | [release]<br>[COMPLETE](-c-o-m-p-l-e-t-e/index.md) |
| [FAILED](-f-a-i-l-e-d/index.md) | [release]<br>[FAILED](-f-a-i-l-e-d/index.md) |
| [CANCELLED](-c-a-n-c-e-l-l-e-d/index.md) | [release]<br>[CANCELLED](-c-a-n-c-e-l-l-e-d/index.md) |

## Companion properties

| Name | Summary |
|---|---|
| [entries](entries.md) | [release]<br>val [entries](entries.md): [EnumEntries](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.enums/-enum-entries/index.html)&lt;[MediaTransferStatus](index.md)&gt;<br>Returns an immutable [kotlin.enums.EnumEntries](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.enums/-enum-entries/index.html) list containing the constants of this enum type, in the order they're declared. |

## Companion functions

| Name | Summary |
|---|---|
| [valueOf](value-of.md) | [release]<br>fun [valueOf](value-of.md)(value: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [MediaTransferStatus](index.md)<br>Returns the enum constant of this type with the specified name. The string must match exactly an identifier used to declare an enum constant in this type. (Extraneous whitespace characters are not permitted.) |
| [values](values.md) | [release]<br>fun [values](values.md)(): [Array](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-array/index.html)&lt;[MediaTransferStatus](index.md)&gt;<br>Returns an array containing the constants of this enum type, in the order they're declared. |