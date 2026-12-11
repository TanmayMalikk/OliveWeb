//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[AdminRepository](index.md)

# AdminRepository

[release]\
class [AdminRepository](index.md)(functions: FirebaseFunctions = FirebaseFunctions.getInstance(&quot;northamerica-northeast1&quot;))

## Constructors

| | |
|---|---|
| [AdminRepository](-admin-repository.md) | [release]<br>constructor(functions: FirebaseFunctions = FirebaseFunctions.getInstance(&quot;northamerica-northeast1&quot;)) |

## Functions

| Name | Summary |
|---|---|
| [accounts](accounts.md) | [release]<br>suspend fun [accounts](accounts.md)(): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[AdminAccountSummary](../-admin-account-summary/index.md)&gt;<br>Loads account rows only after the administrator opens the account directory. |
| [completeOrganizationProfile](complete-organization-profile.md) | [release]<br>suspend fun [completeOrganizationProfile](complete-organization-profile.md)(fullName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), dob: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), email: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), phone: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [UserProfile](../-user-profile/index.md)<br>Saves the organization profile so account storage can load it again. |
| [create](create.md) | [release]<br>suspend fun [create](create.md)(value: [AdminAccountDraft](../-admin-account-draft/index.md))<br>Calls the protected backend to create a staff or admin account. |
| [delete](delete.md) | [release]<br>suspend fun [delete](delete.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Calls the protected backend to delete an allowed staff or admin account. |
| [staffAccounts](staff-accounts.md) | [release]<br>suspend fun [staffAccounts](staff-accounts.md)(): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[AdminAccountSummary](../-admin-account-summary/index.md)&gt;<br>Loads staff rows and calculated workloads only on the Staff management screen. |
| [summary](summary.md) | [release]<br>suspend fun [summary](summary.md)(): [AccountCounts](../-account-counts/index.md)<br>Loads only dashboard totals so sign in does not download every organization account. |