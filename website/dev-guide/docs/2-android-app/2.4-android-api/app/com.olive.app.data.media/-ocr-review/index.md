//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OcrReview](index.md)

# OcrReview

[release]\
enum class [OcrReview](index.md) : [Enum](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-enum/index.html)&lt;[OcrReview](index.md)&gt; 

Result of the advisory document-quality/OCR stage.

OCR never decides whether bytes may be uploaded. [RETAKE_RECOMMENDED](-r-e-t-a-k-e_-r-e-c-o-m-m-e-n-d-e-d/index.md) pauses preparation so the UI can recommend another capture. If the user declines, the caller retries with [RETAKE_DECLINED](-r-e-t-a-k-e_-d-e-c-l-i-n-e-d/index.md). This preserves user choice when the on device model is unavailable or unsure.

## Entries

| | |
|---|---|
| [NOT_APPLICABLE](-n-o-t_-a-p-p-l-i-c-a-b-l-e/index.md) | [release]<br>[NOT_APPLICABLE](-n-o-t_-a-p-p-l-i-c-a-b-l-e/index.md) |
| [NOT_RUN](-n-o-t_-r-u-n/index.md) | [release]<br>[NOT_RUN](-n-o-t_-r-u-n/index.md) |
| [PASSED](-p-a-s-s-e-d/index.md) | [release]<br>[PASSED](-p-a-s-s-e-d/index.md) |
| [RETAKE_RECOMMENDED](-r-e-t-a-k-e_-r-e-c-o-m-m-e-n-d-e-d/index.md) | [release]<br>[RETAKE_RECOMMENDED](-r-e-t-a-k-e_-r-e-c-o-m-m-e-n-d-e-d/index.md) |
| [RETAKE_DECLINED](-r-e-t-a-k-e_-d-e-c-l-i-n-e-d/index.md) | [release]<br>[RETAKE_DECLINED](-r-e-t-a-k-e_-d-e-c-l-i-n-e-d/index.md) |

## Companion properties

| Name | Summary |
|---|---|
| [entries](entries.md) | [release]<br>val [entries](entries.md): [EnumEntries](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.enums/-enum-entries/index.html)&lt;[OcrReview](index.md)&gt;<br>Returns an immutable [kotlin.enums.EnumEntries](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.enums/-enum-entries/index.html) list containing the constants of this enum type, in the order they're declared. |

## Companion functions

| Name | Summary |
|---|---|
| [valueOf](value-of.md) | [release]<br>fun [valueOf](value-of.md)(value: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [OcrReview](index.md)<br>Returns the enum constant of this type with the specified name. The string must match exactly an identifier used to declare an enum constant in this type. (Extraneous whitespace characters are not permitted.) |
| [values](values.md) | [release]<br>fun [values](values.md)(): [Array](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-array/index.html)&lt;[OcrReview](index.md)&gt;<br>Returns an array containing the constants of this enum type, in the order they're declared. |