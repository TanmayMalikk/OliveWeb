//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[AccountPolicy](index.md)/[nextSetup](next-setup.md)

# nextSetup

[release]\
fun [nextSetup](next-setup.md)(profile: [UserProfile](../-user-profile/index.md)?, role: [AccountRole](../-account-role/index.md)): [AccountSetupStep](../-account-setup-step/index.md)

Returns the setup rules for the selected account role.

#### Parameters

release

| | |
|---|---|
| profile | Profile to check, or null when none has been saved. |
| role | Role that selects the setup steps required. |