# Appearance and discreet account alerts

Android and web offer **Use system default**, **Light**, and **Dark** under Appearance in account settings. System is the initial choice and follows system changes. Explicit choices are local to the phone/browser rather than synced to other devices. Android also exposes the same control in both covers' account panels. Shared surfaces, forms, dialogs, and system-bar icon contrast follow the selected theme.

The light palette retains the existing olive colors. Dark mode uses neutral charcoal surfaces, green accents, bright neutral text, and visible outlines. Controls use labels and radio selection indicators rather than color alone.

## Accessibility verification

- `OliveContrastTest` checks Material text pairs at 4.5:1 and meaningful outlines at 3:1 for both themes. It also runs full-severity protanopia, deuteranopia, tritanopia, and grayscale simulations. Existing light-palette WCAG/APCA checks remain.
- `web/tests/appearance.spec.ts` checks rendered text in both themes on the download page, a representative workspace/settings fixture, and the actual walkthrough overlay, using the same simulations. It also verifies persistence and live system-theme changes.
- `AppearanceSettingsUiTest` verifies Android selection, persistence, and palette switching; it requires an Android device/emulator to execute.
- `OliveComponentContrastTest` checks shared button, card and icon-button foreground correction and readable disabled states. Shared fields use opaque borders and readable disabled labels, values and hints.
- `web/tests/contrast-audit.spec.ts` runs axe text-contrast checks in light and dark mode across public pages, private navigation sections, populated owner/admin/staff panels, hover/focus states, messaging errors and invitation/managed-account dialogs. `appearance.spec.ts` also checks input and outline-button boundaries at 3:1.
- Android screen repairs include theme-aware document/map/composer panels, icon badges, onboarding progress, managed-account dialogs and the chat quick-exit hint. Media badges use opaque white text over a sufficiently dark scrim rather than inheriting a theme-dependent white token.
- These checks cover the theme tokens and representative UI, not universal certification of every screen, image, map tile, or externally supplied document. See [WCAG 2.2 contrast](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html) and [non-text contrast](https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast.html).

## Account alerts

For USER accounts, emails use the saved cover name, **Olive Fitness** or **Daily Digest**, in the sender display name, subject, and HTML header. Routine alerts invite the recipient to open the app without exposing chats, safety plans, support tickets, locations, or release notes. Sign-in alerts retain their device/platform, timestamp, and password-change warning. Consent and duplicate-send controls are unchanged. Staff, admin, and safe-contact email content retains its existing detail.

Android user update notifications use the selected cover title and neutral copy. The update channel is named Account updates. Upload notifications omit encryption terminology. Foreground location services still accurately disclose active location sharing and keep their stop action. They use the cover title rather than exposing the private workspace. Staff/admin alert details remain available.

The SMTP sender mailbox/domain is unchanged: changing its display name does not conceal mail headers or authorize a different sender domain. Emails already delivered and notifications posted by older app versions cannot be recalled.

## Rollout

Build/publish the updated Android app and deploy the web app. The email template is shared by these Firebase endpoints; deploy them individually or in an explicit comma-separated list:

`emailOnFriendInviteClaimed`, `emailOnLiveLocationSession`, `checkExpiringLocationShares`, `emailOnConversationUpdated`, `emailOnSafetyPlanUpdated`, `emailOnAppRelease`, `recordDeviceSignIn`.

Avoid a blanket functions deployment because other endpoints may have changes maintained elsewhere.
