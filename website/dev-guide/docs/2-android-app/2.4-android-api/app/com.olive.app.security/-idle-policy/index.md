//[app](../../../index.md)/[com.olive.app.security](../index.md)/[IdlePolicy](index.md)

# IdlePolicy

[release]\
object [IdlePolicy](index.md)

## Properties

| Name | Summary |
|---|---|
| [DEFAULT_TIMEOUT_SECONDS](-d-e-f-a-u-l-t_-t-i-m-e-o-u-t_-s-e-c-o-n-d-s.md) | [release]<br>const val [DEFAULT_TIMEOUT_SECONDS](-d-e-f-a-u-l-t_-t-i-m-e-o-u-t_-s-e-c-o-n-d-s.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 60 |
| [MAX_TIMEOUT_SECONDS](-m-a-x_-t-i-m-e-o-u-t_-s-e-c-o-n-d-s.md) | [release]<br>const val [MAX_TIMEOUT_SECONDS](-m-a-x_-t-i-m-e-o-u-t_-s-e-c-o-n-d-s.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 420 |
| [timeoutOptions](timeout-options.md) | [release]<br>val [timeoutOptions](timeout-options.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)&gt; |

## Functions

| Name | Summary |
|---|---|
| [countdown](countdown.md) | [release]<br>fun [countdown](countdown.md)(elapsedMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), warningDurationMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), idleDurationMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)?<br>Computes countdown. |
| [extendOptions](extend-options.md) | [release]<br>fun [extendOptions](extend-options.md)(currentSeconds: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)&gt;<br>Returns up to three ascending idle timeout options (in seconds) strictly larger than [currentSeconds](extend-options.md) so users can extend their timeout directly from the inactivity warning dialog. |
| [normalizeTimeout](normalize-timeout.md) | [release]<br>fun [normalizeTimeout](normalize-timeout.md)(seconds: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)<br>Normalizes timeout. |