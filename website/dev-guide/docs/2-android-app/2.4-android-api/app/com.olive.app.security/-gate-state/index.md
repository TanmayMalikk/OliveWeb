//[app](../../../index.md)/[com.olive.app.security](../index.md)/[GateState](index.md)

# GateState

[release]\
data class [GateState](index.md)(val failures: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 0)

## Constructors

| | |
|---|---|
| [GateState](-gate-state.md) | [release]<br>constructor(failures: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 0) |

## Properties

| Name | Summary |
|---|---|
| [failures](failures.md) | [release]<br>val [failures](failures.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) |

## Functions

| Name | Summary |
|---|---|
| [failed](failed.md) | [release]<br>fun [failed](failed.md)(): [GateState](index.md)<br>Returns true when the failed-PIN limit has locked private entry. |