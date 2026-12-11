//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[AccountPolicy](index.md)

# AccountPolicy

[release]\
object [AccountPolicy](index.md)

## Functions

| Name | Summary |
|---|---|
| [legacyUserEmail](legacy-user-email.md) | [release]<br>fun [legacyUserEmail](legacy-user-email.md)(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Recreates the hidden email format used by older personal accounts. |
| [nextSetup](next-setup.md) | [release]<br>fun [nextSetup](next-setup.md)(profile: [UserProfile](../-user-profile/index.md)?, role: [AccountRole](../-account-role/index.md)): [AccountSetupStep](../-account-setup-step/index.md)<br>Returns the setup rules for the selected account role. |
| [organizationProfileNeedsSetup](organization-profile-needs-setup.md) | [release]<br>fun [organizationProfileNeedsSetup](organization-profile-needs-setup.md)(value: [UserProfile](../-user-profile/index.md)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)<br>Finds missing staff or admin details that must be completed before opening their portal. |
| [personalProfileNeedsSetup](personal-profile-needs-setup.md) | [release]<br>fun [personalProfileNeedsSetup](personal-profile-needs-setup.md)(value: [UserProfile](../-user-profile/index.md)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)<br>Finds missing personal details that must be completed before using the safe app. |
| [signInEmail](sign-in-email.md) | [release]<br>fun [signInEmail](sign-in-email.md)(identifier: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../-account-role/index.md)): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)<br>Converts a username into its internal sign in email. |