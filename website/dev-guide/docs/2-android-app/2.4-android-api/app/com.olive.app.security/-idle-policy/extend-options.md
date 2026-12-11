//[app](../../../index.md)/[com.olive.app.security](../index.md)/[IdlePolicy](index.md)/[extendOptions](extend-options.md)

# extendOptions

[release]\
fun [extendOptions](extend-options.md)(currentSeconds: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)&gt;

Returns up to three ascending idle timeout options (in seconds) strictly larger than [currentSeconds](extend-options.md) so users can extend their timeout directly from the inactivity warning dialog.

#### Return

Ascending list of available extension durations, or empty when already at [MAX_TIMEOUT_SECONDS](-m-a-x_-t-i-m-e-o-u-t_-s-e-c-o-n-d-s.md).

#### Parameters

release

| | |
|---|---|
| currentSeconds | Currently configured idle timeout duration in seconds. |