//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[SafetyPlanIntake](index.md)

# SafetyPlanIntake

[release]\
@Serializable

data class [SafetyPlanIntake](index.md)(val completed: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, val abuseTypes: [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[AbuseType](../-abuse-type/index.md)&gt; = emptySet(), val immigrationStatus: [ImmigrationStatus](../-immigration-status/index.md) = ImmigrationStatus.PREFER_NOT_TO_SAY, val dependants: [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[DependantNeed](../-dependant-need/index.md)&gt; = emptySet(), val financialSituation: [FinancialSituation](../-financial-situation/index.md) = FinancialSituation.PREFER_NOT_TO_SAY, val transportSituation: [TransportSituation](../-transport-situation/index.md) = TransportSituation.PREFER_NOT_TO_SAY, val circumstances: [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[SafetyCircumstance](../-safety-circumstance/index.md)&gt; = emptySet())

Private onboarding questionnaire answers that tailor the user's initial safety plan documents and steps.

## Constructors

| | |
|---|---|
| [SafetyPlanIntake](-safety-plan-intake.md) | [release]<br>constructor(completed: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, abuseTypes: [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[AbuseType](../-abuse-type/index.md)&gt; = emptySet(), immigrationStatus: [ImmigrationStatus](../-immigration-status/index.md) = ImmigrationStatus.PREFER_NOT_TO_SAY, dependants: [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[DependantNeed](../-dependant-need/index.md)&gt; = emptySet(), financialSituation: [FinancialSituation](../-financial-situation/index.md) = FinancialSituation.PREFER_NOT_TO_SAY, transportSituation: [TransportSituation](../-transport-situation/index.md) = TransportSituation.PREFER_NOT_TO_SAY, circumstances: [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[SafetyCircumstance](../-safety-circumstance/index.md)&gt; = emptySet()) |

## Properties

| Name | Summary |
|---|---|
| [abuseTypes](abuse-types.md) | [release]<br>@Serializable(with = [AbuseTypeSetSerializer::class](../-abuse-type-set-serializer/index.md))<br>val [abuseTypes](abuse-types.md): [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[AbuseType](../-abuse-type/index.md)&gt; |
| [circumstances](circumstances.md) | [release]<br>@Serializable(with = [SafetyCircumstanceSetSerializer::class](../-safety-circumstance-set-serializer/index.md))<br>val [circumstances](circumstances.md): [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[SafetyCircumstance](../-safety-circumstance/index.md)&gt; |
| [completed](completed.md) | [release]<br>val [completed](completed.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) |
| [dependants](dependants.md) | [release]<br>@Serializable(with = [DependantNeedSetSerializer::class](../-dependant-need-set-serializer/index.md))<br>val [dependants](dependants.md): [Set](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-set/index.html)&lt;[DependantNeed](../-dependant-need/index.md)&gt; |
| [financialSituation](financial-situation.md) | [release]<br>@Serializable(with = [FinancialSituationSerializer::class](../-financial-situation-serializer/index.md))<br>val [financialSituation](financial-situation.md): [FinancialSituation](../-financial-situation/index.md) |
| [hasAnySelection](has-any-selection.md) | [release]<br>val [hasAnySelection](has-any-selection.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) |
| [immigrationStatus](immigration-status.md) | [release]<br>@Serializable(with = [ImmigrationStatusSerializer::class](../-immigration-status-serializer/index.md))<br>val [immigrationStatus](immigration-status.md): [ImmigrationStatus](../-immigration-status/index.md) |
| [transportSituation](transport-situation.md) | [release]<br>@Serializable(with = [TransportSituationSerializer::class](../-transport-situation-serializer/index.md))<br>val [transportSituation](transport-situation.md): [TransportSituation](../-transport-situation/index.md) |

## Functions

| Name | Summary |
|---|---|
| [toMap](to-map.md) | [release]<br>fun [toMap](to-map.md)(): [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [Any](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-any/index.html)&gt;<br>Converts questionnaire answers into a plain map for structured Firebase profile storage. |