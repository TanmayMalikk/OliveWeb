# Handover prompt: Olive Branch guided tour ("Four days with Noor")

You are taking over a project that another AI coding assistant (Claude) built. Read this fully, then read the files named below before changing anything.

## 1. What exists

An interactive, narrated guided tour of the Olive Branch safety app, in `FinalPres/presentation/tour/`. It follows a fictional survivor, Noor, across four days.

- Stack: vanilla ES modules, no framework. Dev server is Vite at 127.0.0.1:5180 (tour at `/tour/`).
- Files:
  - `tour/index.html`: every fake phone screen (`<section class="scr" id="s-...">`), plus a second phone `#device2 > #screen2`.
  - `tour/tour.js`: the engine and all beats (`B.reach`, `B.onboard`, `B.chat`, ...). Core helpers: `show`, `say`, `line`, `cue`, `dayCard`, `device`, `duo`, `who`, `quietUnlock`.
  - `tour/tour.css` and `tour/tour-app.css`: layout and the fake app UI styling.
  - `tour/scenes.js` and `tour/scenes.css`: SVG animated background scenes, chosen by `BEAT_SCENE`.
  - `tour/audio/*.ogg` and `manifest.json`: pre-rendered narration (Kokoro-82M). Clips are matched by the exact line text.
  - `tour/tools/lines.txt` and `tour/tools/make_voices.py`: line list and renderer. Add `--only-missing` to render only new lines.
  - `tour/SCRIPT.md`: the full narration script, in order.
  - `presentation/README.md`: how to run it, plus the `?at=<beat>` jump names.
- URL params: `?fast`, `?mute`, `?nobegin`, `?auto`, `?manual`, `?clean`, `?at=<beat>`.
- Story order (beat chain): reach → onboard → cnews → cfit → food → cweb → monday → pin → home → evening → recoveryset → broken → recovery → wednesday → docs → setup → chat → group → plan → share → support → consult → map → friday → report → admin → staff → resolve → end.
- Duo mode shows two phones side by side for messaging, calls, sharing, consult, map and admin. It only runs at innerWidth >= 900 and innerHeight >= 560, and falls back to one phone otherwise.

## 2. Your three goals

### A. Turn the background animation into a real, much better video
Today the background is a set of looping SVG cartoon scenes with simple figures. The tour should instead feel like a produced, cinematic short film that tells the story visually from start to finish, ending with Noor getting real help through Olive.

- Produce a polished, high-fidelity video (or video-grade rendered sequences) for each story part, replacing or heavily upgrading the SVG scenes.
- Keep it non-graphic. Never show violence. The broken-phone beat is shown only as him storming out and a cracked phone on the floor.
- Cut the video against the existing narration timing, and keep the phone UI as the foreground hero.
- Suggested approach: storyboard the beats, generate or animate the footage, then integrate it as `<video>` layers keyed by beat, with the SVG scenes kept as a fallback. Keep it smooth and non-jittery. Earlier versions had a jumping sprite caused by a non-looping animation, so loop points must be seamless.
- Videos need compressed web formats (mp4/webm), a poster frame, and `prefers-reduced-motion` and mobile fallbacks.

### B. Clean up the narrator text
- Rewrite `SCRIPT.md` lines so they sound natural, warm and calm, and are consistent in tense and voice. Cut repetition, filler and anything that reads like UI documentation.
- Do not use acronyms in spoken lines; the TTS engine mangles them. Write words out (for example "pin", "opaque", "olive").
- Use one name per concept. The web hidden entry is called "leaf" and the phone one is "olive".
- Short sentences with deliberate punctuation: the renderer pauses at commas, colons and full stops.
- Stay factually accurate (see section 4).
- Any wording change needs a new audio clip: edit the line in `tour.js`, update `tools/lines.txt`, then re-render with `make_voices.py ... --only-missing`. Then regenerate `SCRIPT.md`. Check that every spoken line has a clip by comparing the lines the tour speaks (`window.__tour.said`) against `audio/manifest.json`.

### C. Make the in-presentation phone UI a 1:1 copy of the real app
The fake screens in `index.html` and `tour-app.css` were hand-built from reading the Android code and are close but not exact. Make them pixel- and behaviour-faithful to the real app.

- The source of truth is read-only production code. Never edit it:
  - `app/` (Android, Jetpack Compose: layouts, `res/values/*.xml` strings, colours, typography, shapes, icons)
  - `web/` (React web app, `web/src/...`)
  - `wear/` (watch)
  - `functions/`
- Work screen by screen. For each `<section id="s-...">`, find its Compose or React source, then match exact copy and strings (use the `res/values/*.xml` strings), spacing, type scale, colours, corner radii, icons, element order and states (empty, loading, error, selected).
- Prefer real captures to eyeballing. If an Android emulator or device is available, install the app and take screenshots to diff against the tour screens.
- Keep the existing interaction hooks. Element IDs used by `tour.js` (`#msg-mic`, `#sc-plan`, `#ob-next` and so on) must keep working, or be updated in `tour.js` together.
- Known approximations to fix first:
  - Web "Get Olive Branch" page and QR: illustrative only.
  - Web library home: illustrative only.
  - The Little Grove cover screenshot (`/screens/little-grove.png`) should be checked, since I could not confirm where that folder lives.
  - Onboarding screens (`s-ob`): verified for the field labels, not for layout.
  - The shield "helper" graphic in the scenes: generic, not the real logo.

## 3. Hard rules (non-negotiable)
- Never modify production code in `app/`, `wear/`, `web/` or `functions/`.
- The bridge binds to 127.0.0.1 only. Never disable FLAG_SECURE.
- Synthetic demo data only. Never contact real people or emergency services, never send real alerts or messages, and hotline numbers are display-only.
- Never invent or redraw logos. Use genuine assets only (see `presentation/BRAND_GUIDELINES.md`).
- Products, codes, names and numbers in the story are fictional.
- Keep personal details (the user's email, name, machine paths) out of any outside service, request or public file.
- Only a static copy of the tour may ever be tunnelled or shared. No load tests and no Firebase credentials.

## 4. Facts the narration must not get wrong
- Safe Contacts do not receive emergency alerts. Emergency contacts do. The emergency duo's second phone is Marcus (an admin), not Elise.
- Do not overstate encryption:
  - The admin location feed is protected by role rules, not end-to-end encrypted.
  - Safety plans are not end-to-end encrypted.
  - Group chat has no re-keying.
  - The PIN and trigger word never leave the device.
  - Account recovery uses OPAQUE (say "opaque").
- "Recovery key" is wrong. The feature is a **recovery password**, which is the account password. It only works if she turned on "Set up recovery password" earlier on her phone. The web sign-in shows "Unlock encrypted access". It also has Quick Exit and Sign out. Do not claim nothing is left on the laptop.
- Language is taken from the device locale. It is not a field in onboarding.
- The advocate-assisted account creation is story framing, not an app feature.
- Covers: Daily Digest (news), Olive Fitness (fitness), Little Grove (web).

## 5. Known limits of the current build
- Voice, acronym handling and pauses have not been listened to by a person. Review the audio yourself.
- Background scenes only show on desktop-sized layouts, not portrait phones.
- Duo mode collapses to one phone on narrow screens.
- A full TTS render takes about 40 minutes, so use `--only-missing`.
- Temp assets (voice model, Python venv) were kept outside the repo, so you will need to set up Kokoro-82M again.

## 6. How to work and what to report
1. Read `presentation/PROJECT_STATE.md`, `presentation/README.md`, `tour/SCRIPT.md`, then skim `tour/tour.js`.
2. Run the tour (`?at=reach&auto`) and watch it end to end before changing anything.
3. Do goal C first (UI fidelity), then B (narration), then A (video). Re-render audio once, after the script is final.
4. Verify with a fast run at 1440×900 and at 390 px width (`?fast&auto&mute&nobegin`), with no page errors, plus the every-line-has-a-clip check.
5. Report what changed, what you could not verify, and anything that still differs from the real app.
