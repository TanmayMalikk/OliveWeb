# Storyboard & Design System

Product: **Olive Branch** — a discreet Android safety app for people planning to leave domestic violence, hidden behind an ordinary cover app. Ecosystem: Android app (roles User, Safe Contact, Staff, Administrator), **Olive Tree** (staff/admin workspace), web portal with **Little Grove** game cover, Wear OS fitness companion. Educational student prototype (MacEwan University) — not an emergency service; say so once, at the close.

Source of truth for features: `FEATURES.md` + root `README.md`. Never claim anything not listed there.

## Concept
The single live phone is the protagonist. It never unmounts; it walks between compositions.
The **stage colour carries the story**: daylight (WarmWhite) is the visible cover world; deep olive (DarkOlive → Ink) is the private layer behind it. The shift happens on scene 05 when we go "inside", and returns to daylight at Quick Exit.

## Tokens
Colour (use few at once):
- `--day` #EEF2E8 (WarmWhite) — light stage
- `--paper` #FFFFFF — laptop/browser surfaces
- `--ink` #253322 — text on light, deepest dark stage
- `--olive` #354E2C — primary accent, wordmark
- `--night` #314B28 (DarkOlive) — private-layer stage
- `--pale` #E3EEDB — text on dark
- `--sage` #CDE0C3, `--outline` #5D6952, `--divider` #75816A — hairlines, quiet details
No gradients except a single soft radial "light pool" behind the phone. No glass, no neon, no particles.

Type (bundled locally via @fontsource, works offline):
- Display: **Newsreader** variable (opsz high, weight 300–420), tight leading 0.98, tracking -0.02em. Kin to the web portal's Charter headings.
- Text/UI: **Hanken Grotesk** variable, 400/500. Sentence case. No all-caps eyebrows, no "→" in buttons, no middle-dot meta strings.
- Scale on 1920×1080 canvas: 168 / 112 / 72 / 44 / 28 / 20 px.

Layout: fixed 1920×1080 canvas scaled to fit (letterboxed with stage colour). Text left-aligned, ragged-right, max ~28ch for headlines, ~52ch for body. Centered only in opening and closing. Grid: 12 columns, 120px outer margin.

Motion: device moves 1.1s `power3.inOut`; text line-mask reveals 0.9s `expo.out` stagger 0.07; stage colour 0.9s. One hero move per scene. Everything interruptible/reversible. `prefers-reduced-motion` → crossfades only.

Device: realistic phone (1080×2424 aspect ≈ 0.4455), thin 10px bezel, 46px screen radius, punch-hole camera, side buttons, layered soft shadow. Laptop (paper browser chrome) and watch (round, 1:1) are secondary.

## Scenes
| # | id | Stage | Phone pose | Content |
|---|---|---|---|---|
| 01 | opening | day | rises from below to centre, slight tilt settling to 0 | Olive mark draws in; "Olive Branch" wordmark; phone already live (Olive Fitness cover) |
| 02 | problem | ink | parked below frame (opacity 0, still streaming) | "For someone living with abuse, a safety app can be one more thing to hide." + one quiet line: "Being found with it can make things worse." |
| 03 | plain-sight | day | right third, front-facing, interactive | "It looks like a fitness app. It is one." Small list of real cover features (meals, workouts, vitals, watch sync) |
| 04 | covers | day | shrinks to left, part of a row | Three covers with real icons: Olive Fitness (Android), Daily Digest (Android), Little Grove (web). "Choose a cover. The launcher name and icon follow." Phone is the live Fitness one; others shown as icons only, not running |
| 05 | the-way-in | day → night | enlarges, centre-left, interactive | "A trigger phrase or a hidden olive. Then a PIN or device lock." Presenter performs real entry. Stage darkens as we go inside |
| 06 | workspace | night | large, centred, demo mode recommended | "A private workspace, gated apart from the cover." Free navigation |
| 07 | quick-exit | night → day | small, right | Huge type: "One tap and it's a fitness app again." Notes: five failed PINs trigger Quick Exit; background & idle lock |
| 08 | plan | night | left, interactive | Safety plan: seeded from intake, works offline, shared only with chosen contacts, consultation with staff |
| 09 | document | night | right, slight perspective | Notes & incidents, encrypted documents, camera + on-device OCR. Three short statements |
| 10 | connect | night | centre, smaller | Safe Contacts: encrypted chat, voice calls, live location sharing. "Nothing is shared until you choose it." |
| 11 | emergency | ink | centre-right, interactive | Long-press the olive on the cover to send an emergency alert; report PDF with location to administrators. Restrained, no red |
| 12 | web | day | phone small at right edge; laptop enters | Laptop shows the real web portal (iframe http://127.0.0.1:5173 if running; otherwise a clearly labelled "Web portal not running" panel). Little Grove cover, Olive Tree staff/admin workspace |
| 13 | watch | day | phone left; watch reveal | Wear OS fitness companion: steps, heart rate, phone sync, tiles. Watch face is a labelled illustration (no live watch) |
| 14 | ecosystem | night | phone centre, laptop left, watch right | Four roles: User, Safe Contact, Staff, Administrator — one system |
| 15 | closing | day | phone recedes, fades | Olive mark + "Olive Branch" + "Help, hidden in plain sight." Small line: "Educational prototype. Not an emergency service." |

Presenter notes per scene live in `src/content/scenes.js`.
