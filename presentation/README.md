# Olive — cinematic product film (live)

One continuous GSAP-driven product film on a single stage, with interactive pause points where the **real Olive Android app**
(streamed from emulators/devices via scrcpy) can be operated directly inside the phones. No slides. Runs fully locally; no AI/MCP at runtime.

## Start (Windows)
```powershell
cd presentation
npm install          # first time only
npm run presentation # builds, starts the bridge on http://127.0.0.1:8787 and opens the film
```
Presenter window (optional, second screen): http://127.0.0.1:8787/presenter.html

Dev mode (hot reload): `node bridge/server.js` and `npx vite` → http://127.0.0.1:5180/

## Devices
- **Emulators**: start two AVDs (e.g. `emulator -avd Pixel_10` and `emulator -avd medium_phone`; emulator.exe lives in
  `%LOCALAPPDATA%\Android\Sdk\emulator`). Sign the first in as the demo **User**, the second as the demo **Safe Contact** (Olive Branch).
- **Physical phone**: enable USB debugging, connect, accept the RSA prompt; check with `adb devices`.
- Device choice: by default User = `emulator-5554`, Safe Contact = the other device. Override: `http://127.0.0.1:8787/?user=<serial>&safe=<serial>`.
- No device / disconnect: the film keeps playing; phones keep the last frame and reconnect automatically. A missing second device shows a genuine
  recorded still clearly labelled “Recorded screen”. A device is never mirrored into two phones.

## Presenter keys (audience sees nothing but the film)
| Key | Action |
|---|---|
| → / PageDown | play forward to the next checkpoint |
| ← / PageUp | play backward to the previous checkpoint |
| Space | pause / resume the playhead |
| D | at a live hold: give the keyboard to the device (again / Esc to take it back) |
| Esc | release device keyboard, hide overlay |
| F | fullscreen · R restart · H presenter overlay (scrubber, checkpoints, device status) |

At a **live hold** the phone is front-facing and you can click, drag, scroll and type into Android directly. While the keyboard belongs
to the device every key (including arrows/Space/D) goes to Android — press **Esc** first, then →.

## Editing the film
- Timeline: `src/film/timeline.js` — one master timeline; `cp('label', time, { hold: 'user' | 'safe', note })` adds a checkpoint / live hold.
  Holds must leave the phone at rotation 0 and camera ry/rx/roll 0 (input mapping). See `MOTION_TIMELINE.md`.
- Objects: `src/film/main.js` (creation + initial poses), devices `src/film/devices.js`, styles `src/film/film.css`, `scene.css`.
- Genuine assets only: `public/brand` (see `ASSET_MANIFEST.md`), recorded stills `public/rec/stills`, captures `public/screens`.

## Guided tour: "A week with Noor"
http://127.0.0.1:5180/tour/ (dev) · `tour/index.html`, `tour/tour.css` (stage), `tour/tour-app.css` (app UI rebuilt from OliveColors/Compose screens), `tour/tour.js`. One tap per screen, ~57 screens, told as one week:
Mon 7:10 AM Daily Digest: search works as normal search ("library" filters stories), typing the trigger word opens the PIN → PIN (checked on-device, 5th failure quietly returns to cover) → Olive Branch → Quick exit · Mon 6:40 PM Account olive → Account activity → Settings (cover → Olive Fitness, Privacy tab) →
Tue library: Little Grove web (laptop) · Wed 11:40 PM Fitness Settings olive → private entry → encrypted share sheet (revoke per person) (incident pin map) → Documents → camera Document mode: on-device OCR (straighten, read text, confidence, encrypted PDF) ·
Thu dawn Wear OS → Vitals · Thu 8 PM encrypted chat → voice call (Elise answers in a second voice) → group chat (Chat info, add Maya, owner-only removal, request staff, leave, group call) → Safe contacts → Safety plan (share, consultation ticket) → Hotlines → staff help → Support ticket · Thu 8:15 PM Map view: directory pins (saved = gold ring), place details, destination search → walking route → full-screen navigation → live sharing (1 h, E2E) → Elise's view (red live dot + trail, own blue dot, saved address) ·
Fri 11:10 PM hold the olive 2 s → admin emergency popup opens by itself → Live location map (accuracy, last update) → Emergency response · Sat Elise (Safe Contact) reads the plan → Staff opens Consult Ticket #7, marks complete → resolved → end.
Encryption wording is limited to verified facts: messages and shared notes are end-to-end encrypted (per-recipient wrapped AES keys, revocation deletes the wrapped key); PIN/trigger word never leave the phone; recovery uses OPAQUE. Safety plans are server-enforced, not E2E, and there is no global "revoke all".
Voices: pre-rendered offline with Kokoro-82M (narrator `af_heart`, Elise `af_bella`) into `tour/audio/*.ogg` + `audio/manifest.json`; any line without a clip falls back to the browser voice (`?webvoice` forces that). After changing any spoken line: run the tour with `?fast`, save `window.__tour.said` as `tools/lines.txt` (`v|text` per line), then `python tools/make_voices.py tools/lines.txt <kokoro model dir> --only-missing` in a venv with `kokoro-onnx soundfile`. Model files: kokoro-v1.0.onnx + voices-v1.0.bin from the kokoro-onnx GitHub releases (not committed). A very quiet WebAudio pad plays underneath. Starts from the Begin screen (browsers need a gesture for sound).
Subtitles sit beside the device (below the laptop); on narrow windows they move inside the phone and flip away from the button to tap. Screens open from the point that was tapped; day cards change the stage light.
Autoplay (default on): once the narrator finishes, the tour taps the highlighted control itself after a short beat. `A` or the Auto button toggles it, `?manual` starts with it off, `?auto` forces it on in `?fast` test runs. The 2-second olive hold (the demo emergency) is held by autoplay too, and the presenter can still hold it manually; it only drives the tour animation and sends nothing.
Highlights: while a caption describes part of a screen (no tap needed), a soft green box marks it (`hl()` in tour.js; third argument of `say`/`line`/`sayNext`). Any key press with nothing to tap also cuts quiet pauses short.
Phones: portrait phones get the app full-screen with Skip and Mute buttons (top right); laptop/watch scenes are scaled with the caption docked below; landscape asks to turn upright. Voice clips use one shared audio element unlocked by the Begin tap (iOS).
Say acronyms as plain words in `tools/make_voices.py` (`SAY` list: AI -> "ay eye", PDF -> "pee dee eff") because dotted/hyphenated forms get a pause between letters.
Scripted, synthetic data, nothing is sent anywhere. Hotline entries from `app/src/main/assets/hotlines` (display only, never dialled); brand images from `public/brand`.
Keys: → / Space / PageDown / Enter press the current cue or skip the current line (the emergency cue holds 2 s), M mute narrator, R restart, F fullscreen.
Test: `?fast` (silent, no Begin, autoplay off unless `?auto`), `?manual`, `?mute`, `?nobegin`, `?clean`, `?at=reach|onboard|cnews|cfit|food|cweb|monday|pin|home|evening|recoveryset|broken|recovery|wednesday|docs|setup|chat|group|plan|share|support|consult|map|friday|report|admin|staff|resolve|end`.

## Safety
Emergency actions are never triggered by the film; they require the presenter to act in the live app. The cover emergency
(long-press olive) writes to the configured Firebase project and notifies its admins — read `EMERGENCY_WALKTHROUGH.md` before demoing it.
Bridge listens on 127.0.0.1 only and accepts localhost origins only.

Four days with Noor (animated scenes in scenes.js/scenes.css, framed desktop layouts only). Parts: **1 Reaching out** (Noor asks an organization for help; they point her to the Get Olive Branch web page and its QR code) · **2 Setting it up** (advocate-assisted account creation: credentials, profile, city, trigger word and cover, safe contacts, invite code, safety questionnaire, app pin; language comes from the phone, not a field) · **3 Three covers** (a quick glance at Daily Digest, Olive Fitness with food logging, and the Little Grove web cover) · **4 Getting in** (trigger word, pin, Account-tab olive, activity log, new disguise) · recovery enabled on her phone, then the phone is broken (non-graphic) and she signs in on a public library computer with her account password (this is the recovery password; web asks to 'Unlock encrypted access') · Wed onward: notes, documents, chat/voice/call and sharing shown on two phones side by side (narrow screens fall back to one phone), group chat, plan, support, consult, maps, emergency, admin, staff, resolve. The web page layouts, QR and library home are illustrative. Spoken lines avoid acronyms. Narration pauses at punctuation: `tools/make_voices.py` synthesizes each phrase and inserts silence. Rendering a missing clip: `make_voices.py lines.txt <model> --only-missing`.
