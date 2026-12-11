//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[UserProfile](index.md)

# UserProfile

[release]\
@Serializable

data class [UserProfile](index.md)(val username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val fullName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val affectedNames: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val abuserName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val dob: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val language: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val situation: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val region: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val triggerHash: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val contacts: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[SafeContact](../-safe-contact/index.md)&gt; = emptyList(), val address: [DeliveryAddress](../-delivery-address/index.md) = DeliveryAddress(), val coverType: [CoverType](../-cover-type/index.md) = CoverType.FITNESS, val role: [AccountRole](../-account-role/index.md) = AccountRole.USER, val email: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val emailCommunicationConsent: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, val phone: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, val safetyIntake: [SafetyPlanIntake](../-safety-plan-intake/index.md) = SafetyPlanIntake())

## Constructors

| | |
|---|---|
| [UserProfile](-user-profile.md) | [release]<br>constructor(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, fullName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, affectedNames: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, abuserName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, dob: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, language: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, situation: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, region: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, triggerHash: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, contacts: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[SafeContact](../-safe-contact/index.md)&gt; = emptyList(), address: [DeliveryAddress](../-delivery-address/index.md) = DeliveryAddress(), coverType: [CoverType](../-cover-type/index.md) = CoverType.FITNESS, role: [AccountRole](../-account-role/index.md) = AccountRole.USER, email: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, emailCommunicationConsent: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, phone: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;&quot;, safetyIntake: [SafetyPlanIntake](../-safety-plan-intake/index.md) = SafetyPlanIntake()) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Properties

| Name | Summary |
|---|---|
| [abuserName](abuser-name.md) | [release]<br>val [abuserName](abuser-name.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [address](address.md) | [release]<br>val [address](address.md): [DeliveryAddress](../-delivery-address/index.md) |
| [affectedNames](affected-names.md) | [release]<br>val [affectedNames](affected-names.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [contacts](contacts.md) | [release]<br>@Serializable(with = SafeContactListSerializer::class)<br>val [contacts](contacts.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[SafeContact](../-safe-contact/index.md)&gt; |
| [coverType](cover-type.md) | [release]<br>val [coverType](cover-type.md): [CoverType](../-cover-type/index.md) |
| [dob](dob.md) | [release]<br>val [dob](dob.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [email](email.md) | [release]<br>val [email](email.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [emailCommunicationConsent](email-communication-consent.md) | [release]<br>val [emailCommunicationConsent](email-communication-consent.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) |
| [fullName](full-name.md) | [release]<br>val [fullName](full-name.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [language](language.md) | [release]<br>val [language](language.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [phone](phone.md) | [release]<br>val [phone](phone.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [region](region.md) | [release]<br>val [region](region.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [role](role.md) | [release]<br>val [role](role.md): [AccountRole](../-account-role/index.md) |
| [safetyIntake](safety-intake.md) | [release]<br>val [safetyIntake](safety-intake.md): [SafetyPlanIntake](../-safety-plan-intake/index.md) |
| [situation](situation.md) | [release]<br>val [situation](situation.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [triggerHash](trigger-hash.md) | [release]<br>val [triggerHash](trigger-hash.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [username](username.md) | [release]<br>val [username](username.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |

## Functions

| Name | Summary |
|---|---|
| [toJson](to-json.md) | [release]<br>fun [toJson](to-json.md)(): [JSONObject](https://developer.android.com/reference/kotlin/org/json/JSONObject.html)<br>Converts this profile into JSON for protected storage. |
| [toMap](to-map.md) | [release]<br>fun [toMap](to-map.md)(): [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [Any](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-any/index.html)&gt;<br>Converts this account record into fields that Firebase can store. |